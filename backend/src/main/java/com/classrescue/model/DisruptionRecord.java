package com.classrescue.model;

import com.classrescue.dto.ValidationResult;

import java.util.ArrayList;
import java.util.List;

public class DisruptionRecord {
    private String id;
    private String rawMessage;
    private DisruptionRequest parsedDisruption;
    private DisruptionStatus status;
    private String timestamp;
    private String summary;
    private List<ReplacementProposal> proposals = new ArrayList<>();
    private List<StudentNotice> notices = new ArrayList<>();
    private List<TimetableSession> beforeSnapshot = new ArrayList<>();
    private List<TimetableSession> afterSnapshot = new ArrayList<>();
    private ValidationResult validationResult;
    private boolean applied;
    private String aiModeLabel;

    public DisruptionRecord() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getRawMessage() { return rawMessage; }
    public void setRawMessage(String rawMessage) { this.rawMessage = rawMessage; }
    public DisruptionRequest getParsedDisruption() { return parsedDisruption; }
    public void setParsedDisruption(DisruptionRequest parsedDisruption) { this.parsedDisruption = parsedDisruption; }
    public DisruptionStatus getStatus() { return status; }
    public void setStatus(DisruptionStatus status) { this.status = status; }
    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public List<ReplacementProposal> getProposals() { return proposals; }
    public void setProposals(List<ReplacementProposal> proposals) { this.proposals = proposals; }
    public List<StudentNotice> getNotices() { return notices; }
    public void setNotices(List<StudentNotice> notices) { this.notices = notices; }
    public List<TimetableSession> getBeforeSnapshot() { return beforeSnapshot; }
    public void setBeforeSnapshot(List<TimetableSession> beforeSnapshot) { this.beforeSnapshot = beforeSnapshot; }
    public List<TimetableSession> getAfterSnapshot() { return afterSnapshot; }
    public void setAfterSnapshot(List<TimetableSession> afterSnapshot) { this.afterSnapshot = afterSnapshot; }
    public ValidationResult getValidationResult() { return validationResult; }
    public void setValidationResult(ValidationResult validationResult) { this.validationResult = validationResult; }
    public boolean isApplied() { return applied; }
    public void setApplied(boolean applied) { this.applied = applied; }
    public String getAiModeLabel() { return aiModeLabel; }
    public void setAiModeLabel(String aiModeLabel) { this.aiModeLabel = aiModeLabel; }
}
