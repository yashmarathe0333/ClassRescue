package com.classrescue.dto;

public class ConflictDetail {
    private String type; // TEACHER_CLASH, CLASS_CLASH, ROOM_CLASH, LAB_COMPATIBILITY, UNAVAILABLE_RESOURCE, AVAILABILITY_UNKNOWN
    private String message;
    private String sessionAId;
    private String sessionBId;
    private String resourceName;
    private String timeSlotLabel;

    public ConflictDetail() {}

    public ConflictDetail(String type, String message, String sessionAId, String sessionBId, String resourceName, String timeSlotLabel) {
        this.type = type;
        this.message = message;
        this.sessionAId = sessionAId;
        this.sessionBId = sessionBId;
        this.resourceName = resourceName;
        this.timeSlotLabel = timeSlotLabel;
    }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getSessionAId() { return sessionAId; }
    public void setSessionAId(String sessionAId) { this.sessionAId = sessionAId; }
    public String getSessionBId() { return sessionBId; }
    public void setSessionBId(String sessionBId) { this.sessionBId = sessionBId; }
    public String getResourceName() { return resourceName; }
    public void setResourceName(String resourceName) { this.resourceName = resourceName; }
    public String getTimeSlotLabel() { return timeSlotLabel; }
    public void setTimeSlotLabel(String timeSlotLabel) { this.timeSlotLabel = timeSlotLabel; }
}
