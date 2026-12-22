package com.classrescue.model;

import java.util.Objects;

public class TimeSlot {
    private String startTime; // 24-hour HH:mm, e.g., "10:00", "13:00"
    private String endTime;   // 24-hour HH:mm

    public TimeSlot() {}

    public TimeSlot(String startTime, String endTime) {
        this.startTime = normalize(startTime);
        this.endTime = normalize(endTime);
    }

    public static String normalize(String raw) {
        if (raw == null || raw.isBlank()) return raw;
        String t = raw.trim();
        String[] parts = t.split(":");
        int hour = Integer.parseInt(parts[0].trim());
        int minute = parts.length > 1 ? Integer.parseInt(parts[1].trim()) : 0;
        return String.format("%02d:%02d", hour, minute);
    }

    public static int toMinutes(String hhmm) {
        if (hhmm == null || hhmm.isBlank()) return 0;
        String[] parts = hhmm.trim().split(":");
        int h = Integer.parseInt(parts[0].trim());
        int m = parts.length > 1 ? Integer.parseInt(parts[1].trim()) : 0;
        return h * 60 + m;
    }

    public int getStartMinutes() {
        return toMinutes(startTime);
    }

    public int getEndMinutes() {
        return toMinutes(endTime);
    }

    public int getDurationMinutes() {
        return Math.max(0, getEndMinutes() - getStartMinutes());
    }

    public boolean overlaps(TimeSlot other) {
        if (other == null) return false;
        return this.getStartMinutes() < other.getEndMinutes()
                && other.getStartMinutes() < this.getEndMinutes();
    }

    public boolean contains(TimeSlot other) {
        if (other == null) return false;
        return this.getStartMinutes() <= other.getStartMinutes()
                && this.getEndMinutes() >= other.getEndMinutes();
    }

    public String getLabel() {
        return format12Hour(startTime) + "–" + format12Hour(endTime);
    }

    public String getShortLabel() {
        int s = toMinutes(startTime) / 60;
        int e = toMinutes(endTime) / 60;
        int s12 = s > 12 ? s - 12 : (s == 0 ? 12 : s);
        int e12 = e > 12 ? e - 12 : (e == 0 ? 12 : e);
        return s12 + "–" + e12;
    }

    public static String format12Hour(String hhmm) {
        if (hhmm == null) return "";
        int total = toMinutes(hhmm);
        int h = total / 60;
        int m = total % 60;
        String suffix = h >= 12 ? "PM" : "AM";
        int h12 = h > 12 ? h - 12 : (h == 0 ? 12 : h);
        if (m == 0) {
            return h12 + " " + suffix;
        }
        return String.format("%d:%02d %s", h12, m, suffix);
    }

    public TimeSlot copy() {
        return new TimeSlot(this.startTime, this.endTime);
    }

    public String getStartTime() { return startTime; }
    public void setStartTime(String startTime) { this.startTime = normalize(startTime); }
    public String getEndTime() { return endTime; }
    public void setEndTime(String endTime) { this.endTime = normalize(endTime); }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TimeSlot that)) return false;
        return Objects.equals(startTime, that.startTime) && Objects.equals(endTime, that.endTime);
    }

    @Override
    public int hashCode() {
        return Objects.hash(startTime, endTime);
    }

    @Override
    public String toString() {
        return getLabel();
    }
}
