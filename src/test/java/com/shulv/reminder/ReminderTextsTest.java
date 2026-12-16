package com.shulv.reminder;

import org.junit.jupiter.api.Test;

import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ReminderTextsTest {

    @Test
    void labelsDefaultOffsetsAsOneDayAndOneAndAHalf() {
        assertEquals("一天", ReminderTexts.label(24 * 60));
        assertEquals("一天半", ReminderTexts.label(36 * 60));
        assertEquals("距离上次排便过去一天", ReminderTexts.postTitle(24 * 60));
        assertEquals("距离上次排便过去一天半", ReminderTexts.postTitle(36 * 60));
    }

    @Test
    void labelsCustomOffsets() {
        assertEquals("2小时", ReminderTexts.label(120));
        assertEquals("1小时30分钟", ReminderTexts.label(90));
        assertEquals("5分钟", ReminderTexts.label(5));
        assertEquals("到了定时排便时间", ReminderTexts.DAILY_TITLE);
        assertEquals("你把今天的排便时间定在 07:30，现在可以去了。",
                ReminderTexts.dailyBody(LocalTime.of(7, 30)));
    }
}
