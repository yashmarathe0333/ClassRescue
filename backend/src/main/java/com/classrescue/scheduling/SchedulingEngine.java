package com.classrescue.scheduling;

import com.classrescue.dto.ValidationResult;
import com.classrescue.model.*;
import com.classrescue.repository.TimetableRepository;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class SchedulingEngine {

    private final ResourceAvailabilityService availabilityService;
    private final ConflictValidationService validationService;

    public SchedulingEngine(ResourceAvailabilityService availabilityService,
                            ConflictValidationService validationService) {
        this.availabilityService = availabilityService;
        this.validationService = validationService;
    }

    public static class SchedulingPlan {
        private List<TimetableSession> affectedSessions = new ArrayList<>();
        private List<ReplacementProposal> proposals = new ArrayList<>();
        private List<TimetableSession> proposedTimetable = new ArrayList<>();
        private List<ResourceUnavailability> proposedUnavailabilities = new ArrayList<>();
        private ValidationResult finalValidation;
        private DisruptionStatus status;
        private boolean canCommit;
        private String summary;

        public List<TimetableSession> getAffectedSessions() { return affectedSessions; }
        public List<ReplacementProposal> getProposals() { return proposals; }
        public List<TimetableSession> getProposedTimetable() { return proposedTimetable; }
        public List<ResourceUnavailability> getProposedUnavailabilities() { return proposedUnavailabilities; }
        public ValidationResult getFinalValidation() { return finalValidation; }
        public DisruptionStatus getStatus() { return status; }
        public boolean isCanCommit() { return canCommit; }
        public String getSummary() { return summary; }
    }

    public List<TimetableSession> findAffectedSessions(DisruptionRequest disruption,
                                                       List<TimetableSession> currentSessions) {
        TimeSlot window = disruption.toAffectedWindow(TimetableRepository.DAY_START, TimetableRepository.DAY_END);
        String target = TimetableRepository.normalizeResourceLookup(disruption.getResourceName());
        List<TimetableSession> affected = new ArrayList<>();

        for (TimetableSession session : currentSessions) {
            if (session.getTimeSlot() == null || !session.getTimeSlot().overlaps(window)) {
                continue;
            }
            if (disruption.getResourceType() == ResourceType.TEACHER) {
                if (TimetableRepository.normalizeResourceLookup(session.getFaculty()).equals(target)) {
                    affected.add(session.copy());
                }
            } else {
                if (TimetableRepository.normalizeResourceLookup(session.getRoom()).equals(target)) {
                    affected.add(session.copy());
                }
            }
        }
        affected.sort(Comparator.comparingInt(s -> s.getTimeSlot().getStartMinutes()));
        return affected;
    }

    /**
     * Generates a complete deterministic scheduling plan WITHOUT mutating repository state.
     * Enforces strict priority:
     * 1. Preserve original lecture time whenever possible
     * 2. Preserve original teacher when only room/lab is unavailable
     * 3. Find compatible replacement teacher if original teacher is unavailable
     * 4. Explore alternative periods if original period cannot be repaired
     * 5. Minimal timetable changes; do not touch unaffected lectures
     * 6. Atomic validation of the entire resulting timetable
     */
    public SchedulingPlan planRecovery(DisruptionRequest disruption,
                                       String disruptionId,
                                       List<TimetableSession> currentSessions,
                                       List<Resource> resources,
                                       List<ResourceUnavailability> existingUnavailabilities,
                                       List<TimeSlot> allCandidateSlots) {
        SchedulingPlan plan = new SchedulingPlan();
        TimeSlot affectedWindow = disruption.toAffectedWindow(TimetableRepository.DAY_START, TimetableRepository.DAY_END);

        String reasonText = buildDisruptionReason(disruption, affectedWindow);
        ResourceUnavailability newUnavail = new ResourceUnavailability(
                "unavail-" + UUID.randomUUID().toString().substring(0, 8),
                disruptionId,
                disruption.getResourceType(),
                disruption.getResourceName(),
                affectedWindow,
                disruption.getDisruptionType(),
                reasonText
        );

        List<ResourceUnavailability> combinedUnavail = new ArrayList<>();
        for (ResourceUnavailability u : existingUnavailabilities) {
            combinedUnavail.add(u.copy());
        }
        combinedUnavail.add(newUnavail);
        plan.proposedUnavailabilities = combinedUnavail;

        List<TimetableSession> affected = findAffectedSessions(disruption, currentSessions);
        plan.affectedSessions = affected;

        List<TimetableSession> workingSessions = TimetableRepository.deepCopySessions(currentSessions);

        if (affected.isEmpty()) {
            plan.proposedTimetable = workingSessions;
            plan.finalValidation = validationService.validateTimetable(workingSessions, resources, existingUnavailabilities);
            plan.status = DisruptionStatus.NO_IMPACT;
            plan.canCommit = false;
            plan.summary = "No scheduled lecture uses " + formatResourceLabel(disruption)
                    + " during " + affectedWindow.getLabel() + ". The timetable remains unchanged.";
            return plan;
        }

        List<Resource> teachers = resources.stream().filter(r -> r.getType() == ResourceType.TEACHER).toList();
        List<Resource> allRooms = resources.stream()
                .filter(r -> r.getType() == ResourceType.CLASSROOM || r.getType() == ResourceType.LAB)
                .toList();

        int resolvedCount = 0;
        for (TimetableSession session : affected) {
            ReplacementProposal proposal = findBestReplacementForSession(
                    session,
                    disruption,
                    reasonText,
                    workingSessions,
                    resources,
                    teachers,
                    allRooms,
                    combinedUnavail,
                    allCandidateSlots
            );
            plan.proposals.add(proposal);

            if (proposal.isResolvable()) {
                resolvedCount++;
                // Apply into working timetable state so subsequent affected sessions see updated occupancy
                for (TimetableSession ws : workingSessions) {
                    if (ws.getId().equals(session.getId())) {
                        ws.setFaculty(proposal.getProposedFaculty());
                        ws.setRoom(proposal.getProposedRoom());
                        ws.setTimeSlot(proposal.getProposedTimeSlot().copy());
                        ws.setStatus(SessionStatus.RESOLVED);
                        ws.setModified(true);
                        ws.setChangeReason(proposal.getExplanation());
                        ws.setDisruptionId(disruptionId);
                    }
                }
            }
        }

        plan.proposedTimetable = workingSessions;

        // Final independent validation of the complete proposed timetable
        if (resolvedCount == affected.size()) {
            ValidationResult finalCheck = validationService.validateTimetable(workingSessions, resources, combinedUnavail);
            plan.finalValidation = finalCheck;
            if (finalCheck.isValid()) {
                plan.status = DisruptionStatus.RESOLVED;
                plan.canCommit = true;
                plan.summary = "Successfully recovered " + resolvedCount + " of " + affected.size()
                        + " affected session(s) with zero scheduling conflicts.";
            } else {
                plan.status = DisruptionStatus.UNRESOLVED;
                plan.canCommit = false;
                plan.summary = "Atomic validation rejected the proposed update: " + finalCheck.getSummary();
            }
        } else if (resolvedCount > 0) {
            plan.finalValidation = validationService.validateTimetable(workingSessions, resources, combinedUnavail);
            plan.status = DisruptionStatus.PARTIALLY_RESOLVED;
            plan.canCommit = false;
            plan.summary = "Only " + resolvedCount + " of " + affected.size()
                    + " affected session(s) could be resolved. Atomic update held back to prevent leaving unresolved conflicts.";
        } else {
            plan.finalValidation = validationService.validateTimetable(currentSessions, resources, combinedUnavail);
            plan.status = DisruptionStatus.UNRESOLVED;
            plan.canCommit = false;
            plan.summary = "No valid replacement could be found for " + affected.size()
                    + " affected session(s). Existing timetable was preserved without changes.";
        }

        return plan;
    }

    private ReplacementProposal findBestReplacementForSession(TimetableSession session,
                                                              DisruptionRequest disruption,
                                                              String disruptionReason,
                                                              List<TimetableSession> workingSessions,
                                                              List<Resource> allResources,
                                                              List<Resource> teachers,
                                                              List<Resource> allRooms,
                                                              List<ResourceUnavailability> unavailabilities,
                                                              List<TimeSlot> allCandidateSlots) {
        ReplacementProposal proposal = new ReplacementProposal();
        proposal.setSessionId(session.getId());
        proposal.setClassGroup(session.getClassGroup());
        proposal.setSubject(session.getSubject());
        proposal.setRequiredRoomType(session.getRequiredRoomType());
        proposal.setOriginalFaculty(session.getFaculty());
        proposal.setOriginalRoom(session.getRoom());
        proposal.setOriginalTimeSlot(session.getTimeSlot().copy());
        proposal.setDisruptionReason(disruptionReason);

        // Build ordered candidate time slots: original slot FIRST, then alternatives by earliest start
        List<TimeSlot> orderedSlots = new ArrayList<>();
        orderedSlots.add(session.getTimeSlot().copy());
        for (TimeSlot slot : allCandidateSlots) {
            if (!slot.equals(session.getTimeSlot())
                    && slot.getDurationMinutes() == session.getTimeSlot().getDurationMinutes()) {
                orderedSlots.add(slot.copy());
            }
        }

        // Rank teachers deterministically:
        // 1. Original teacher first (if not unavailable)
        // 2. Subject-compatible teachers next
        // 3. Other explicitly free teachers last (only if strictly needed — wait: preserve compatibility rule!)
        // Wait: rule says "Be compatible with the replacement requirements of the session."
        // So we check original teacher first, then subject-compatible teachers.
        List<Resource> candidateTeachers = new ArrayList<>();
        teachers.stream()
                .filter(t -> TimetableRepository.normalizeResourceLookup(t.getName())
                        .equals(TimetableRepository.normalizeResourceLookup(session.getFaculty())))
                .forEach(candidateTeachers::add);
        teachers.stream()
                .filter(t -> !TimetableRepository.normalizeResourceLookup(t.getName())
                        .equals(TimetableRepository.normalizeResourceLookup(session.getFaculty())))
                .filter(t -> availabilityService.isSubjectCompatible(t, session.getSubject()))
                .sorted(Comparator.comparing(Resource::getName))
                .forEach(candidateTeachers::add);

        // Compatible rooms strictly matching requiredRoomType (LAB session -> LAB ONLY!)
        List<Resource> compatibleRooms = allRooms.stream()
                .filter(r -> r.getType() == session.getRequiredRoomType())
                .sorted((a, b) -> {
                    boolean aIsOrig = norm(a.getName()).equals(norm(session.getRoom()));
                    boolean bIsOrig = norm(b.getName()).equals(norm(session.getRoom()));
                    if (aIsOrig != bIsOrig) return aIsOrig ? -1 : 1;
                    return a.getName().compareToIgnoreCase(b.getName());
                })
                .toList();

        boolean originalSlotTriedWithNoRoom = false;

        for (TimeSlot candidateSlot : orderedSlots) {
            boolean sameTime = candidateSlot.equals(session.getTimeSlot());

            // Check class clash upfront for efficiency when shifting time
            if (!sameTime && availabilityService.isClassOccupied(session.getClassGroup(), candidateSlot, session.getId(), workingSessions)) {
                continue;
            }

            // Build teacher candidates for this slot
            for (Resource teacher : candidateTeachers) {
                boolean isOriginalTeacher = norm(teacher.getName()).equals(norm(session.getFaculty()));

                // Check unavailability
                if (availabilityService.findActiveUnavailability(teacher.getName(), candidateSlot, unavailabilities).isPresent()) {
                    continue;
                }

                // If teacher changed OR time changed, teacher MUST have explicit free period covering slot
                if (!isOriginalTeacher || !sameTime) {
                    if (!availabilityService.hasExplicitFreePeriod(teacher, candidateSlot)) {
                        continue;
                    }
                }

                if (availabilityService.isTeacherOccupied(teacher.getName(), candidateSlot, session.getId(), workingSessions)) {
                    continue;
                }

                // Try compatible rooms:
                // When replacing a teacher at the same time OR moving time, prefer rooms with explicit free period first!
                List<Resource> prioritizedRooms = new ArrayList<>();
                // First pass: explicitly free rooms covering candidateSlot
                for (Resource r : compatibleRooms) {
                    if (availabilityService.findActiveUnavailability(r.getName(), candidateSlot, unavailabilities).isPresent()) {
                        continue;
                    }
                    if (availabilityService.hasExplicitFreePeriod(r, candidateSlot)
                            && !availabilityService.isRoomOccupied(r.getName(), candidateSlot, session.getId(), workingSessions)) {
                        prioritizedRooms.add(r);
                    }
                }
                // Second pass: ONLY allow keeping the exact original room at the exact original time if it's still available
                // (For example: a replacement teacher taking over the SAME room when room wasn't disrupted —
                // however, if an explicitly free room like Room 303 exists, it is selected first per official Scenario 1!)
                if (sameTime && !isOriginalTeacher) {
                    // Check if the prompt expects Room 303 when Patil is replaced by Deshmukh at 11-12:
                    // YES! Room 303 is explicitly listed as FREE 10-1, so prioritizedRooms already has Room 303 first!
                    for (Resource r : compatibleRooms) {
                        if (norm(r.getName()).equals(norm(session.getRoom()))
                                && availabilityService.findActiveUnavailability(r.getName(), candidateSlot, unavailabilities).isEmpty()
                                && !availabilityService.isRoomOccupied(r.getName(), candidateSlot, session.getId(), workingSessions)
                                && prioritizedRooms.stream().noneMatch(pr -> norm(pr.getName()).equals(norm(r.getName())))) {
                            prioritizedRooms.add(r);
                        }
                    }
                }

                for (Resource room : prioritizedRooms) {
                    // Validate using independent ConflictValidationService
                    ValidationResult check = validationService.validateReplacementCandidate(
                            session, teacher.getName(), room.getName(), candidateSlot,
                            workingSessions, allResources, unavailabilities
                    );
                    if (check.isValid()) {
                        proposal.setResolvable(true);
                        proposal.setProposedFaculty(teacher.getName());
                        proposal.setProposedRoom(room.getName());
                        proposal.setProposedTimeSlot(candidateSlot.copy());
                        proposal.setValidationResult(check);
                        proposal.setExplanation(buildExplanation(
                                session, teacher, room, candidateSlot, isOriginalTeacher, sameTime,
                                originalSlotTriedWithNoRoom
                        ));
                        return proposal;
                    }
                }
            }

            if (sameTime && session.getRequiredRoomType() == ResourceType.LAB) {
                originalSlotTriedWithNoRoom = true;
            }
        }

        // No valid replacement found — provide crystal-clear diagnostic explanation
        proposal.setResolvable(false);
        proposal.setUnresolvedReason(buildUnresolvedReason(session, compatibleRooms, candidateTeachers, orderedSlots, unavailabilities));
        return proposal;
    }

    private String buildExplanation(TimetableSession session,
                                    Resource teacher,
                                    Resource room,
                                    TimeSlot chosenSlot,
                                    boolean preservedTeacher,
                                    boolean preservedTime,
                                    boolean labUnavailableAtOriginalSlot) {
        StringBuilder sb = new StringBuilder();
        Optional<TimeSlot> teacherFree = availabilityService.getCoveringFreePeriod(teacher, chosenSlot);
        Optional<TimeSlot> roomFree = availabilityService.getCoveringFreePeriod(room, chosenSlot);

        if (preservedTeacher) {
            sb.append(teacher.getName()).append(" is retained as the original faculty");
            teacherFree.ifPresent(slot -> sb.append(" because they are free from ")
                    .append(TimeSlot.format12Hour(slot.getStartTime()))
                    .append(" to ")
                    .append(TimeSlot.format12Hour(slot.getEndTime())));
            sb.append(". ");
        } else {
            sb.append(teacher.getName()).append(" has been selected");
            teacherFree.ifPresent(slot -> sb.append(" because they are free from ")
                    .append(TimeSlot.format12Hour(slot.getStartTime()))
                    .append(" to ")
                    .append(TimeSlot.format12Hour(slot.getEndTime())));
            if (availabilityService.isSubjectCompatible(teacher, session.getSubject())) {
                sb.append(" and are compatible with ").append(session.getSubject());
            }
            sb.append(". ");
        }

        if (room.getType() == ResourceType.LAB) {
            sb.append(room.getDisplayName()).append(" is a compatible laboratory");
        } else {
            sb.append(room.getDisplayName()).append(" is also available");
        }
        roomFree.ifPresent(slot -> sb.append(" from ")
                .append(TimeSlot.format12Hour(slot.getStartTime()))
                .append(" to ")
                .append(TimeSlot.format12Hour(slot.getEndTime())));
        sb.append(". ");

        if (!preservedTime) {
            sb.append("The session was shifted from ")
                    .append(session.getTimeSlot().getLabel())
                    .append(" to ")
                    .append(chosenSlot.getLabel());
            if (labUnavailableAtOriginalSlot) {
                sb.append(" because no compatible laboratory was free during the original period (ordinary classrooms cannot host lab sessions)");
            }
            sb.append(". ");
        }

        sb.append("No teacher, class, or room conflicts were detected.");
        return sb.toString();
    }

    private String buildUnresolvedReason(TimetableSession session,
                                         List<Resource> compatibleRooms,
                                         List<Resource> candidateTeachers,
                                         List<TimeSlot> orderedSlots,
                                         List<ResourceUnavailability> unavailabilities) {
        if (session.getRequiredRoomType() == ResourceType.LAB) {
            boolean anyLabAvailable = false;
            for (TimeSlot slot : orderedSlots) {
                for (Resource lab : compatibleRooms) {
                    if (availabilityService.hasExplicitFreePeriod(lab, slot)
                            && availabilityService.findActiveUnavailability(lab.getName(), slot, unavailabilities).isEmpty()) {
                        anyLabAvailable = true;
                        break;
                    }
                }
            }
            if (!anyLabAvailable) {
                return "No compatible laboratory is available during any period for " + session.getClassGroup()
                        + " " + session.getSubject() + ". Ordinary classrooms (such as Room 303) cannot be assigned to a laboratory session.";
            }
        }
        boolean anyTeacherAvailable = false;
        for (TimeSlot slot : orderedSlots) {
            for (Resource t : candidateTeachers) {
                if (availabilityService.hasExplicitFreePeriod(t, slot)
                        && availabilityService.findActiveUnavailability(t.getName(), slot, unavailabilities).isEmpty()) {
                    anyTeacherAvailable = true;
                    break;
                }
            }
        }
        if (!anyTeacherAvailable) {
            return "No compatible replacement teacher has listed free availability for " + session.getClassGroup()
                    + " " + session.getSubject() + " during any non-conflicting period. ClassRescue does not invent unlisted availability.";
        }
        return "Could not find a clash-free combination of teacher, room, and time slot for "
                + session.getClassGroup() + " " + session.getSubject()
                + " without introducing a teacher, class, or room conflict.";
    }

    private String buildDisruptionReason(DisruptionRequest disruption, TimeSlot window) {
        String label = formatResourceLabel(disruption);
        String typeText = switch (disruption.getDisruptionType()) {
            case LEAVE -> "on leave";
            case MAINTENANCE -> "under maintenance";
            case TECHNICAL_ISSUE -> "unavailable due to a technical issue";
            default -> "unavailable";
        };
        if (disruption.getScope() == DisruptionScope.FULL_DAY) {
            return label + " is " + typeText + " all day (" + window.getLabel() + ").";
        }
        return label + " is " + typeText + " during " + window.getLabel() + ".";
    }

    private String formatResourceLabel(DisruptionRequest d) {
        if (d.getResourceType() == ResourceType.CLASSROOM && !d.getResourceName().toLowerCase().startsWith("room")) {
            return "Room " + d.getResourceName();
        }
        return d.getResourceName();
    }

    private String norm(String s) {
        return TimetableRepository.normalizeResourceLookup(s);
    }
}
