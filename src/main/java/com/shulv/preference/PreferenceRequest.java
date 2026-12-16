package com.shulv.preference;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

public class PreferenceRequest {

    @NotNull(message = "请填写第一次提醒时间")
    @Min(value = 1, message = "第一次提醒至少 1 分钟")
    @Max(value = 10080, message = "第一次提醒最长 7 天")
    public Integer firstOffsetMinutes;

    @NotNull(message = "请填写第二次提醒时间")
    @Min(value = 2, message = "第二次提醒至少 2 分钟")
    @Max(value = 20160, message = "第二次提醒最长 14 天")
    public Integer secondOffsetMinutes;

    @NotNull(message = "请设置是否开启定时排便")
    public Boolean scheduleEnabled;

    @NotBlank(message = "请设置定时排便时间")
    public String scheduleTime;
}
