package com.classrescue.service;

import com.classrescue.model.ReplacementProposal;
import com.classrescue.model.ResourceType;
import com.classrescue.model.StudentNotice;
import com.classrescue.model.TimeSlot;
import com.classrescue.model.TimetableSession;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class NoticeGenerationService {

    /**
     * Generates concise student notices ONLY from actually applied/committed timetable changes.
     */
    public List<StudentNotice> generateFromProposals(List<ReplacementProposal> proposals) {
        List<StudentNotice> notices = new ArrayList<>();
        if (proposals == null) return notices;

        for (ReplacementProposal p : proposals) {
            if (!p.isApplied() || !p.isResolvable()) {
                continue;
            }
            notices.add(buildNotice(
                    p.getSessionId(),
                    p.getClassGroup(),
                    p.getSubject(),
                    p.getRequiredRoomType(),
                    p.getOriginalFaculty(),
                    p.getOriginalRoom(),
                    p.getOriginalTimeSlot(),
                    p.getProposedFaculty(),
                    p.getProposedRoom(),
                    p.getProposedTimeSlot()
            ));
        }
        return notices;
    }

    public List<StudentNotice> generateFromModifiedSessions(List<TimetableSession> sessions) {
        List<StudentNotice> notices = new ArrayList<>();
        if (sessions == null) return notices;

        for (TimetableSession s : sessions) {
            if (!s.isModified()) continue;
            notices.add(buildNotice(
                    s.getId(),
                    s.getClassGroup(),
                    s.getSubject(),
                    s.getRequiredRoomType(),
                    s.getOriginalFaculty(),
                    s.getOriginalRoom(),
                    s.getOriginalTimeSlot(),
                    s.getFaculty(),
                    s.getRoom(),
                    s.getTimeSlot()
            ));
        }
        return notices;
    }

    private StudentNotice buildNotice(String sessionId,
                                      String classGroup,
                                      String subject,
                                      ResourceType requiredRoomType,
                                      String oldFaculty,
                                      String oldRoom,
                                      TimeSlot oldSlot,
                                      String newFaculty,
                                      String newRoom,
                                      TimeSlot newSlot) {
        boolean timeChanged = !oldSlot.equals(newSlot);
        boolean facultyChanged = !oldFaculty.equalsIgnoreCase(newFaculty);
        boolean roomChanged = !oldRoom.equalsIgnoreCase(newRoom);

        String oldRoomLabel = formatRoom(oldRoom, requiredRoomType);
        String newRoomLabel = formatRoom(newRoom, requiredRoomType);
        String sessionLabel = requiredRoomType == ResourceType.LAB ? subject : subject + " lecture";

        String message;
        if (timeChanged && !facultyChanged) {
            message = String.format(
                    "Notice for %s: Today's %s has been shifted from %s to %s. The session will now take place in %s.",
                    classGroup,
                    sessionLabel,
                    oldSlot.getLabel(),
                    newSlot.getLabel(),
                    newRoomLabel
            );
        } else if (timeChanged && facultyChanged) {
            message = String.format(
                    "Notice for %s: Today's %s has been shifted from %s to %s and will be conducted by %s sir in %s instead of %s sir in %s.",
                    classGroup,
                    sessionLabel,
                    oldSlot.getLabel(),
                    newSlot.getLabel(),
                    newFaculty,
                    newRoomLabel,
                    oldFaculty,
                    oldRoomLabel
            );
        } else if (facultyChanged && roomChanged) {
            message = String.format(
                    "Notice for %s: Today's %s from %s to %s will be conducted by %s sir in %s instead of %s sir in %s.",
                    classGroup,
                    sessionLabel,
                    TimeSlot.format12Hour(newSlot.getStartTime()),
                    TimeSlot.format12Hour(newSlot.getEndTime()),
                    newFaculty,
                    newRoomLabel,
                    oldFaculty,
                    oldRoomLabel
            );
        } else if (facultyChanged) {
            message = String.format(
                    "Notice for %s: Today's %s from %s to %s will be conducted by %s sir in %s instead of %s sir.",
                    classGroup,
                    sessionLabel,
                    TimeSlot.format12Hour(newSlot.getStartTime()),
                    TimeSlot.format12Hour(newSlot.getEndTime()),
                    newFaculty,
                    newRoomLabel,
                    oldFaculty
            );
        } else if (roomChanged) {
            message = String.format(
                    "Notice for %s: Today's %s from %s to %s will now be held in %s instead of %s with %s sir.",
                    classGroup,
                    sessionLabel,
                    TimeSlot.format12Hour(newSlot.getStartTime()),
                    TimeSlot.format12Hour(newSlot.getEndTime()),
                    newRoomLabel,
                    oldRoomLabel,
                    newFaculty
            );
        } else {
            message = String.format(
                    "Notice for %s: Today's %s remains scheduled from %s to %s in %s with %s sir.",
                    classGroup,
                    sessionLabel,
                    TimeSlot.format12Hour(newSlot.getStartTime()),
                    TimeSlot.format12Hour(newSlot.getEndTime()),
                    newRoomLabel,
                    newFaculty
            );
        }

        String origSummary = oldSlot.getLabel() + " • " + oldFaculty + " • " + oldRoomLabel;
        String updSummary = newSlot.getLabel() + " • " + newFaculty + " • " + newRoomLabel;

        return new StudentNotice(
                "notice-" + UUID.randomUUID().toString().substring(0, 8),
                sessionId,
                classGroup,
                subject,
                message,
                origSummary,
                updSummary,
                Instant.now().toString()
        );
    }

    private String formatRoom(String room, ResourceType type) {
        if (room == null) return "";
        if (room.toLowerCase().startsWith("lab") || room.toLowerCase().startsWith("room")) {
            return room;
        }
        return type == ResourceType.LAB ? room : "Room " + room;
    }
}
