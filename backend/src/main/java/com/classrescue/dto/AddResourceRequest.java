package com.classrescue.dto;

import com.classrescue.model.ResourceType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public class AddResourceRequest {
    @NotBlank(message = "Resource name is required.")
    private String name;
    private String displayName;
    @NotNull(message = "Resource type is required.")
    private ResourceType type;
    private String freeStartTime;
    private String freeEndTime;
    private List<String> subjects;
    private String department;
    private Integer capacity;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public ResourceType getType() { return type; }
    public void setType(ResourceType type) { this.type = type; }
    public String getFreeStartTime() { return freeStartTime; }
    public void setFreeStartTime(String freeStartTime) { this.freeStartTime = freeStartTime; }
    public String getFreeEndTime() { return freeEndTime; }
    public void setFreeEndTime(String freeEndTime) { this.freeEndTime = freeEndTime; }
    public List<String> getSubjects() { return subjects; }
    public void setSubjects(List<String> subjects) { this.subjects = subjects; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }
}
