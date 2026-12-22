package com.classrescue.dto;

public class HealthResponse {
    private String status;
    private String service;
    private boolean schedulingEngineOperational;
    private boolean aiLive;
    private String aiModeLabel;
    private String persistenceMode;
    private String timestamp;
    private String attribution;

    public HealthResponse(String status, String service, boolean schedulingEngineOperational,
                          boolean aiLive, String aiModeLabel, String persistenceMode, String timestamp) {
        this.status = status;
        this.service = service;
        this.schedulingEngineOperational = schedulingEngineOperational;
        this.aiLive = aiLive;
        this.aiModeLabel = aiModeLabel;
        this.persistenceMode = persistenceMode;
        this.timestamp = timestamp;
        this.attribution = "Created by Yash Marathe | SY A";
    }

    public String getStatus() { return status; }
    public String getService() { return service; }
    public boolean isSchedulingEngineOperational() { return schedulingEngineOperational; }
    public boolean isAiLive() { return aiLive; }
    public String getAiModeLabel() { return aiModeLabel; }
    public String getPersistenceMode() { return persistenceMode; }
    public String getTimestamp() { return timestamp; }
    public String getAttribution() { return attribution; }
}
