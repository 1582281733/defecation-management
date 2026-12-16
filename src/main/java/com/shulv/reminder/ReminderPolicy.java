package com.shulv.reminder;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

public final class ReminderPolicy {

    public enum Action {
        KEEP_BOTH,
        CANCEL_SECOND,
        CANCEL_BOTH
    }

    private ReminderPolicy() {
    }

    public static Action decideMillis(long gapMillis, int firstOffsetMinutes, int secondOffsetMinutes) {
        long first = firstOffsetMinutes * 60_000L;
        long second = secondOffsetMinutes * 60_000L;
        if (gapMillis <= first) {
            return Action.CANCEL_BOTH;
        }
        if (gapMillis <= second) {
            return Action.CANCEL_SECOND;
        }
        return Action.KEEP_BOTH;
    }

    public static Action forLaterStarts(LocalDateTime end, List<LocalDateTime> starts,
                                        int firstOffsetMinutes, int secondOffsetMinutes) {
        LocalDateTime earliest = earliestStartOnOrAfter(end, starts);
        if (earliest == null) {
            return Action.KEEP_BOTH;
        }
        long gapMillis = Duration.between(end, earliest).toMillis();
        return decideMillis(gapMillis, firstOffsetMinutes, secondOffsetMinutes);
    }

    static LocalDateTime earliestStartOnOrAfter(LocalDateTime end, List<LocalDateTime> starts) {
        LocalDateTime earliest = null;
        for (LocalDateTime start : starts) {
            if (start.isBefore(end)) {
                continue;
            }
            earliest = pickEarlier(earliest, start);
        }
        return earliest;
    }

    private static LocalDateTime pickEarlier(LocalDateTime current, LocalDateTime candidate) {
        if (current == null || candidate.isBefore(current)) {
            return candidate;
        }
        return current;
    }
}
