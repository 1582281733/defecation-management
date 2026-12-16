package com.shulv.preference;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "user_preferences")
public class UserPreference {

    @Id
    @Column(name = "user_id")
    private Long userId;

    @Column(name = "first_offset_minutes", nullable = false)
    private int firstOffsetMinutes;

    @Column(name = "second_offset_minutes", nullable = false)
    private int secondOffsetMinutes;

    @Column(name = "schedule_enabled", nullable = false)
    private boolean scheduleEnabled;

    @Column(name = "schedule_time", nullable = false)
    private LocalTime scheduleTime;

    @Column(name = "last_schedule_date")
    private LocalDate lastScheduleDate;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public int getFirstOffsetMinutes() {
        return firstOffsetMinutes;
    }

    public void setFirstOffsetMinutes(int firstOffsetMinutes) {
        this.firstOffsetMinutes = firstOffsetMinutes;
    }

    public int getSecondOffsetMinutes() {
        return secondOffsetMinutes;
    }

    public void setSecondOffsetMinutes(int secondOffsetMinutes) {
        this.secondOffsetMinutes = secondOffsetMinutes;
    }

    public boolean isScheduleEnabled() {
        return scheduleEnabled;
    }

    public void setScheduleEnabled(boolean scheduleEnabled) {
        this.scheduleEnabled = scheduleEnabled;
    }

    public LocalTime getScheduleTime() {
        return scheduleTime;
    }

    public void setScheduleTime(LocalTime scheduleTime) {
        this.scheduleTime = scheduleTime;
    }

    public LocalDate getLastScheduleDate() {
        return lastScheduleDate;
    }

    public void setLastScheduleDate(LocalDate lastScheduleDate) {
        this.lastScheduleDate = lastScheduleDate;
    }
}
