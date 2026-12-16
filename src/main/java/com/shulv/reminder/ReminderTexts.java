package com.shulv.reminder;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public final class ReminderTexts {

    public static final String DAILY_TITLE = "到了定时排便时间";

    private static final DateTimeFormatter HH_MM = DateTimeFormatter.ofPattern("HH:mm");

    private ReminderTexts() {
    }

    public static String label(int minutes) {
        if (minutes == 24 * 60) {
            return "一天";
        }
        if (minutes == 36 * 60) {
            return "一天半";
        }
        if (minutes % 60 == 0) {
            return (minutes / 60) + "小时";
        }
        int hours = minutes / 60;
        int remain = minutes % 60;
        if (hours <= 0) {
            return remain + "分钟";
        }
        return hours + "小时" + remain + "分钟";
    }

    public static String postTitle(int offsetMinutes) {
        return "距离上次排便过去" + label(offsetMinutes);
    }

    public static String postBody(int offsetMinutes) {
        if (offsetMinutes == 24 * 60) {
            return "记得关心一下身体节律，需要的话就去排便吧。";
        }
        if (offsetMinutes == 36 * 60) {
            return "间隔有点久了，找个舒服的时间去排便吧。";
        }
        return "这是你为自己设置的便后提醒。";
    }

    public static String dailyBody(LocalTime time) {
        return "你把今天的排便时间定在 " + time.format(HH_MM) + "，现在可以去了。";
    }
}
