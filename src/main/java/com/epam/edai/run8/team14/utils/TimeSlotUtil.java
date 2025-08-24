package com.epam.edai.run8.team14.utils;

import java.time.LocalDate;

import java.time.LocalTime;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import java.time.format.DateTimeParseException;

import java.util.ArrayList;

import java.util.List;
import java.util.Map;

public class TimeSlotUtil {

    private static final DateTimeFormatter TIME_24H_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;

    private static final ZoneId IST_ZONE = ZoneId.of("Asia/Kolkata");

    /**

     * Get the current time in IST timezone

     */

    public static LocalTime getISTTime() {

        return LocalTime.now(IST_ZONE);

    }

    /**

     * Format time in HH:mm format

     */

    public static String formatTime(LocalTime time) {

        return time.format(TIME_24H_FORMATTER);

    }


    public static final Map<String, List<String>> TIME_SLOTS = Map.of(
            "slot1", List.of("10:30", "12:00"),
            "slot2", List.of("12:15", "13:45"),
            "slot3", List.of("14:00", "15:30"),
            "slot4", List.of("15:45", "17:15"),
            "slot5", List.of("17:30", "19:00"),
            "slot6", List.of("19:15", "20:45"),
            "slot7", List.of("21:00", "22:30")
    );


    /**

     * Validates the date format.

     *

     * @param date The date string to validate (ISO format YYYY-MM-DD).

     * @return `true` if the format is valid, otherwise `false`.

     */

    public static boolean validateDateFormat(String date) {

        try {

            LocalDate.parse(date, DATE_FORMATTER);

            return true;

        } catch (DateTimeParseException e) {

            return false;

        }

    }

    /**

     * Validates the time format.

     *

     * @param time The time string to validate (24-hour format HH:mm).

     * @return `true` if the format is valid, otherwise `false`.

     */

    public static boolean validateTimeFormat(String time) {

        try {

            LocalTime.parse(time, TIME_24H_FORMATTER);

            return true;

        } catch (DateTimeParseException e) {

            return false;

        }

    }

    /**

     * Converts provided slot identifiers into readable time ranges.

     *

     * @param inputSlots The list of slot strings (e.g., slot1, slot2).

     * @return A list of formatted time slot ranges after filtering in ascending order.

     */

    public static List<String> getSlotTimes(List<String> inputSlots, List<String> timeSlots) {

        List<String> result = new ArrayList<>();

        for (String slotId : inputSlots) {

            try {

                // Extract slot number (e.g., slot1 -> 1)

                int slotNumber = Integer.parseInt(slotId.replaceAll("[^0-9]", ""));

                if (slotNumber >= 1 && slotNumber <= timeSlots.size()) {

                    result.add(timeSlots.get(slotNumber - 1));

                }

            } catch (NumberFormatException e) {

                // Skip invalid slot identifiers

            }

        }

        return result;

    }

    public static String getSlotForStartTime(String startTime) {

        return TIME_SLOTS.entrySet()

                .stream()

                .filter(entry -> entry.getValue().get(0).equals(startTime))

                .map(Map.Entry::getKey)

                .findFirst()

                .orElse(null);

    }

    /**

     * Get slot for a given ending time

     */

    public static String getSlotForEndTime(String endTime) {

        return TIME_SLOTS.entrySet()

                .stream()

                .filter(entry -> entry.getValue().get(1).equals(endTime))

                .map(Map.Entry::getKey)

                .findFirst()

                .orElse(null);

    }

    public static List<String> getTimeFromSlot(String slot) {

        return TIME_SLOTS.getOrDefault(slot, List.of("none","none"));

    }

    public static String getStartTimeFromSlot(String slot) {

        List<String> times = getTimeFromSlot(slot);

        return (times != null) ? times.get(0) : "None";

    }

    public static String getEndTimeFromSlot(String slot) {

        List<String> times = getTimeFromSlot(slot);

        return (times != null) ? times.get(1) : "None";

    }


}

