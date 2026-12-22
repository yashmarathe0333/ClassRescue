package com.classrescue.dto;

import com.classrescue.model.Resource;
import com.classrescue.model.ResourceUnavailability;

import java.util.List;

public class ResourcesResponse {
    private List<Resource> teachers;
    private List<Resource> rooms;
    private List<Resource> labs;
    private List<ResourceUnavailability> activeUnavailabilities;

    public ResourcesResponse(List<Resource> teachers, List<Resource> rooms,
                             List<Resource> labs, List<ResourceUnavailability> activeUnavailabilities) {
        this.teachers = teachers;
        this.rooms = rooms;
        this.labs = labs;
        this.activeUnavailabilities = activeUnavailabilities;
    }

    public List<Resource> getTeachers() { return teachers; }
    public List<Resource> getRooms() { return rooms; }
    public List<Resource> getLabs() { return labs; }
    public List<ResourceUnavailability> getActiveUnavailabilities() { return activeUnavailabilities; }
}
