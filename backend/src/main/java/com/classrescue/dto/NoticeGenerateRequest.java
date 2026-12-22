package com.classrescue.dto;

import jakarta.validation.constraints.NotBlank;

public class NoticeGenerateRequest {
    private String disruptionId;
    private String sessionId;

    public NoticeGenerateRequest() {}

    public String getDisruptionId() { return disruptionId; }
    public void setDisruptionId(String disruptionId) { this.disruptionId = disruptionId; }
    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
}
