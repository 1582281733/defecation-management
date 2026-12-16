package com.shulv.record;

import java.time.LocalDateTime;

public final class SessionRules {

    public static final int AUTO_END_MINUTES = 60;

    private SessionRules() {
    }

    public static boolean isExpired(LocalDateTime start, LocalDateTime now) {
        return !autoEndTime(start).isAfter(now);
    }

    public static LocalDateTime autoEndTime(LocalDateTime start) {
        return start.plusMinutes(AUTO_END_MINUTES);
    }
}
