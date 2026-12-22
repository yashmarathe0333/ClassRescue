package com.classrescue.dto;

import com.classrescue.model.ResourceUnavailability;
import com.classrescue.model.TimetableSession;

import java.util.List;

public class TimetableResponse {
    private List<TimetableSession> currentSessions;
    private List<TimetableSession> originalSessions;
    private List<ResourceUnavailability> activeUnavailabilities;
    private List<String> timeSlots;
    private List<String> classGroups;
    private ValidationResult validationResult;
    private boolean canUndo;
    private int resolvedDisruptions;

    public List<TimetableSession> getCurrentSessions() { return currentSessions; }
    public void setCurrentSessions(List<TimetableSession> currentSessions) { this.currentSessions = currentSessions; }
    public List<TimetableSession> getOriginalSessions() { return originalSessions; }
    public void setOriginalSessions(List<TimetableSession> originalSessions) { this.originalSessions = originalSessions; }
    public List<ResourceUnavailability> getActiveUnavailabilities() { return activeUnavailabilities; }
    public void setActiveUnavailabilities(List<ResourceUnavailability> activeUnavailabilities) { this.activeUnavailabilities = activeUnavailabilities; }
    public List<String> getTimeSlots() { return timeSlots; }
    public void setTimeSlots(List<String> timeSlots) { this.timeSlots = timeSlots; }
    public List<String> getClassGroups() { return classGroups; }
    public void setClassGroups(List<String> classGroups) { this.classGroups = classGroups; }
    public ValidationResult getValidationResult() { return validationResult; }
    public void setValidationResult(ValidationResult validationResult) { this.validationResult = validationResult; }
    public boolean isCanUndo() { return canUndo; }
    public void setCanUndo(boolean canUndo) { this.canUndo = canUndo; }
    public int getResolvedDisruptions() { return resolvedDisruptions; }
    public void setResolvedDisruptions(int resolvedDisruptions) { this.resolvedDisruptions = resolvedDisruptions; }
}
