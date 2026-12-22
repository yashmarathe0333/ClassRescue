package com.classrescue.model;

public class StudentNotice {
    private String id;
    private String sessionId;
    private String classGroup;
    private String subject;
    private String message;
    private String originalSummary;
    private String updatedSummary;
    private String generatedAt;

    public StudentNotice() {}

    public StudentNotice(String id, String sessionId, String classGroup, String subject,
                         String message, String originalSummary, String updatedSummary, String generatedAt) {
        this.id = id;
        this.sessionId = sessionId;
        this.classGroup = classGroup;
        this.subject = subject;
        this.message = message;
        this.originalSummary = originalSummary;
        this.updatedSummary = updatedSummary;
        this.generatedAt = generatedAt;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
    public String getClassGroup() { return classGroup; }
    public void setClassGroup(String classGroup) { this.classGroup = classGroup; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getOriginalSummary() { return originalSummary; }
    public void setOriginalSummary(String originalSummary) { this.originalSummary = originalSummary; }
    public String getUpdatedSummary() { return updatedSummary; }
    public void setUpdatedSummary(String updatedSummary) { this.updatedSummary = updatedSummary; }
    public String getGeneratedAt() { return generatedAt; }
    public void setGeneratedAt(String generatedAt) { this.generatedAt = generatedAt; }
}
