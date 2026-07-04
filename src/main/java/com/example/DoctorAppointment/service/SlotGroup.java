package com.example.DoctorAppointment.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

public class SlotGroup {

    private String period;
    private List<String> slots;

    public SlotGroup(String period, List<String> slots) {
        this.period = period;
        this.slots = slots;
    }

    public String getPeriod() {
        return period;
    }

    public void setPeriod(String period) {
        this.period = period;
    }

    public List<String> getSlots() {
        return slots;
    }

    public void setSlots(List<String> slots) {
        this.slots = slots;
    }

    // Base slot layout matching what the frontend expects.
    // NOTE: still a fixed list of *possible* times (not tied to doctor working
    // hours yet) — but now filtered against real bookings below.
    private static List<SlotGroup> baseSlots() {
        return Arrays.asList(
                new SlotGroup("Morning", new ArrayList<>(Arrays.asList(
                        "11:00 AM", "11:10 AM", "11:20 AM"
                ))),
                new SlotGroup("Afternoon", new ArrayList<>(Arrays.asList(
                        "12:00 PM", "12:10 PM", "12:20 PM", "12:30 PM", "12:40 PM", "12:50 PM"
                ))),
                new SlotGroup("Evening", new ArrayList<>(Arrays.asList(
                        "4:00 PM", "4:10 PM", "4:20 PM", "5:00 PM", "5:10 PM"
                )))
        );
    }
    /**
     * Returns the base slot layout with any already-booked times removed.
     * @param bookedTimes the appointmentTime values already taken for this
     *                    doctor + date (e.g. "4:00 PM")
     */
    public static List<SlotGroup> availableSlotsFor(Set<String> bookedTimes) {
        List<SlotGroup> groups = baseSlots();
        List<SlotGroup> result = new ArrayList<>();
        for (SlotGroup group : groups) {
            List<String> remaining = new ArrayList<>();
            for (String slot : group.getSlots()) {
                if (!bookedTimes.contains(slot)) {
                    remaining.add(slot);
                }
            }
            if (!remaining.isEmpty()) {
                result.add(new SlotGroup(group.getPeriod(), remaining));
            }
        }
        return result;
    }
}