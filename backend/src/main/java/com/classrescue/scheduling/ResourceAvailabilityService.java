package com.classrescue.scheduling;

import com.classrescue.model.*;
import com.classrescue.repository.TimetableRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ResourceAvailabilityService {

    /**
     * Checks whether a resource has an explicitly listed free period that fully covers the requested slot.
     * Unlisted resource availability is UNKNOWN and returns false — never invented!
     */
    public boolean hasExplicitFreePeriod(Resource resource, TimeSlot requestedSlot) {
        if (resource == null || requestedSlot == null || resource.getFreePeriods() == null) {
            return false;
        }
        for (TimeSlot free : resource.getFreePeriods()) {
            if (free.contains(requestedSlot)) {
                return true;
            }
        }
        return false;
    }

    public Optional<TimeSlot> getCoveringFreePeriod(Resource resource, TimeSlot requestedSlot) {
        if (resource == null || requestedSlot == null || resource.getFreePeriods() == null) {
            return Optional.empty();
        }
        return resource.getFreePeriods().stream()
                .filter(free -> free.contains(requestedSlot))
                .findFirst();
    }

    /**
     * Checks if a resource is marked unavailable during any overlapping portion of the slot.
     */
    public Optional<ResourceUnavailability> findActiveUnavailability(String resourceName,
                                                                     TimeSlot slot,
                                                                     List<ResourceUnavailability> unavailabilities) {
        if (resourceName == null || slot == null || unavailabilities == null) {
            return Optional.empty();
        }
        String target = TimetableRepository.normalizeResourceLookup(resourceName);
        for (ResourceUnavailability u : unavailabilities) {
            if (TimetableRepository.normalizeResourceLookup(u.getResourceName()).equals(target)
                    && u.getTimeSlot() != null
                    && u.getTimeSlot().overlaps(slot)) {
                return Optional.of(u);
            }
        }
        return Optional.empty();
    }

    public boolean isTeacherOccupied(String facultyName,
                                     TimeSlot slot,
                                     String excludeSessionId,
                                     List<TimetableSession> sessions) {
        String target = TimetableRepository.normalizeResourceLookup(facultyName);
        return sessions.stream()
                .filter(s -> excludeSessionId == null || !excludeSessionId.equals(s.getId()))
                .anyMatch(s -> TimetableRepository.normalizeResourceLookup(s.getFaculty()).equals(target)
                        && s.getTimeSlot() != null && s.getTimeSlot().overlaps(slot));
    }

    public boolean isRoomOccupied(String roomName,
                                  TimeSlot slot,
                                  String excludeSessionId,
                                  List<TimetableSession> sessions) {
        String target = TimetableRepository.normalizeResourceLookup(roomName);
        return sessions.stream()
                .filter(s -> excludeSessionId == null || !excludeSessionId.equals(s.getId()))
                .anyMatch(s -> TimetableRepository.normalizeResourceLookup(s.getRoom()).equals(target)
                        && s.getTimeSlot() != null && s.getTimeSlot().overlaps(slot));
    }

    public boolean isClassOccupied(String classGroup,
                                   TimeSlot slot,
                                   String excludeSessionId,
                                   List<TimetableSession> sessions) {
        String target = classGroup == null ? "" : classGroup.trim().toLowerCase();
        return sessions.stream()
                .filter(s -> excludeSessionId == null || !excludeSessionId.equals(s.getId()))
                .anyMatch(s -> s.getClassGroup() != null
                        && s.getClassGroup().trim().toLowerCase().equals(target)
                        && s.getTimeSlot() != null && s.getTimeSlot().overlaps(slot));
    }

    public boolean isSubjectCompatible(Resource teacher, String subject) {
        if (teacher == null || subject == null || teacher.getSubjects() == null || teacher.getSubjects().isEmpty()) {
            return false;
        }
        String subjLower = subject.trim().toLowerCase();
        for (String s : teacher.getSubjects()) {
            String tLower = s.trim().toLowerCase();
            if (tLower.equals(subjLower) || tLower.contains(subjLower) || subjLower.contains(tLower)) {
                return true;
            }
        }
        return false;
    }

    public boolean isResourceAvailableForChange(Resource resource,
                                                TimeSlot slot,
                                                String excludeSessionId,
                                                List<TimetableSession> sessions,
                                                List<ResourceUnavailability> unavailabilities) {
        if (resource == null || slot == null) return false;
        if (findActiveUnavailability(resource.getName(), slot, unavailabilities).isPresent()) {
            return false;
        }
        if (!hasExplicitFreePeriod(resource, slot)) {
            return false;
        }
        if (resource.getType() == ResourceType.TEACHER) {
            return !isTeacherOccupied(resource.getName(), slot, excludeSessionId, sessions);
        } else {
            return !isRoomOccupied(resource.getName(), slot, excludeSessionId, sessions);
        }
    }
}
