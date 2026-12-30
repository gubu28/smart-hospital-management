package com.hospital.util;

import java.sql.Date;
import java.sql.Time;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class DateUtils {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final DateTimeFormatter DISPLAY_TIME_FORMATTER = DateTimeFormatter.ofPattern("hh:mm a");

    public static Date parseDate(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) return null;
        return Date.valueOf(LocalDate.parse(dateStr, DATE_FORMATTER));
    }

    public static Time parseTime(String timeStr) {
        if (timeStr == null || timeStr.trim().isEmpty()) return null;
        if (timeStr.length() == 5) timeStr = timeStr + ":00";
        return Time.valueOf(LocalTime.parse(timeStr, TIME_FORMATTER));
    }

    public static String formatDate(Date date) {
        if (date == null) return "";
        return date.toLocalDate().format(DATE_FORMATTER);
    }

    public static String formatTime(Time time) {
        if (time == null) return "";
        return time.toLocalTime().format(DISPLAY_TIME_FORMATTER);
    }

    public static String formatTimestamp(Timestamp ts) {
        if (ts == null) return "";
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(ts);
    }

    public static Date getCurrentDate() {
        return Date.valueOf(LocalDate.now());
    }

    public static Time getCurrentTime() {
        return Time.valueOf(LocalTime.now());
    }

    public static boolean isFutureOrToday(Date date) {
        if (date == null) return false;
        return !date.toLocalDate().isBefore(LocalDate.now());
    }
}
