package util;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class DateTimeUtil {
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter TIMESTAMP_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static LocalDate parseDate(String dateStr) {
        try {
            return LocalDate.parse(dateStr, DATE_FORMATTER);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    public static LocalTime parseTime(String timeStr) {
        if (timeStr == null) {
            return null;
        }
        try {
            if (timeStr.length() == 8) { // HH:mm:ss (returned by MySQL TIME type)
                return LocalTime.parse(timeStr, DateTimeFormatter.ofPattern("HH:mm:ss"));
            }
            return LocalTime.parse(timeStr, TIME_FORMATTER);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    public static String formatDate(LocalDate date) {
        return date.format(DATE_FORMATTER);
    }

    public static String formatTime(LocalTime time) {
        return time.format(TIME_FORMATTER);
    }

    public static String getCurrentTimestamp() {
        return java.time.LocalDateTime.now().format(TIMESTAMP_FORMATTER);
    }

    public static boolean isValidDate(String dateStr) {
        return parseDate(dateStr) != null;
    }

    public static boolean isValidTime(String timeStr) {
        return parseTime(timeStr) != null;
    }

    public static boolean isFutureOrToday(LocalDate date) {
        return !date.isBefore(LocalDate.now());
    }

    public static boolean isTimeSlotValid(LocalTime start, LocalTime end) {
        return start != null && end != null && start.isBefore(end);
    }

    public static double calculateHours(LocalTime start, LocalTime end) {
        if (start == null || end == null || !start.isBefore(end)) {
            return 0.0;
        }
        long minutes = java.time.Duration.between(start, end).toMinutes();
        return minutes / 60.0;
    }

    /**
     * Checks if two time intervals on the same day overlap.
     * Overlap definition: (StartA < EndB) and (EndA > StartB)
     */
    public static boolean doSlotsOverlap(LocalTime startA, LocalTime endA, LocalTime startB, LocalTime endB) {
        return startA.isBefore(endB) && endA.isAfter(startB);
    }
}
