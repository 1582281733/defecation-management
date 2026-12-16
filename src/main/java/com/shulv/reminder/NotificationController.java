package com.shulv.reminder;

import com.shulv.common.CurrentUser;
import com.shulv.workflow.BowelWorkflow;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final BowelWorkflow workflow;

    public NotificationController(BowelWorkflow workflow) {
        this.workflow = workflow;
    }

    @GetMapping("/due")
    public List<ReminderResponse> due() {
        return workflow.due(CurrentUser.id());
    }

    @PostMapping("/ack")
    public void ack(@Valid @RequestBody AckRequest request) {
        workflow.ack(CurrentUser.id(), request.ids);
    }
}
