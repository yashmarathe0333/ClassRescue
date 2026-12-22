package com.classrescue.repository;

import com.classrescue.model.*;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class TimetableRepository {

    public static final String DAY_START = "10:00";
    public static final String DAY_END = "13:00";
    public static final List<TimeSlot> STANDARD_SLOTS = List.of(
            new TimeSlot("10:00", "11:00"),
            new TimeSlot("11:00", "12:00"),
            new TimeSlot("12:00", "13:00")
    );

    private final Object lock = new Object();
    private List<TimetableSession> originalSessions = new ArrayList<>();
    private List<TimetableSession> currentSessions = new ArrayList<>();
    private Map<String, Resource> resources = new LinkedHashMap<>();
    private List<ResourceUnavailability> activeUnavailabilities = new ArrayList<>();
    private List<DisruptionRecord> history = new ArrayList<>();
    private Deque<TimetableSnapshot> undoStack = new ArrayDeque<>();
    private Map<String, DisruptionRecord> historyById = new ConcurrentHashMap<>();

    public TimetableRepository() {
        resetToOfficialDemo();
    }

    /**
     * Exact official sample dataset from the AIgnite 2026 problem statement PDF.
     * Unlisted resource availability is intentionally left EMPTY (unknown) — never invented!
     */
    public void resetToOfficialDemo() {
        synchronized (lock) {
            resources = new LinkedHashMap<>();
            // Faculty
            resources.put(key("Patil"), new Resource(
                    "res-patil", "Patil", "Prof. Patil", ResourceType.TEACHER,
                    List.of(),
                    List.of("DSA", "Algorithms"),
                    "Computer Engineering", null
            ));
            resources.put(key("Joshi"), new Resource(
                    "res-joshi", "Joshi", "Prof. Joshi", ResourceType.TEACHER,
                    List.of(new TimeSlot("10:00", "12:00")),
                    List.of("Maths", "Applied Mathematics", "Statistics"),
                    "Applied Sciences", null
            ));
            resources.put(key("Deshmukh"), new Resource(
                    "res-deshmukh", "Deshmukh", "Prof. Deshmukh", ResourceType.TEACHER,
                    List.of(new TimeSlot("11:00", "13:00")),
                    List.of("DSA", "DBMS", "Data Structures", "Computer Engineering"),
                    "Computer Engineering", null
            ));
            resources.put(key("Kulkarni"), new Resource(
                    "res-kulkarni", "Kulkarni", "Prof. Kulkarni", ResourceType.TEACHER,
                    List.of(new TimeSlot("12:00", "13:00")),
                    List.of("DBMS Lab", "DBMS", "DSA"),
                    "Computer Engineering", null
            ));

            // Classrooms
            resources.put(key("301"), new Resource(
                    "res-301", "301", "Room 301", ResourceType.CLASSROOM,
                    List.of(),
                    List.of(),
                    "Academic Block", 60
            ));
            resources.put(key("302"), new Resource(
                    "res-302", "302", "Room 302", ResourceType.CLASSROOM,
                    List.of(),
                    List.of(),
                    "Academic Block", 60
            ));
            resources.put(key("303"), new Resource(
                    "res-303", "303", "Room 303", ResourceType.CLASSROOM,
                    List.of(new TimeSlot("10:00", "13:00")),
                    List.of(),
                    "Academic Block", 60
            ));

            // Laboratories
            resources.put(key("Lab 1"), new Resource(
                    "res-lab-1", "Lab 1", "Lab 1", ResourceType.LAB,
                    List.of(new TimeSlot("12:00", "13:00")),
                    List.of("DBMS Lab", "DSA Lab", "Programming Lab"),
                    "Computer Lab Wing", 30
            ));
            resources.put(key("Lab 2"), new Resource(
                    "res-lab-2", "Lab 2", "Lab 2", ResourceType.LAB,
                    List.of(),
                    List.of("DBMS Lab", "Networking Lab"),
                    "Computer Lab Wing", 30
            ));

            // Exact initial timetable
            originalSessions = new ArrayList<>(List.of(
                    new TimetableSession("ses-1", "SY-A", "DSA", ResourceType.CLASSROOM, "Patil", "301", new TimeSlot("10:00", "11:00")),
                    new TimetableSession("ses-2", "SY-A", "DBMS Lab", ResourceType.LAB, "Kulkarni", "Lab 2", new TimeSlot("11:00", "12:00")),
                    new TimetableSession("ses-3", "SY-B", "DSA", ResourceType.CLASSROOM, "Patil", "302", new TimeSlot("11:00", "12:00")),
                    new TimetableSession("ses-4", "SY-B", "Maths", ResourceType.CLASSROOM, "Joshi", "302", new TimeSlot("12:00", "13:00"))
            ));

            currentSessions = deepCopySessions(originalSessions);
            activeUnavailabilities = new ArrayList<>();
            history = new ArrayList<>();
            historyById.clear();
            undoStack.clear();
        }
    }

    public List<TimetableSession> getCurrentSessions() {
        synchronized (lock) {
            return deepCopySessions(currentSessions);
        }
    }

    public List<TimetableSession> getOriginalSessions() {
        synchronized (lock) {
            return deepCopySessions(originalSessions);
        }
    }

    public List<Resource> getAllResources() {
        synchronized (lock) {
            List<Resource> out = new ArrayList<>();
            for (Resource r : resources.values()) {
                out.add(r.copy());
            }
            return out;
        }
    }

    public Optional<Resource> findResourceByName(String name) {
        if (name == null || name.isBlank()) return Optional.empty();
        synchronized (lock) {
            String normalized = normalizeResourceLookup(name);
            Resource exact = resources.get(normalized);
            if (exact != null) return Optional.of(exact.copy());

            for (Resource r : resources.values()) {
                if (normalizeResourceLookup(r.getDisplayName()).equals(normalized)
                        || normalizeResourceLookup(r.getName()).equals(normalized)) {
                    return Optional.of(r.copy());
                }
            }
            return Optional.empty();
        }
    }

    public List<ResourceUnavailability> getActiveUnavailabilities() {
        synchronized (lock) {
            List<ResourceUnavailability> out = new ArrayList<>();
            for (ResourceUnavailability u : activeUnavailabilities) {
                out.add(u.copy());
            }
            return out;
        }
    }

    public void commitTimetableAtomically(String snapshotLabel,
                                          String disruptionId,
                                          List<TimetableSession> newSessions,
                                          List<ResourceUnavailability> newUnavailabilities) {
        synchronized (lock) {
            undoStack.push(new TimetableSnapshot(snapshotLabel, disruptionId, currentSessions, activeUnavailabilities));
            this.currentSessions = deepCopySessions(newSessions);
            List<ResourceUnavailability> copiedUnavail = new ArrayList<>();
            for (ResourceUnavailability u : newUnavailabilities) {
                copiedUnavail.add(u.copy());
            }
            this.activeUnavailabilities = copiedUnavail;
        }
    }

    public Optional<TimetableSnapshot> peekUndoSnapshot() {
        synchronized (lock) {
            return Optional.ofNullable(undoStack.peek());
        }
    }

    public Optional<TimetableSnapshot> popAndRestoreUndo() {
        synchronized (lock) {
            if (undoStack.isEmpty()) return Optional.empty();
            TimetableSnapshot snap = undoStack.pop();
            this.currentSessions = deepCopySessions(snap.getSessions());
            List<ResourceUnavailability> restoredUnavail = new ArrayList<>();
            for (ResourceUnavailability u : snap.getUnavailabilities()) {
                restoredUnavail.add(u.copy());
            }
            this.activeUnavailabilities = restoredUnavail;

            if (snap.getDisruptionId() != null) {
                history.removeIf(h -> snap.getDisruptionId().equals(h.getId()));
                historyById.remove(snap.getDisruptionId());
            }
            return Optional.of(snap);
        }
    }

    public boolean canUndo() {
        synchronized (lock) {
            return !undoStack.isEmpty();
        }
    }

    public void saveHistory(DisruptionRecord record) {
        synchronized (lock) {
            history.add(0, record);
            historyById.put(record.getId(), record);
        }
    }

    public List<DisruptionRecord> getHistory() {
        synchronized (lock) {
            return new ArrayList<>(history);
        }
    }

    public Optional<DisruptionRecord> findHistoryById(String id) {
        if (id == null) return Optional.empty();
        synchronized (lock) {
            return Optional.ofNullable(historyById.get(id));
        }
    }

    public void clearHistory() {
        synchronized (lock) {
            history.clear();
            historyById.clear();
        }
    }

    public void addSession(TimetableSession session) {
        synchronized (lock) {
            currentSessions.add(session.copy());
            originalSessions.add(session.copy());
        }
    }

    public void addOrUpdateResource(Resource resource) {
        synchronized (lock) {
            resources.put(key(resource.getName()), resource.copy());
        }
    }

    public List<TimeSlot> getAvailableTimeSlots() {
        synchronized (lock) {
            Set<TimeSlot> slots = new LinkedHashSet<>(STANDARD_SLOTS);
            for (TimetableSession s : currentSessions) {
                if (s.getTimeSlot() != null) slots.add(s.getTimeSlot().copy());
            }
            List<TimeSlot> sorted = new ArrayList<>(slots);
            sorted.sort(Comparator.comparingInt(TimeSlot::getStartMinutes)
                    .thenComparingInt(TimeSlot::getEndMinutes));
            return sorted;
        }
    }

    public static List<TimetableSession> deepCopySessions(List<TimetableSession> source) {
        List<TimetableSession> copy = new ArrayList<>();
        for (TimetableSession s : source) {
            copy.add(s.copy());
        }
        return copy;
    }

    public static String key(String name) {
        return normalizeResourceLookup(name);
    }

    public static String normalizeResourceLookup(String raw) {
        if (raw == null) return "";
        String s = raw.trim().toLowerCase(Locale.ROOT);
        s = s.replaceAll("\\b(prof\\.?|dr\\.?|mr\\.?|ms\\.?|mrs\\.?|sir|ma'am|madam|room|classroom)\\b", " ");
        s = s.replaceAll("\\s+", " ").trim();
        return s;
    }
}
