package com.shulv.reminder;

import javax.validation.constraints.NotNull;
import java.util.List;

public class AckRequest {

    @NotNull(message = "请提供要确认的提醒")
    public List<Long> ids;
}
