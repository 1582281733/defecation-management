package com.shulv.record;

import com.shulv.common.AppTimes;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class RecordResponse {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    public long id;
    public String startTime;
    public String endTime;
    public String autoEndAt;
    public String status;
    public long durationSeconds;

    public static RecordResponse from(BowelRecord record) {
        RecordResponse response = new RecordResponse();
        response.id = record.getId();
        response.startTime = format(record.getStartTime());
        response.endTime = format(record.getEndTime());
        response.autoEndAt = format(SessionRules.autoEndTime(record.getStartTime()));
        response.status = record.getStatus().name();
        response.durationSeconds = durationSeconds(record);
        return response;
    }

    private static long durationSeconds(BowelRecord record) {
        LocalDateTime end = (record.getEndTime() == null) ? AppTimes.now() : record.getEndTime();
        return Math.max(0L, Duration.between(record.getStartTime(), end).getSeconds());
    }

    private static String format(LocalDateTime time) {
        if (time == null) {
            return null;
        }
        return time.format(FORMAT);
    }
}
