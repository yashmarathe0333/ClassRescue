package com.classrescue.service;

import com.classrescue.ai.AIParsingService;
import com.classrescue.dto.AnalyzeResponse;
import com.classrescue.dto.ResolveResponse;
import com.classrescue.model.*;
import com.classrescue.repository.TimetableRepository;
import com.classrescue.scheduling.SchedulingEngine;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
public class DisruptionAnalysisService {

    private final TimetableRepository repository;
    private final AIParsingService aiParsingService;
    private final SchedulingEngine schedulingEngine;
    private final NoticeGenerationService noticeGenerationService;
    private final DisruptionHistoryService historyService;

    public DisruptionAnalysisService(TimetableRepository repository,
                                     AIParsingService aiParsingService,
                                     SchedulingEngine schedulingEngine,
                                     NoticeGenerationService noticeGenerationService,
                                     DisruptionHistoryService historyService) {
        this.repository = repository;
        this.aiParsingService = aiParsingService;
        this.schedulingEngine = schedulingEngine;
        this.noticeGenerationService = noticeGenerationService;
        this.historyService = historyService;
    }

    /**
     * Dry-run analysis: parses the disruption, identifies affected classes, and computes replacement proposals
     * without mutating the saved timetable.
     */
    public AnalyzeResponse analyze(String rawMessage) {
        List<TimetableSession> current = repository.getCurrentSessions();
        List<Resource> resources = repository.getAllResources();
        List<ResourceUnavailability> existingUnavail = repository.getActiveUnavailabilities();

        DisruptionRequest parsed = aiParsingService.parseDisruption(rawMessage, resources, current);
        AnalyzeResponse response = new AnalyzeResponse();
        response.setParsedDisruption(parsed);
        response.setAiModeLabel(parsed.getAiModeLabel());

        if (parsed.isAmbiguous()) {
            response.setNeedsClarification(true);
            response.setClarificationMessage(parsed.getClarificationQuestion());
            response.setStatus(DisruptionStatus.NEEDS_CLARIFICATION.name());
            response.setSummary(parsed.getClarificationQuestion());
            return response;
        }

        SchedulingEngine.SchedulingPlan plan = schedulingEngine.planRecovery(
                parsed,
                "preview-" + UUID.randomUUID().toString().substring(0, 6),
                current,
                resources,
                existingUnavail,
                repository.getAvailableTimeSlots()
        );

        response.setNeedsClarification(false);
        response.setAffectedSessions(plan.getAffectedSessions());
        response.setProposals(plan.getProposals());
        response.setStatus(plan.getStatus().name());
        response.setSummary(plan.getSummary());
        return response;
    }

    /**
     * Full end-to-end disruption resolution:
     * 1. Parse natural language disruption via AI (or labelled demo fallback)
     * 2. Run deterministic SchedulingEngine starting from LATEST timetable state
     * 3. Independently validate all 3 clash levels + lab rules + availability
     * 4. Atomically commit ONLY if all checks pass
     * 5. Generate student notices strictly from committed changes
     * 6. Record in DisruptionHistory
     */
    public ResolveResponse resolve(String rawMessage) {
        String disruptionId = "dis-" + UUID.randomUUID().toString().substring(0, 8);
        String now = Instant.now().toString();

        List<TimetableSession> beforeState = repository.getCurrentSessions();
        List<Resource> resources = repository.getAllResources();
        List<ResourceUnavailability> existingUnavail = repository.getActiveUnavailabilities();

        DisruptionRequest parsed = aiParsingService.parseDisruption(rawMessage, resources, beforeState);

        ResolveResponse response = new ResolveResponse();
        response.setDisruptionId(disruptionId);
        response.setParsedDisruption(parsed);
        response.setAiModeLabel(parsed.getAiModeLabel());
        response.setTimestamp(now);

        if (parsed.isAmbiguous()) {
            response.setStatus(DisruptionStatus.NEEDS_CLARIFICATION);
            response.setApplied(false);
            response.setClarificationMessage(parsed.getClarificationQuestion());
            response.setSummary(parsed.getClarificationQuestion());
            response.setUpdatedTimetable(sortSessions(beforeState));
            return response;
        }

        SchedulingEngine.SchedulingPlan plan = schedulingEngine.planRecovery(
                parsed,
                disruptionId,
                beforeState,
                resources,
                existingUnavail,
                repository.getAvailableTimeSlots()
        );

        response.setStatus(plan.getStatus());
        response.setAffectedSessions(plan.getAffectedSessions());
        response.setValidationResult(plan.getFinalValidation());
        response.setSummary(plan.getSummary());

        boolean applied = false;
        List<StudentNotice> notices = List.of();
        List<TimetableSession> afterState = beforeState;

        if (plan.isCanCommit() && plan.getFinalValidation().isValid()) {
            // Mark proposals as applied BEFORE generating notices
            for (ReplacementProposal p : plan.getProposals()) {
                p.setApplied(p.isResolvable());
            }

            // Atomic commit preserving undo snapshot
            repository.commitTimetableAtomically(
                    rawMessage,
                    disruptionId,
                    plan.getProposedTimetable(),
                    plan.getProposedUnavailabilities()
            );
            applied = true;
            afterState = repository.getCurrentSessions();
            notices = noticeGenerationService.generateFromProposals(plan.getProposals());
        }

        response.setApplied(applied);
        response.setProposals(plan.getProposals());
        response.setNotices(notices);
        response.setUpdatedTimetable(sortSessions(afterState));

        // Persist disruption history record (for resolved, no-impact, or unresolved attempts)
        DisruptionRecord record = new DisruptionRecord();
        record.setId(disruptionId);
        record.setRawMessage(rawMessage);
        record.setParsedDisruption(parsed);
        record.setStatus(plan.getStatus());
        record.setTimestamp(now);
        record.setSummary(plan.getSummary());
        record.setProposals(plan.getProposals());
        record.setNotices(notices);
        record.setBeforeSnapshot(sortSessions(beforeState));
        record.setAfterSnapshot(sortSessions(afterState));
        record.setValidationResult(plan.getFinalValidation());
        record.setApplied(applied);
        record.setAiModeLabel(parsed.getAiModeLabel());
        historyService.record(record);

        return response;
    }

    private List<TimetableSession> sortSessions(List<TimetableSession> list) {
        return list.stream()
                .sorted(Comparator.comparingInt((TimetableSession s) -> s.getTimeSlot().getStartMinutes())
                        .thenComparing(TimetableSession::getClassGroup))
                .toList();
    }
}
