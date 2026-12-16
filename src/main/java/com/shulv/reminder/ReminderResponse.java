package com.shulv.reminder;

import java.time.format.DateTimeFormatter;

public class ReminderResponse {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    public long id;
    public String type;
    public String title;
    public String body;
    public String dueAt;

    public static ReminderResponse from(Reminder reminder) {
        ReminderResponse response = new ReminderResponse();
        response.id = reminder.getId();
        response.type = reminder.getType().name();
        response.title = reminder.getTitle();
        response.body = reminder.getBody();
        response.dueAt = reminder.getDueAt().format(FORMAT);
        return response;
    }
}
