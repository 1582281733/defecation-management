package com.shulv.record;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SessionRulesTest {

    @Test
    void closesWhenSixtyMinutesHavePassed() {
        LocalDateTime start = LocalDateTime.of(2026, 12, 17, 8, 0);
        assertFalse(SessionRules.isExpired(start, start.plusMinutes(59).plusSeconds(59)));
        assertTrue(SessionRules.isExpired(start, start.plusMinutes(60)));
        assertEquals(start.plusMinutes(60), SessionRules.autoEndTime(start));
    }
}
