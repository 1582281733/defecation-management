package com.shulv.preference;

import com.shulv.common.CurrentUser;
import com.shulv.workflow.BowelWorkflow;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/preferences")
public class PreferenceController {

    private final BowelWorkflow workflow;

    public PreferenceController(BowelWorkflow workflow) {
        this.workflow = workflow;
    }

    @GetMapping
    public PreferenceResponse get() {
        return workflow.preference(CurrentUser.id());
    }

    @PutMapping
    public PreferenceResponse update(@Valid @RequestBody PreferenceRequest request) {
        return workflow.updatePreference(CurrentUser.id(), request);
    }
}
