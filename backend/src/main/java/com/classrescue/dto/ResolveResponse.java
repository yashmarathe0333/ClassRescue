package com.classrescue.dto;

import com.classrescue.model.*;

import java.util.ArrayList;
import java.util.List;

public class ResolveResponse {
    private String disruptionId;
    private DisruptionStatus status;
    private boolean applied;
    private String summary;
    private DisruptionRequest parsedDisruption;
    private List<TimetableSession> affectedSessions = new ArrayList<>();
    private List<ReplacementProposal> proposals = new ArrayList<>();
    private List<TimetableSession> updatedTimetable = new ArrayList<>();
    private List<StudentNotice> notices = new ArrayList<>();
    private ValidationResult validationResult;
    private String aiModeLabel;
    private String clarificationMessage;
    private String timestamp;

    public String getDisruptionId() { return disruptionId; }
    public void setDisruptionId(String disruptionId) { this.disruptionId = disruptionId; }
    public DisruptionStatus getStatus() { return status; }
    public void setStatus(DisruptionStatus status) { this.status = status; }
    public boolean isApplied() { return applied; }
    public void setApplied(boolean applied) { this.applied = applied; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public DisruptionRequest getParsedDisruption() { return parsedDisruption; }
    public void setParsedDisruption(DisruptionRequest parsedDisruption) { this.parsedDisruption = parsedDisruption; }
    public List<TimetableSession> getAffectedSessions() { return affectedSessions; }
    public void setAffectedSessions(List<TimetableSession> affectedSessions) { this.affectedSessions = affectedSessions; }
    public List<ReplacementProposal> getProposals() { return proposals; }
    public void setProposals(List<ReplacementProposal> proposals) { this.proposals = proposals; }
    public List<TimetableSession> getUpdatedTimetable() { return updatedTimetable; }
    public void setUpdatedTimetable(List<TimetableSession> updatedTimetable) { this.updatedTimetable = updatedTimetable; }
    public List<StudentNotice> getNotices() { return notices; }
    public void setNotices(List<StudentNotice> notices) { this.notices = notices; }
    public ValidationResult getValidationResult() { return validationResult; }
    public void setValidationResult(ValidationResult validationResult) { this.validationResult = validationResult; }
    public String getAiModeLabel() { return aiModeLabel; }
    public void setAiModeLabel(String aiModeLabel) { this.aiModeLabel = aiModeLabel; }
    public String getClarificationMessage() { return clarificationMessage; }
    public void setClarificationMessage(String clarificationMessage) { this.clarificationMessage = clarificationMessage; }
    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }
}
