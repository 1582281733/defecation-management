package com.shulv.preference;

import java.time.format.DateTimeFormatter;

public class PreferenceResponse {

    private static final DateTimeFormatter HH_MM = DateTimeFormatter.ofPattern("HH:mm");

    public int firstOffsetMinutes;
    public int secondOffsetMinutes;
    public boolean scheduleEnabled;
    public String scheduleTime;

    public static PreferenceResponse from(UserPreference pref) {
        PreferenceResponse response = new PreferenceResponse();
        response.firstOffsetMinutes = pref.getFirstOffsetMinutes();
        response.secondOffsetMinutes = pref.getSecondOffsetMinutes();
        response.scheduleEnabled = pref.isScheduleEnabled();
        response.scheduleTime = pref.getScheduleTime().format(HH_MM);
        return response;
    }
}
