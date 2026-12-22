package com.classrescue.model;

public class DisruptionRequest {
    private ResourceType resourceType;
    private String resourceName;
    private DisruptionType disruptionType;
    private String startTime; // "11:00" or null
    private String endTime;   // "13:00" or null
    private DisruptionScope scope;
    private ConfidenceLevel confidence;
    private String rawMessage;
    private boolean ambiguous;
    private String clarificationQuestion;
    private String aiSource; // "GEMINI_API" or "DEMO_RULE_BASED"
    private String aiModeLabel;

    public DisruptionRequest() {}

    public TimeSlot toAffectedWindow(String dayStart, String dayEnd) {
        if (scope == DisruptionScope.FULL_DAY) {
            return new TimeSlot(dayStart, dayEnd);
        }
        String effectiveStart = (startTime != null && !startTime.isBlank()) ? TimeSlot.normalize(startTime) : dayStart;
        String effectiveEnd = (endTime != null && !endTime.isBlank()) ? TimeSlot.normalize(endTime) : dayEnd;
        return new TimeSlot(effectiveStart, effectiveEnd);
    }

    public ResourceType getResourceType() { return resourceType; }
    public void setResourceType(ResourceType resourceType) { this.resourceType = resourceType; }
    public String getResourceName() { return resourceName; }
    public void setResourceName(String resourceName) { this.resourceName = resourceName; }
    public DisruptionType getDisruptionType() { return disruptionType; }
    public void setDisruptionType(DisruptionType disruptionType) { this.disruptionType = disruptionType; }
    public String getStartTime() { return startTime; }
    public void setStartTime(String startTime) { this.startTime = startTime; }
    public String getEndTime() { return endTime; }
    public void setEndTime(String endTime) { this.endTime = endTime; }
    public DisruptionScope getScope() { return scope; }
    public void setScope(DisruptionScope scope) { this.scope = scope; }
    public ConfidenceLevel getConfidence() { return confidence; }
    public void setConfidence(ConfidenceLevel confidence) { this.confidence = confidence; }
    public String getRawMessage() { return rawMessage; }
    public void setRawMessage(String rawMessage) { this.rawMessage = rawMessage; }
    public boolean isAmbiguous() { return ambiguous; }
    public void setAmbiguous(boolean ambiguous) { this.ambiguous = ambiguous; }
    public String getClarificationQuestion() { return clarificationQuestion; }
    public void setClarificationQuestion(String clarificationQuestion) { this.clarificationQuestion = clarificationQuestion; }
    public String getAiSource() { return aiSource; }
    public void setAiSource(String aiSource) { this.aiSource = aiSource; }
    public String getAiModeLabel() { return aiModeLabel; }
    public void setAiModeLabel(String aiModeLabel) { this.aiModeLabel = aiModeLabel; }
}
