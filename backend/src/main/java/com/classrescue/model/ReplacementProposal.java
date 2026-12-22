package com.classrescue.model;

import com.classrescue.dto.ValidationResult;

public class ReplacementProposal {
    private String sessionId;
    private String classGroup;
    private String subject;
    private ResourceType requiredRoomType;

    private String originalFaculty;
    private String originalRoom;
    private TimeSlot originalTimeSlot;

    private String proposedFaculty;
    private String proposedRoom;
    private TimeSlot proposedTimeSlot;

    private String disruptionReason;
    private String explanation;
    private boolean resolvable;
    private boolean applied;
    private String unresolvedReason;
    private ValidationResult validationResult;

    public ReplacementProposal() {}

    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
    public String getClassGroup() { return classGroup; }
    public void setClassGroup(String classGroup) { this.classGroup = classGroup; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public ResourceType getRequiredRoomType() { return requiredRoomType; }
    public void setRequiredRoomType(ResourceType requiredRoomType) { this.requiredRoomType = requiredRoomType; }
    public String getOriginalFaculty() { return originalFaculty; }
    public void setOriginalFaculty(String originalFaculty) { this.originalFaculty = originalFaculty; }
    public String getOriginalRoom() { return originalRoom; }
    public void setOriginalRoom(String originalRoom) { this.originalRoom = originalRoom; }
    public TimeSlot getOriginalTimeSlot() { return originalTimeSlot; }
    public void setOriginalTimeSlot(TimeSlot originalTimeSlot) { this.originalTimeSlot = originalTimeSlot; }
    public String getProposedFaculty() { return proposedFaculty; }
    public void setProposedFaculty(String proposedFaculty) { this.proposedFaculty = proposedFaculty; }
    public String getProposedRoom() { return proposedRoom; }
    public void setProposedRoom(String proposedRoom) { this.proposedRoom = proposedRoom; }
    public TimeSlot getProposedTimeSlot() { return proposedTimeSlot; }
    public void setProposedTimeSlot(TimeSlot proposedTimeSlot) { this.proposedTimeSlot = proposedTimeSlot; }
    public String getDisruptionReason() { return disruptionReason; }
    public void setDisruptionReason(String disruptionReason) { this.disruptionReason = disruptionReason; }
    public String getExplanation() { return explanation; }
    public void setExplanation(String explanation) { this.explanation = explanation; }
    public boolean isResolvable() { return resolvable; }
    public void setResolvable(boolean resolvable) { this.resolvable = resolvable; }
    public boolean isApplied() { return applied; }
    public void setApplied(boolean applied) { this.applied = applied; }
    public String getUnresolvedReason() { return unresolvedReason; }
    public void setUnresolvedReason(String unresolvedReason) { this.unresolvedReason = unresolvedReason; }
    public ValidationResult getValidationResult() { return validationResult; }
    public void setValidationResult(ValidationResult validationResult) { this.validationResult = validationResult; }
}
