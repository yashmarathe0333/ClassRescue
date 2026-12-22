package com.classrescue.model;

public class TimetableSession {
    private String id;
    private String classGroup;
    private String subject;
    private ResourceType requiredRoomType; // CLASSROOM or LAB
    private String faculty;
    private String room;
    private TimeSlot timeSlot;
    private SessionStatus status = SessionStatus.NORMAL;
    private String changeReason;
    private String disruptionId;

    // Original metadata for diff comparison
    private String originalFaculty;
    private String originalRoom;
    private TimeSlot originalTimeSlot;
    private boolean modified;

    public TimetableSession() {}

    public TimetableSession(String id, String classGroup, String subject, ResourceType requiredRoomType,
                            String faculty, String room, TimeSlot timeSlot) {
        this.id = id;
        this.classGroup = classGroup;
        this.subject = subject;
        this.requiredRoomType = requiredRoomType;
        this.faculty = faculty;
        this.room = room;
        this.timeSlot = timeSlot;
        this.originalFaculty = faculty;
        this.originalRoom = room;
        this.originalTimeSlot = timeSlot != null ? timeSlot.copy() : null;
        this.status = SessionStatus.NORMAL;
        this.modified = false;
    }

    public TimetableSession copy() {
        TimetableSession c = new TimetableSession();
        c.id = this.id;
        c.classGroup = this.classGroup;
        c.subject = this.subject;
        c.requiredRoomType = this.requiredRoomType;
        c.faculty = this.faculty;
        c.room = this.room;
        c.timeSlot = this.timeSlot != null ? this.timeSlot.copy() : null;
        c.status = this.status;
        c.changeReason = this.changeReason;
        c.disruptionId = this.disruptionId;
        c.originalFaculty = this.originalFaculty;
        c.originalRoom = this.originalRoom;
        c.originalTimeSlot = this.originalTimeSlot != null ? this.originalTimeSlot.copy() : null;
        c.modified = this.modified;
        return c;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getClassGroup() { return classGroup; }
    public void setClassGroup(String classGroup) { this.classGroup = classGroup; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public ResourceType getRequiredRoomType() { return requiredRoomType; }
    public void setRequiredRoomType(ResourceType requiredRoomType) { this.requiredRoomType = requiredRoomType; }
    public String getFaculty() { return faculty; }
    public void setFaculty(String faculty) { this.faculty = faculty; }
    public String getRoom() { return room; }
    public void setRoom(String room) { this.room = room; }
    public TimeSlot getTimeSlot() { return timeSlot; }
    public void setTimeSlot(TimeSlot timeSlot) { this.timeSlot = timeSlot; }
    public SessionStatus getStatus() { return status; }
    public void setStatus(SessionStatus status) { this.status = status; }
    public String getChangeReason() { return changeReason; }
    public void setChangeReason(String changeReason) { this.changeReason = changeReason; }
    public String getDisruptionId() { return disruptionId; }
    public void setDisruptionId(String disruptionId) { this.disruptionId = disruptionId; }
    public String getOriginalFaculty() { return originalFaculty; }
    public void setOriginalFaculty(String originalFaculty) { this.originalFaculty = originalFaculty; }
    public String getOriginalRoom() { return originalRoom; }
    public void setOriginalRoom(String originalRoom) { this.originalRoom = originalRoom; }
    public TimeSlot getOriginalTimeSlot() { return originalTimeSlot; }
    public void setOriginalTimeSlot(TimeSlot originalTimeSlot) { this.originalTimeSlot = originalTimeSlot; }
    public boolean isModified() { return modified; }
    public void setModified(boolean modified) { this.modified = modified; }
}
