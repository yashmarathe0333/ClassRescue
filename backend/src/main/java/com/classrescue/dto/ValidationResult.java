package com.classrescue.dto;

import java.util.ArrayList;
import java.util.List;

public class ValidationResult {
    private boolean valid;
    private boolean teacherCheckPassed = true;
    private boolean classCheckPassed = true;
    private boolean roomCheckPassed = true;
    private boolean labCompatibilityPassed = true;
    private boolean availabilityPassed = true;
    private List<ConflictDetail> conflicts = new ArrayList<>();
    private String summary;

    public ValidationResult() {}

    public void addConflict(ConflictDetail detail) {
        this.conflicts.add(detail);
        this.valid = false;
        switch (detail.getType()) {
            case "TEACHER_CLASH" -> this.teacherCheckPassed = false;
            case "CLASS_CLASH" -> this.classCheckPassed = false;
            case "ROOM_CLASH" -> this.roomCheckPassed = false;
            case "LAB_COMPATIBILITY" -> this.labCompatibilityPassed = false;
            case "UNAVAILABLE_RESOURCE", "AVAILABILITY_UNKNOWN" -> this.availabilityPassed = false;
            default -> {}
        }
    }

    public boolean isValid() { return valid; }
    public void setValid(boolean valid) { this.valid = valid; }
    public boolean isTeacherCheckPassed() { return teacherCheckPassed; }
    public void setTeacherCheckPassed(boolean teacherCheckPassed) { this.teacherCheckPassed = teacherCheckPassed; }
    public boolean isClassCheckPassed() { return classCheckPassed; }
    public void setClassCheckPassed(boolean classCheckPassed) { this.classCheckPassed = classCheckPassed; }
    public boolean isRoomCheckPassed() { return roomCheckPassed; }
    public void setRoomCheckPassed(boolean roomCheckPassed) { this.roomCheckPassed = roomCheckPassed; }
    public boolean isLabCompatibilityPassed() { return labCompatibilityPassed; }
    public void setLabCompatibilityPassed(boolean labCompatibilityPassed) { this.labCompatibilityPassed = labCompatibilityPassed; }
    public boolean isAvailabilityPassed() { return availabilityPassed; }
    public void setAvailabilityPassed(boolean availabilityPassed) { this.availabilityPassed = availabilityPassed; }
    public List<ConflictDetail> getConflicts() { return conflicts; }
    public void setConflicts(List<ConflictDetail> conflicts) { this.conflicts = conflicts; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
}
