package com.classrescue.model;

import java.util.ArrayList;
import java.util.List;

public class Resource {
    private String id;
    private String name;
    private String displayName;
    private ResourceType type;
    private List<TimeSlot> freePeriods = new ArrayList<>();
    private List<String> subjects = new ArrayList<>();
    private String department;
    private Integer capacity;

    public Resource() {}

    public Resource(String id, String name, String displayName, ResourceType type,
                    List<TimeSlot> freePeriods, List<String> subjects, String department, Integer capacity) {
        this.id = id;
        this.name = name;
        this.displayName = displayName;
        this.type = type;
        this.freePeriods = freePeriods != null ? new ArrayList<>(freePeriods) : new ArrayList<>();
        this.subjects = subjects != null ? new ArrayList<>(subjects) : new ArrayList<>();
        this.department = department;
        this.capacity = capacity;
    }

    public Resource copy() {
        List<TimeSlot> periodsCopy = new ArrayList<>();
        for (TimeSlot slot : freePeriods) {
            periodsCopy.add(slot.copy());
        }
        return new Resource(id, name, displayName, type, periodsCopy, new ArrayList<>(subjects), department, capacity);
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public ResourceType getType() { return type; }
    public void setType(ResourceType type) { this.type = type; }
    public List<TimeSlot> getFreePeriods() { return freePeriods; }
    public void setFreePeriods(List<TimeSlot> freePeriods) { this.freePeriods = freePeriods; }
    public List<String> getSubjects() { return subjects; }
    public void setSubjects(List<String> subjects) { this.subjects = subjects; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }
}
