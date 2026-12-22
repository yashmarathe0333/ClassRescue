package com.classrescue.dto;

import jakarta.validation.constraints.NotBlank;

public class ResolveRequest {
    @NotBlank(message = "Disruption message is required.")
    private String message;

    public ResolveRequest() {}
    public ResolveRequest(String message) { this.message = message; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
