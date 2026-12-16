package com.shulv.preference;

import com.shulv.common.ApiException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.LocalDate;

@Service
public class PreferenceService {

    private static final DateTimeFormatter HH_MM = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter HH_MM_SS = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final PreferenceRepository repository;

    public PreferenceService(PreferenceRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public UserPreference createDefault(long userId) {
        return repository.save(newPreference(userId));
    }

    @Transactional
    public UserPreference getOrCreate(long userId) {
        UserPreference existing = repository.findById(userId).orElse(null);
        if (existing != null) {
            return existing;
        }
        return repository.save(newPreference(userId));
    }

    @Transactional
    public UserPreference update(long userId, PreferenceRequest request) {
        int first = request.firstOffsetMinutes.intValue();
        int second = request.secondOffsetMinutes.intValue();
        if (second <= first) {
            throw new ApiException(400, "第二次提醒需要晚于第一次");
        }
        UserPreference pref = getOrCreate(userId);
        pref.setFirstOffsetMinutes(first);
        pref.setSecondOffsetMinutes(second);
        pref.setScheduleEnabled(Boolean.TRUE.equals(request.scheduleEnabled));
        pref.setScheduleTime(parseTime(request.scheduleTime));
        return repository.save(pref);
    }

    @Transactional
    public void markScheduled(long userId, LocalDate day) {
        UserPreference pref = getOrCreate(userId);
        pref.setLastScheduleDate(day);
        repository.save(pref);
    }

    private UserPreference newPreference(long userId) {
        UserPreference pref = new UserPreference();
        pref.setUserId(userId);
        pref.setFirstOffsetMinutes(24 * 60);
        pref.setSecondOffsetMinutes(36 * 60);
        pref.setScheduleEnabled(false);
        pref.setScheduleTime(LocalTime.of(7, 30));
        return pref;
    }

    private LocalTime parseTime(String raw) {
        String value = raw.trim();
        try {
            if (value.length() == 5) {
                return LocalTime.parse(value, HH_MM);
            }
            return LocalTime.parse(value, HH_MM_SS);
        } catch (DateTimeParseException ex) {
            throw new ApiException(400, "定时排便时间格式应为 HH:mm");
        }
    }
}
