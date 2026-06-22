package com.medscheduler.model;

import java.io.Serializable;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class Schedule implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Map<DayOfWeek, List<TimeSlot>> weeklyTimetable;

    public Schedule() {
        weeklyTimetable = new EnumMap<>(DayOfWeek.class);
        for (DayOfWeek day : DayOfWeek.values()) {
            weeklyTimetable.put(day, new ArrayList<>());
        }
    }

    public void addTimeSlot(TimeSlot slot) {
        if (slot == null || slot.getDayOfWeek() == null) {
            return;
        }
        List<TimeSlot> daySlots = weeklyTimetable.get(slot.getDayOfWeek());
        if (!hasInternalConflict(slot, daySlots)) {
            daySlots.add(slot);
            daySlots.sort((a, b) -> a.getStartTime().compareTo(b.getStartTime()));
        }
    }

    public boolean removeTimeSlot(TimeSlot slot) {
        if (slot == null || slot.getDayOfWeek() == null) {
            return false;
        }
        return weeklyTimetable.get(slot.getDayOfWeek()).remove(slot);
    }

    public List<TimeSlot> getSlotsForDay(DayOfWeek day) {
        return Collections.unmodifiableList(weeklyTimetable.getOrDefault(day, List.of()));
    }

    public Map<DayOfWeek, List<TimeSlot>> getWeeklyTimetable() {
        Map<DayOfWeek, List<TimeSlot>> copy = new EnumMap<>(DayOfWeek.class);
        weeklyTimetable.forEach((day, slots) -> copy.put(day, Collections.unmodifiableList(slots)));
        return Collections.unmodifiableMap(copy);
    }

    public boolean isAvailableAt(LocalDate date, LocalTime time) {
        DayOfWeek day = date.getDayOfWeek();
        return weeklyTimetable.get(day).stream()
                .filter(TimeSlot::isAvailable)
                .anyMatch(slot -> slot.contains(time));
    }

    public boolean hasConflict(TimeSlot candidate) {
        if (candidate == null || candidate.getDayOfWeek() == null) {
            return false;
        }
        return hasInternalConflict(candidate, weeklyTimetable.get(candidate.getDayOfWeek()));
    }

    public List<TimeSlot> getAvailableSlots(DayOfWeek day) {
        return weeklyTimetable.get(day).stream()
                .filter(TimeSlot::isAvailable)
                .collect(Collectors.toList());
    }

    public void markLeave(DayOfWeek day, LocalTime start, LocalTime end, String reason) {
        TimeSlot leaveSlot = new TimeSlot(day, start, end, false);
        leaveSlot.setNote(reason);
        addTimeSlot(leaveSlot);
    }

    private boolean hasInternalConflict(TimeSlot candidate, List<TimeSlot> existing) {
        return existing.stream().anyMatch(slot -> slot.overlaps(candidate));
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("Weekly Schedule:\n");
        for (DayOfWeek day : DayOfWeek.values()) {
            List<TimeSlot> slots = weeklyTimetable.get(day);
            if (!slots.isEmpty()) {
                sb.append(day).append(": ").append(slots).append("\n");
            }
        }
        return sb.toString();
    }
}
