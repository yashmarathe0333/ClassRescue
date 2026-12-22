package com.classrescue.model;

public class ResourceUnavailability {
    private String id;
    private String disruptionId;
    private ResourceType resourceType;
    private String resourceName;
    private TimeSlot timeSlot;
    private DisruptionType disruptionType;
    private String reason;

    public ResourceUnavailability() {}

    public ResourceUnavailability(String id, String disruptionId, ResourceType resourceType,
                                  String resourceName, TimeSlot timeSlot, DisruptionType disruptionType, String reason) {
        this.id = id;
        this.disruptionId = disruptionId;
        this.resourceType = resourceType;
        this.resourceName = resourceName;
        this.timeSlot = timeSlot;
        this.disruptionType = disruptionType;
        this.reason = reason;
    }

    public ResourceUnavailability copy() {
        return new ResourceUnavailability(id, disruptionId, resourceType, resourceName,
                timeSlot != null ? timeSlot.copy() : null, disruptionType, reason);
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getDisruptionId() { return disruptionId; }
    public void setDisruptionId(String disruptionId) { this.disruptionId = disruptionId; }
    public ResourceType getResourceType() { return resourceType; }
    public void setResourceType(ResourceType resourceType) { this.resourceType = resourceType; }
    public String getResourceName() { return resourceName; }
    public void setResourceName(String resourceName) { this.resourceName = resourceName; }
    public TimeSlot getTimeSlot() { return timeSlot; }
    public void setTimeSlot(TimeSlot timeSlot) { this.timeSlot = timeSlot; }
    public DisruptionType getDisruptionType() { return disruptionType; }
    public void setDisruptionType(DisruptionType disruptionType) { this.disruptionType = disruptionType; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}
