package com.classrescue.dto;

import com.classrescue.model.TimetableSession;

import java.util.List;

public class UndoResponse {
    private boolean undone;
    private String message;
    private List<TimetableSession> currentTimetable;
    private ValidationResult validationResult;
    private boolean canUndo;

    public UndoResponse(boolean undone, String message, List<TimetableSession> currentTimetable,
                        ValidationResult validationResult, boolean canUndo) {
        this.undone = undone;
        this.message = message;
        this.currentTimetable = currentTimetable;
        this.validationResult = validationResult;
        this.canUndo = canUndo;
    }

    public boolean isUndone() { return undone; }
    public String getMessage() { return message; }
    public List<TimetableSession> getCurrentTimetable() { return currentTimetable; }
    public ValidationResult getValidationResult() { return validationResult; }
    public boolean isCanUndo() { return canUndo; }
}
