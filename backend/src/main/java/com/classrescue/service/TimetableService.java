package com.classrescue.service;

import com.classrescue.ai.AIParsingService;
import com.classrescue.dto.*;
import com.classrescue.exception.SchedulingException;
import com.classrescue.model.*;
import com.classrescue.repository.TimetableRepository;
import com.classrescue.scheduling.ConflictValidationService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class TimetableService {

    private final TimetableRepository repository;
    private final ConflictValidationService validationService;
    private final AIParsingService aiParsingService;

    @Value("${classrescue.persistence.mode:in-memory}")
    private String persistenceMode;

    public TimetableService(TimetableRepository repository,
                            ConflictValidationService validationService,
                            AIParsingService aiParsingService) {
        this.repository = repository;
        this.validationService = validationService;
        this.aiParsingService = aiParsingService;
    }

    public TimetableResponse getTimetable() {
        List<TimetableSession> current = repository.getCurrentSessions();
        List<TimetableSession> original = repository.getOriginalSessions();
        List<Resource> resources = repository.getAllResources();
        List<ResourceUnavailability> unavail = repository.getActiveUnavailabilities();

        TimetableResponse response = new TimetableResponse();
        response.setCurrentSessions(sortSessions(current));
        response.setOriginalSessions(sortSessions(original));
        response.setActiveUnavailabilities(unavail);
        response.setTimeSlots(repository.getAvailableTimeSlots().stream().map(TimeSlot::getLabel).toList());
        response.setClassGroups(current.stream()
                .map(TimetableSession::getClassGroup)
                .distinct()
                .sorted()
                .toList());
        response.setValidationResult(validationService.validateTimetable(current, resources, unavail));
        response.setCanUndo(repository.canUndo());
        response.setResolvedDisruptions((int) repository.getHistory().stream()
                .filter(h -> h.getStatus() == DisruptionStatus.RESOLVED)
                .count());
        return response;
    }

    public SummaryResponse getSummary() {
        List<TimetableSession> current = repository.getCurrentSessions();
        List<Resource> resources = repository.getAllResources();
        List<ResourceUnavailability> unavail = repository.getActiveUnavailabilities();
        List<DisruptionRecord> history = repository.getHistory();

        ValidationResult validation = validationService.validateTimetable(current, resources, unavail);

        List<Resource> teachers = resources.stream().filter(r -> r.getType() == ResourceType.TEACHER).toList();
        List<Resource> roomsAndLabs = resources.stream().filter(r -> r.getType() != ResourceType.TEACHER).toList();

        int fullDayUnavailTeachers = (int) teachers.stream()
                .filter(t -> unavail.stream().anyMatch(u ->
                        TimetableRepository.normalizeResourceLookup(u.getResourceName())
                                .equals(TimetableRepository.normalizeResourceLookup(t.getName()))
                                && u.getTimeSlot().getStartMinutes() <= TimeSlot.toMinutes(TimetableRepository.DAY_START)
                                && u.getTimeSlot().getEndMinutes() >= TimeSlot.toMinutes(TimetableRepository.DAY_END)))
                .count();

        int availTeachersCount = (int) teachers.stream()
                .filter(t -> !t.getFreePeriods().isEmpty())
                .filter(t -> unavail.stream().noneMatch(u ->
                        TimetableRepository.normalizeResourceLookup(u.getResourceName())
                                .equals(TimetableRepository.normalizeResourceLookup(t.getName()))
                                && u.getTimeSlot().getStartMinutes() <= TimeSlot.toMinutes(TimetableRepository.DAY_START)
                                && u.getTimeSlot().getEndMinutes() >= TimeSlot.toMinutes(TimetableRepository.DAY_END)))
                .count();

        int availRoomsCount = (int) roomsAndLabs.stream()
                .filter(r -> !r.getFreePeriods().isEmpty())
                .filter(r -> unavail.stream().noneMatch(u ->
                        TimetableRepository.normalizeResourceLookup(u.getResourceName())
                                .equals(TimetableRepository.normalizeResourceLookup(r.getName()))
                                && u.getTimeSlot().getStartMinutes() <= TimeSlot.toMinutes(TimetableRepository.DAY_START)
                                && u.getTimeSlot().getEndMinutes() >= TimeSlot.toMinutes(TimetableRepository.DAY_END)))
                .count();

        int modified = (int) current.stream().filter(TimetableSession::isModified).count();
        int unresolved = (int) history.stream()
                .filter(h -> h.getStatus() == DisruptionStatus.UNRESOLVED || h.getStatus() == DisruptionStatus.PARTIALLY_RESOLVED)
                .count();
        int resolved = (int) history.stream()
                .filter(h -> h.getStatus() == DisruptionStatus.RESOLVED)
                .count();

        // Real chart data computed strictly from live repository state
        List<Map<String, Object>> utilization = new ArrayList<>();
        for (TimeSlot slot : repository.getAvailableTimeSlots()) {
            long scheduled = current.stream().filter(s -> s.getTimeSlot().overlaps(slot)).count();
            long modInSlot = current.stream().filter(s -> s.getTimeSlot().overlaps(slot) && s.isModified()).count();
            Map<String, Object> point = new LinkedHashMap<>();
            point.put("slot", slot.getShortLabel());
            point.put("label", slot.getLabel());
            point.put("scheduled", scheduled);
            point.put("rescued", modInSlot);
            utilization.add(point);
        }

        long normalCount = current.stream().filter(s -> !s.isModified()).count();
        List<Map<String, Object>> statusDist = new ArrayList<>();
        statusDist.add(Map.of("name", "Normal", "value", normalCount, "color", "#64748B"));
        statusDist.add(Map.of("name", "Rescued", "value", (long) modified, "color", "#10B981"));
        if (unresolved > 0) {
            statusDist.add(Map.of("name", "Unresolved", "value", (long) unresolved, "color", "#EF4444"));
        }

        SummaryResponse summary = new SummaryResponse();
        summary.setTotalScheduledLectures(current.size());
        summary.setAffectedLectures(modified + (unresolved > 0 ? 1 : 0));
        summary.setModifiedLectures(modified);
        summary.setAvailableTeachers(Math.max(0, availTeachersCount));
        summary.setAvailableRoomsAndLabs(Math.max(0, availRoomsCount));
        summary.setTotalTeachers(teachers.size() - fullDayUnavailTeachers);
        summary.setTotalRoomsAndLabs(roomsAndLabs.size());
        summary.setResolvedDisruptions(resolved);
        summary.setTotalDisruptions(history.size());
        summary.setAiLive(aiParsingService.isLiveAiConfigured());
        summary.setAiModeLabel(aiParsingService.getActiveModeLabel());
        summary.setSchedulingEngineOperational(true);
        summary.setTimetableValid(validation.isValid());
        summary.setPersistenceMode(persistenceMode);
        summary.setResourceUtilization(utilization);
        summary.setSessionStatusDistribution(statusDist);
        return summary;
    }

    public ResourcesResponse getResources() {
        List<Resource> all = repository.getAllResources();
        return new ResourcesResponse(
                all.stream().filter(r -> r.getType() == ResourceType.TEACHER).toList(),
                all.stream().filter(r -> r.getType() == ResourceType.CLASSROOM).toList(),
                all.stream().filter(r -> r.getType() == ResourceType.LAB).toList(),
                repository.getActiveUnavailabilities()
        );
    }

    public ValidationResult validateCurrentTimetable(List<TimetableSession> customSessions) {
        List<TimetableSession> target = (customSessions != null && !customSessions.isEmpty())
                ? customSessions
                : repository.getCurrentSessions();
        return validationService.validateTimetable(
                target, repository.getAllResources(), repository.getActiveUnavailabilities()
        );
    }

    public TimetableSession addSession(AddSessionRequest request) {
        TimeSlot slot = new TimeSlot(request.getStartTime(), request.getEndTime());
        if (slot.getEndMinutes() <= slot.getStartMinutes()) {
            throw new IllegalArgumentException("End time must be after start time.");
        }
        String id = "ses-" + UUID.randomUUID().toString().substring(0, 8);
        TimetableSession newSession = new TimetableSession(
                id,
                request.getClassGroup().trim(),
                request.getSubject().trim(),
                request.getRequiredRoomType(),
                request.getFaculty().trim(),
                request.getRoom().trim(),
                slot
        );

        // Validate against existing timetable before saving
        List<TimetableSession> candidate = repository.getCurrentSessions();
        candidate.add(newSession);
        ValidationResult check = validationService.validateTimetable(
                candidate, repository.getAllResources(), repository.getActiveUnavailabilities()
        );
        if (!check.isValid()) {
            throw new SchedulingException("Cannot add session: " + check.getConflicts().get(0).getMessage());
        }

        repository.addSession(newSession);
        return newSession;
    }

    public Resource addResource(AddResourceRequest request) {
        List<TimeSlot> freePeriods = new ArrayList<>();
        if (request.getFreeStartTime() != null && !request.getFreeStartTime().isBlank()
                && request.getFreeEndTime() != null && !request.getFreeEndTime().isBlank()) {
            TimeSlot slot = new TimeSlot(request.getFreeStartTime(), request.getFreeEndTime());
            if (slot.getEndMinutes() <= slot.getStartMinutes()) {
                throw new IllegalArgumentException("Free end time must be after free start time.");
            }
            freePeriods.add(slot);
        }

        String displayName = (request.getDisplayName() != null && !request.getDisplayName().isBlank())
                ? request.getDisplayName().trim()
                : (request.getType() == ResourceType.TEACHER ? "Prof. " + request.getName().trim()
                : request.getType() == ResourceType.CLASSROOM && !request.getName().trim().toLowerCase().startsWith("room")
                ? "Room " + request.getName().trim()
                : request.getName().trim());

        Resource r = new Resource(
                "res-" + UUID.randomUUID().toString().substring(0, 8),
                request.getName().trim(),
                displayName,
                request.getType(),
                freePeriods,
                request.getSubjects() != null ? request.getSubjects() : List.of(),
                request.getDepartment() != null ? request.getDepartment() : "Computer Engineering",
                request.getCapacity()
        );
        repository.addOrUpdateResource(r);
        return r;
    }

    public UndoResponse undoLastChange() {
        Optional<TimetableSnapshot> peekOpt = repository.peekUndoSnapshot();
        if (peekOpt.isEmpty()) {
            return new UndoResponse(
                    false,
                    "No previous timetable change is available to undo.",
                    sortSessions(repository.getCurrentSessions()),
                    validateCurrentTimetable(null),
                    false
            );
        }

        TimetableSnapshot peek = peekOpt.get();
        ValidationResult check = validationService.validateTimetable(
                peek.getSessions(), repository.getAllResources(), peek.getUnavailabilities()
        );
        if (!check.isValid()) {
            return new UndoResponse(
                    false,
                    "Cannot undo because restoring the previous state would reintroduce conflicts: " + check.getSummary(),
                    sortSessions(repository.getCurrentSessions()),
                    check,
                    repository.canUndo()
            );
        }

        repository.popAndRestoreUndo();
        return new UndoResponse(
                true,
                "Successfully reverted the last disruption change (" + peek.getLabel() + ").",
                sortSessions(repository.getCurrentSessions()),
                check,
                repository.canUndo()
        );
    }

    public TimetableResponse resetDemo() {
        repository.resetToOfficialDemo();
        return getTimetable();
    }

    private List<TimetableSession> sortSessions(List<TimetableSession> list) {
        return list.stream()
                .sorted(Comparator.comparingInt((TimetableSession s) -> s.getTimeSlot().getStartMinutes())
                        .thenComparing(TimetableSession::getClassGroup))
                .collect(Collectors.toList());
    }
}
