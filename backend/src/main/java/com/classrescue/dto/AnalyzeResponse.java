package com.classrescue.dto;

import com.classrescue.model.DisruptionRequest;
import com.classrescue.model.ReplacementProposal;
import com.classrescue.model.TimetableSession;

import java.util.ArrayList;
import java.util.List;

public class AnalyzeResponse {
    private DisruptionRequest parsedDisruption;
    private List<TimetableSession> affectedSessions = new ArrayList<>();
    private List<ReplacementProposal> proposals = new ArrayList<>();
    private boolean needsClarification;
    private String clarificationMessage;
    private String status;
    private String aiModeLabel;
    private String summary;

    public DisruptionRequest getParsedDisruption() { return parsedDisruption; }
    public void setParsedDisruption(DisruptionRequest parsedDisruption) { this.parsedDisruption = parsedDisruption; }
    public List<TimetableSession> getAffectedSessions() { return affectedSessions; }
    public void setAffectedSessions(List<TimetableSession> affectedSessions) { this.affectedSessions = affectedSessions; }
    public List<ReplacementProposal> getProposals() { return proposals; }
    public void setProposals(List<ReplacementProposal> proposals) { this.proposals = proposals; }
    public boolean isNeedsClarification() { return needsClarification; }
    public void setNeedsClarification(boolean needsClarification) { this.needsClarification = needsClarification; }
    public String getClarificationMessage() { return clarificationMessage; }
    public void setClarificationMessage(String clarificationMessage) { this.clarificationMessage = clarificationMessage; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getAiModeLabel() { return aiModeLabel; }
    public void setAiModeLabel(String aiModeLabel) { this.aiModeLabel = aiModeLabel; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
}
