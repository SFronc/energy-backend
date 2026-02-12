package com.sfronc.energybackend.service;

import java.time.*;

public final class TimeUtil {
    private static final ZoneId ZONE_GB = ZoneId.of("Europe/London");

    private TimeUtil() {}

    public static ZoneId getZone() {
        return ZONE_GB;
    }

    public static Instant startOfGbDay(LocalDate date) {
        return date.atStartOfDay(ZONE_GB).toInstant();
    }

    public static Instant truncateToHalfHour(Instant instant) {
        ZonedDateTime zdt = instant.atZone(ZoneOffset.UTC).withSecond(0).withNano(0);
        int minute = zdt.getMinute();
        int newMinute = (minute < 30) ? 0 : 30;
        return zdt.withMinute(newMinute).toInstant();
    }
}
