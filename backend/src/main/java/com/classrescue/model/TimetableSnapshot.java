package com.classrescue.model;

import java.util.ArrayList;
import java.util.List;

public class TimetableSnapshot {
    private final String label;
    private final String disruptionId;
    private final List<TimetableSession> sessions;
    private final List<ResourceUnavailability> unavailabilities;

    public TimetableSnapshot(String label, String disruptionId,
                             List<TimetableSession> sessions,
                             List<ResourceUnavailability> unavailabilities) {
        this.label = label;
        this.disruptionId = disruptionId;
        this.sessions = new ArrayList<>();
        for (TimetableSession s : sessions) {
            this.sessions.add(s.copy());
        }
        this.unavailabilities = new ArrayList<>();
        for (ResourceUnavailability u : unavailabilities) {
            this.unavailabilities.add(u.copy());
        }
    }

    public String getLabel() { return label; }
    public String getDisruptionId() { return disruptionId; }
    public List<TimetableSession> getSessions() { return sessions; }
    public List<ResourceUnavailability> getUnavailabilities() { return unavailabilities; }
}
