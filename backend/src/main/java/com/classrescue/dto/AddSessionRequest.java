package com.classrescue.dto;

import com.classrescue.model.ResourceType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class AddSessionRequest {
    @NotBlank(message = "Class group is required.")
    private String classGroup;
    @NotBlank(message = "Subject is required.")
    private String subject;
    @NotNull(message = "Session room type (CLASSROOM or LAB) is required.")
    private ResourceType requiredRoomType;
    @NotBlank(message = "Faculty name is required.")
    private String faculty;
    @NotBlank(message = "Room name is required.")
    private String room;
    @NotBlank(message = "Start time is required.")
    private String startTime;
    @NotBlank(message = "End time is required.")
    private String endTime;

    public String getClassGroup() { return classGroup; }
    public void setClassGroup(String classGroup) { this.classGroup = classGroup; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public ResourceType getRequiredRoomType() { return requiredRoomType; }
    public void setRequiredRoomType(ResourceType requiredRoomType) { this.requiredRoomType = requiredRoomType; }
    public String getFaculty() { return faculty; }
    public void setFaculty(String faculty) { this.faculty = faculty; }
    public String getRoom() { return room; }
    public void setRoom(String room) { this.room = room; }
    public String getStartTime() { return startTime; }
    public void setStartTime(String startTime) { this.startTime = startTime; }
    public String getEndTime() { return endTime; }
    public void setEndTime(String endTime) { this.endTime = endTime; }
}
