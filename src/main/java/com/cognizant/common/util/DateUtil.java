package com.cognizant.common.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * DateUtil — consistent date formatting across the application
 */
public class DateUtil {

    private DateUtil() {}

    private static final DateTimeFormatter DISPLAY_FORMAT =
        DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm");

    private static final DateTimeFormatter SHORT_FORMAT =
        DateTimeFormatter.ofPattern("dd-MMM-yyyy");

    /**
     * Formats a LocalDateTime for display in CLI menus.
     * Example: 19-Mar-2026 14:30
     */
    public static String format(LocalDateTime dateTime) {
        if (dateTime == null) return "—";
        return dateTime.format(DISPLAY_FORMAT);
    }

    /**
     * Formats only the date portion.
     * Example: 19-Mar-2026
     */
    public static String formatDate(LocalDateTime dateTime) {
        if (dateTime == null) return "—";
        return dateTime.format(SHORT_FORMAT);
    }

    /**
     * Returns current timestamp.
     */
    public static LocalDateTime now() {
        return LocalDateTime.now();
    }
}
