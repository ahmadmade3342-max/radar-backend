package com.campus.radarapp.util;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Le backend parle en Instant UTC ("2026-12-04T18:00:00Z") ; l'écran en heure locale. */
public final class DateUtil {

    private static final Locale FR = Locale.FRANCE;
    private static final DateTimeFormatter HOUR = DateTimeFormatter.ofPattern("HH:mm", FR);
    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("EEE d MMM", FR);

    private DateUtil() {
    }

    public static ZonedDateTime parse(String iso) {
        return Instant.parse(iso).atZone(ZoneId.systemDefault());
    }

    public static long epoch(String iso) {
        return iso == null ? 0 : Instant.parse(iso).toEpochMilli();
    }

    public static String toIso(ZonedDateTime zdt) {
        return zdt.toInstant().toString();
    }

    /** "Aujourd'hui · 14:00 – 16:00" ou "ven. 4 déc. · 14:00 – 16:00". */
    public static String range(String startIso, String endIso) {
        ZonedDateTime s = parse(startIso);
        ZonedDateTime e = parse(endIso);
        return dayLabel(s.toLocalDate()) + " · " + s.format(HOUR) + " – " + e.format(HOUR);
    }

    public static String dayLabel(LocalDate d) {
        LocalDate today = LocalDate.now();
        if (d.equals(today)) return "Aujourd'hui";
        if (d.equals(today.plusDays(1))) return "Demain";
        return d.format(DAY);
    }

    public static String dateTime(ZonedDateTime z) {
        return dayLabel(z.toLocalDate()) + " " + z.format(HOUR);
    }

    public static boolean isPast(String iso) {
        return Instant.parse(iso).isBefore(Instant.now());
    }
}
