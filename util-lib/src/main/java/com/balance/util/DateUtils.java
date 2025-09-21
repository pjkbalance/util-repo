package com.balance.util;

import java.time.*;
import java.util.Date;

public class DateUtils {
    public static LocalDateTime toUserZone(LocalDateTime utcTime, ZoneId userZone) {
        if (utcTime == null) return null;
        return utcTime.atZone(ZoneId.of("UTC"))
                .withZoneSameInstant(userZone)
                .toLocalDateTime();
    }

    public static LocalDate toUserZone(LocalDate utcDate, ZoneId userZone) {
        if (utcDate == null) return null;
        LocalDateTime utcDateTime = utcDate.atStartOfDay();
        return utcDateTime.atZone(ZoneId.of("UTC"))
                .withZoneSameInstant(userZone)
                .toLocalDate();
    }

    public static LocalDate toUserZone(Date utcDate, ZoneId userZone) {
        if (utcDate == null) return null;
        Instant instant = utcDate.toInstant();
        return instant.atZone(userZone).toLocalDate();
    }

    public static LocalDateTime toUTC(LocalDateTime userTime, ZoneId userZone) {
        if (userTime == null) return null;
        return userTime.atZone(userZone)
                .withZoneSameInstant(ZoneId.of("UTC"))
                .toLocalDateTime();
    }

    public static LocalDate toUTC(LocalDate userDate, ZoneId userZone) {
        if (userDate == null) return null;
        LocalDateTime startOfDay = userDate.atStartOfDay();
        LocalDateTime utcDateTime = startOfDay.atZone(userZone)
                .withZoneSameInstant(ZoneId.of("UTC"))
                .toLocalDateTime();
        return utcDateTime.toLocalDate();
    }

    public static Date toUTC(Date userDate, ZoneId userZone) {
        if (userDate == null) return null;
        Instant instant = userDate.toInstant();
        ZonedDateTime userZdt = instant.atZone(userZone);
        ZonedDateTime utcZdt = userZdt.withZoneSameInstant(ZoneId.of("UTC"));
        return Date.from(utcZdt.toInstant());
    }
}
