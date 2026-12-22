package com.classrescue.scheduling;

import com.classrescue.dto.ConflictDetail;
import com.classrescue.dto.ValidationResult;
import com.classrescue.model.*;
import com.classrescue.repository.TimetableRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ConflictValidationService {

    private final ResourceAvailabilityService availabilityService;

    public ConflictValidationService(ResourceAvailabilityService availabilityService) {
        this.availabilityService = availabilityService;
    }

    /**
     * Independent three-level clash validation (Teacher, Class, Room) +
     * Laboratory compatibility + Active unavailability verification.
     */
    public ValidationResult validateTimetable(List<TimetableSession> sessions,
                                              List<Resource> resources,
                                              List<ResourceUnavailability> unavailabilities) {
        ValidationResult result = new ValidationResult();
        result.setValid(true);

        // Pairwise clash checks
        for (int i = 0; i < sessions.size(); i++) {
            TimetableSession a = sessions.get(i);
            for (int j = i + 1; j < sessions.size(); j++) {
                TimetableSession b = sessions.get(j);
                if (a.getTimeSlot() == null || b.getTimeSlot() == null) continue;
                if (!a.getTimeSlot().overlaps(b.getTimeSlot())) continue;

                String slotLabel = a.getTimeSlot().getLabel();

                // A. Teacher clash
                if (norm(a.getFaculty()).equals(norm(b.getFaculty()))) {
                    result.addConflict(new ConflictDetail(
                            "TEACHER_CLASH",
                            "Teacher clash: " + a.getFaculty() + " is scheduled for both "
                                    + a.getClassGroup() + " (" + a.getSubject() + ") and "
                                    + b.getClassGroup() + " (" + b.getSubject() + ") during " + slotLabel + ".",
                            a.getId(), b.getId(), a.getFaculty(), slotLabel
                    ));
                }

                // B. Class clash
                if (safeLower(a.getClassGroup()).equals(safeLower(b.getClassGroup()))) {
                    result.addConflict(new ConflictDetail(
                            "CLASS_CLASH",
                            "Class clash: " + a.getClassGroup() + " has overlapping sessions ("
                                    + a.getSubject() + " and " + b.getSubject() + ") during " + slotLabel + ".",
                            a.getId(), b.getId(), a.getClassGroup(), slotLabel
                    ));
                }

                // C. Room clash
                if (norm(a.getRoom()).equals(norm(b.getRoom()))) {
                    result.addConflict(new ConflictDetail(
                            "ROOM_CLASH",
                            "Room clash: " + a.getRoom() + " is double-booked by "
                                    + a.getClassGroup() + " (" + a.getSubject() + ") and "
                                    + b.getClassGroup() + " (" + b.getSubject() + ") during " + slotLabel + ".",
                            a.getId(), b.getId(), a.getRoom(), slotLabel
                    ));
                }
            }
        }

        // Per-session integrity checks: lab compatibility + unavailability
        for (TimetableSession session : sessions) {
            if (session.getRequiredRoomType() == ResourceType.LAB) {
                Optional<Resource> roomOpt = findResource(resources, session.getRoom());
                if (roomOpt.isPresent() && roomOpt.get().getType() != ResourceType.LAB) {
                    result.addConflict(new ConflictDetail(
                            "LAB_COMPATIBILITY",
                            "Lab compatibility error: " + session.getClassGroup() + " " + session.getSubject()
                                    + " is a laboratory session and cannot be assigned to classroom " + session.getRoom() + ".",
                            session.getId(), null, session.getRoom(), session.getTimeSlot().getLabel()
                    ));
                }
            }

            // Teacher unavailability
            Optional<ResourceUnavailability> teacherUnavail = availabilityService
                    .findActiveUnavailability(session.getFaculty(), session.getTimeSlot(), unavailabilities);
            if (teacherUnavail.isPresent()) {
                result.addConflict(new ConflictDetail(
                        "UNAVAILABLE_RESOURCE",
                        "Teacher " + session.getFaculty() + " is marked unavailable during "
                                + session.getTimeSlot().getLabel() + " (" + teacherUnavail.get().getReason() + ").",
                        session.getId(), null, session.getFaculty(), session.getTimeSlot().getLabel()
                ));
            }

            // Room unavailability
            Optional<ResourceUnavailability> roomUnavail = availabilityService
                    .findActiveUnavailability(session.getRoom(), session.getTimeSlot(), unavailabilities);
            if (roomUnavail.isPresent()) {
                result.addConflict(new ConflictDetail(
                        "UNAVAILABLE_RESOURCE",
                        "Room " + session.getRoom() + " is marked unavailable during "
                                + session.getTimeSlot().getLabel() + " (" + roomUnavail.get().getReason() + ").",
                        session.getId(), null, session.getRoom(), session.getTimeSlot().getLabel()
                ));
            }
        }

        if (result.isValid()) {
            result.setSummary("All checks passed: 0 teacher clashes, 0 class clashes, 0 room clashes, lab compatibility and resource availability verified.");
        } else {
            result.setSummary("Validation failed with " + result.getConflicts().size() + " conflict(s).");
        }
        return result;
    }

    /**
     * Validates a specific candidate reassignment including explicit free-period requirements.
     */
    public ValidationResult validateReplacementCandidate(TimetableSession originalSession,
                                                         String proposedFaculty,
                                                         String proposedRoom,
                                                         TimeSlot proposedSlot,
                                                         List<TimetableSession> workingSessions,
                                                         List<Resource> resources,
                                                         List<ResourceUnavailability> unavailabilities) {
        ValidationResult result = new ValidationResult();
        result.setValid(true);

        boolean facultyChanged = !norm(originalSession.getFaculty()).equals(norm(proposedFaculty));
        boolean roomChanged = !norm(originalSession.getRoom()).equals(norm(proposedRoom));
        boolean timeChanged = !originalSession.getTimeSlot().equals(proposedSlot);

        Optional<Resource> teacherOpt = findResource(resources, proposedFaculty);
        Optional<Resource> roomOpt = findResource(resources, proposedRoom);

        // Lab compatibility check
        if (originalSession.getRequiredRoomType() == ResourceType.LAB) {
            if (roomOpt.isEmpty() || roomOpt.get().getType() != ResourceType.LAB) {
                result.addConflict(new ConflictDetail(
                        "LAB_COMPATIBILITY",
                        "Laboratory session " + originalSession.getSubject() + " cannot be assigned to non-laboratory room " + proposedRoom + ".",
                        originalSession.getId(), null, proposedRoom, proposedSlot.getLabel()
                ));
            }
        }

        // Availability check for newly assigned teacher or shifted time
        if (facultyChanged || timeChanged) {
            if (teacherOpt.isEmpty() || !availabilityService.hasExplicitFreePeriod(teacherOpt.get(), proposedSlot)) {
                result.addConflict(new ConflictDetail(
                        "AVAILABILITY_UNKNOWN",
                        "Teacher " + proposedFaculty + " has no listed free period covering " + proposedSlot.getLabel() + ".",
                        originalSession.getId(), null, proposedFaculty, proposedSlot.getLabel()
                ));
            }
        }

        // Availability check for newly assigned room or shifted time
        if (roomChanged || timeChanged) {
            if (roomOpt.isEmpty() || !availabilityService.hasExplicitFreePeriod(roomOpt.get(), proposedSlot)) {
                result.addConflict(new ConflictDetail(
                        "AVAILABILITY_UNKNOWN",
                        "Room " + proposedRoom + " has no listed free period covering " + proposedSlot.getLabel() + ".",
                        originalSession.getId(), null, proposedRoom, proposedSlot.getLabel()
                ));
            }
        }

        // Build candidate timetable state and run full 3-level clash validation
        List<TimetableSession> candidateState = TimetableRepository.deepCopySessions(workingSessions);
        for (TimetableSession s : candidateState) {
            if (s.getId().equals(originalSession.getId())) {
                s.setFaculty(proposedFaculty);
                s.setRoom(proposedRoom);
                s.setTimeSlot(proposedSlot.copy());
            }
        }

        ValidationResult fullCheck = validateTimetable(candidateState, resources, unavailabilities);
        if (!fullCheck.isValid()) {
            for (ConflictDetail c : fullCheck.getConflicts()) {
                result.addConflict(c);
            }
        }

        if (result.isValid()) {
            result.setSummary("All 3 clash levels (Teacher, Class, Room), lab compatibility, and explicit availability checks passed.");
        }
        return result;
    }

    private Optional<Resource> findResource(List<Resource> resources, String name) {
        String target = norm(name);
        return resources.stream()
                .filter(r -> norm(r.getName()).equals(target) || norm(r.getDisplayName()).equals(target))
                .findFirst();
    }

    private String norm(String s) {
        return TimetableRepository.normalizeResourceLookup(s);
    }

    private String safeLower(String s) {
        return s == null ? "" : s.trim().toLowerCase();
    }
}
