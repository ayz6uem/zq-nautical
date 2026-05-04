package com.zq.nautical.common.util;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public final class DateUtils {

    public static final DateTimeFormatter ISO_DATE_TIME = DateTimeFormatter.ISO_DATE_TIME;
    public static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    public static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");
    public static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private DateUtils() {
    }

    public static LocalDateTime nowUtc() {
        return LocalDateTime.now(ZoneOffset.UTC);
    }

    public static LocalDate todayUtc() {
        return LocalDate.now(ZoneOffset.UTC);
    }

    public static LocalDateTime toUtc(LocalDateTime localDateTime, ZoneId zoneId) {
        return localDateTime.atZone(zoneId).withZoneSameInstant(ZoneOffset.UTC).toLocalDateTime();
    }

    public static long hoursBetween(LocalDateTime start, LocalDateTime end) {
        return ChronoUnit.HOURS.between(start, end);
    }

    public static long minutesBetween(LocalDateTime start, LocalDateTime end) {
        return ChronoUnit.MINUTES.between(start, end);
    }

    public static long daysBetween(LocalDate start, LocalDate end) {
        return ChronoUnit.DAYS.between(start, end);
    }

    public static boolean isSameDayUtc(LocalDateTime dateTime1, LocalDateTime dateTime2) {
        LocalDate date1 = dateTime1.atZone(ZoneOffset.UTC).toLocalDate();
        LocalDate date2 = dateTime2.atZone(ZoneOffset.UTC).toLocalDate();
        return date1.isEqual(date2);
    }

    public static boolean isNoonTimeUtc(LocalDateTime dateTime) {
        return dateTime.getHour() == 12 && dateTime.getMinute() == 0;
    }

    public static LocalDateTime getNextNoonUtc() {
        LocalDateTime now = nowUtc();
        LocalDateTime noonToday = now.withHour(12).withMinute(0).withSecond(0).withNano(0);
        if (now.isBefore(noonToday)) {
            return noonToday;
        }
        return noonToday.plusDays(1);
    }

    public static LocalDateTime truncateToHours(LocalDateTime dateTime, int hours) {
        int hour = (dateTime.getHour() / hours) * hours;
        return dateTime.withHour(hour).withMinute(0).withSecond(0).withNano(0);
    }

    public static String format(LocalDateTime dateTime) {
        if (dateTime == null) {
            return null;
        }
        return dateTime.format(DATE_TIME_FORMAT);
    }

    public static String format(LocalDate date) {
        if (date == null) {
            return null;
        }
        return date.format(DATE_FORMAT);
    }

    public static LocalDateTime parseDateTime(String str) {
        if (str == null || str.isBlank()) {
            return null;
        }
        return LocalDateTime.parse(str, DATE_TIME_FORMAT);
    }

    public static LocalDate parseDate(String str) {
        if (str == null || str.isBlank()) {
            return null;
        }
        return LocalDate.parse(str, DATE_FORMAT);
    }
}
