package com.classrescue.dto;

import java.util.List;
import java.util.Map;

public class SummaryResponse {
    private int totalScheduledLectures;
    private int affectedLectures;
    private int modifiedLectures;
    private int availableTeachers;
    private int availableRoomsAndLabs;
    private int totalTeachers;
    private int totalRoomsAndLabs;
    private int resolvedDisruptions;
    private int totalDisruptions;
    private boolean aiLive;
    private String aiModeLabel;
    private boolean schedulingEngineOperational;
    private boolean timetableValid;
    private String persistenceMode;
    private List<Map<String, Object>> resourceUtilization;
    private List<Map<String, Object>> sessionStatusDistribution;

    public int getTotalScheduledLectures() { return totalScheduledLectures; }
    public void setTotalScheduledLectures(int totalScheduledLectures) { this.totalScheduledLectures = totalScheduledLectures; }
    public int getAffectedLectures() { return affectedLectures; }
    public void setAffectedLectures(int affectedLectures) { this.affectedLectures = affectedLectures; }
    public int getModifiedLectures() { return modifiedLectures; }
    public void setModifiedLectures(int modifiedLectures) { this.modifiedLectures = modifiedLectures; }
    public int getAvailableTeachers() { return availableTeachers; }
    public void setAvailableTeachers(int availableTeachers) { this.availableTeachers = availableTeachers; }
    public int getAvailableRoomsAndLabs() { return availableRoomsAndLabs; }
    public void setAvailableRoomsAndLabs(int availableRoomsAndLabs) { this.availableRoomsAndLabs = availableRoomsAndLabs; }
    public int getTotalTeachers() { return totalTeachers; }
    public void setTotalTeachers(int totalTeachers) { this.totalTeachers = totalTeachers; }
    public int getTotalRoomsAndLabs() { return totalRoomsAndLabs; }
    public void setTotalRoomsAndLabs(int totalRoomsAndLabs) { this.totalRoomsAndLabs = totalRoomsAndLabs; }
    public int getResolvedDisruptions() { return resolvedDisruptions; }
    public void setResolvedDisruptions(int resolvedDisruptions) { this.resolvedDisruptions = resolvedDisruptions; }
    public int getTotalDisruptions() { return totalDisruptions; }
    public void setTotalDisruptions(int totalDisruptions) { this.totalDisruptions = totalDisruptions; }
    public boolean isAiLive() { return aiLive; }
    public void setAiLive(boolean aiLive) { this.aiLive = aiLive; }
    public String getAiModeLabel() { return aiModeLabel; }
    public void setAiModeLabel(String aiModeLabel) { this.aiModeLabel = aiModeLabel; }
    public boolean isSchedulingEngineOperational() { return schedulingEngineOperational; }
    public void setSchedulingEngineOperational(boolean schedulingEngineOperational) { this.schedulingEngineOperational = schedulingEngineOperational; }
    public boolean isTimetableValid() { return timetableValid; }
    public void setTimetableValid(boolean timetableValid) { this.timetableValid = timetableValid; }
    public String getPersistenceMode() { return persistenceMode; }
    public void setPersistenceMode(String persistenceMode) { this.persistenceMode = persistenceMode; }
    public List<Map<String, Object>> getResourceUtilization() { return resourceUtilization; }
    public void setResourceUtilization(List<Map<String, Object>> resourceUtilization) { this.resourceUtilization = resourceUtilization; }
    public List<Map<String, Object>> getSessionStatusDistribution() { return sessionStatusDistribution; }
    public void setSessionStatusDistribution(List<Map<String, Object>> sessionStatusDistribution) { this.sessionStatusDistribution = sessionStatusDistribution; }
}
