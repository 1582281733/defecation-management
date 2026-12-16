package com.shulv.reminder;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ReminderPolicyTest {

    private final LocalDateTime end = LocalDateTime.of(2026, 12, 17, 8, 0);

    @Test
    void keepsBothWhenNoLaterBowel() {
        assertEquals(ReminderPolicy.Action.KEEP_BOTH,
                ReminderPolicy.forLaterStarts(end, Collections.<LocalDateTime>emptyList(), 1440, 2160));
    }

    @Test
    void cancelsBothInsideFirstWindow() {
        assertEquals(ReminderPolicy.Action.CANCEL_BOTH,
                ReminderPolicy.forLaterStarts(end, Collections.singletonList(end.plusHours(24)), 1440, 2160));
        assertEquals(ReminderPolicy.Action.CANCEL_BOTH,
                ReminderPolicy.forLaterStarts(end, Collections.singletonList(end.plusMinutes(10)), 1440, 2160));
    }

    @Test
    void cancelsOnlySecondBetweenWindows() {
        assertEquals(ReminderPolicy.Action.CANCEL_SECOND,
                ReminderPolicy.forLaterStarts(end, Collections.singletonList(end.plusHours(24).plusSeconds(1)), 1440, 2160));
        assertEquals(ReminderPolicy.Action.CANCEL_SECOND,
                ReminderPolicy.forLaterStarts(end, Collections.singletonList(end.plusHours(36)), 1440, 2160));
    }

    @Test
    void keepsBothAfterSecondWindow() {
        assertEquals(ReminderPolicy.Action.KEEP_BOTH,
                ReminderPolicy.forLaterStarts(end, Collections.singletonList(end.plusHours(36).plusSeconds(1)), 1440, 2160));
    }

    @Test
    void usesTheEarliestLaterStart() {
        assertEquals(ReminderPolicy.Action.CANCEL_BOTH, ReminderPolicy.forLaterStarts(end,
                Arrays.asList(end.minusHours(3), end.plusHours(30), end.plusHours(10)), 1440, 2160));
    }
}
