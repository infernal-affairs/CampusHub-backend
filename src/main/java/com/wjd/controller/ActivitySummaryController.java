package com.wjd.controller;

import com.wjd.annotation.RequireRole;
import com.wjd.common.Result;
import com.wjd.dto.ActivitySummaryRequest;
import com.wjd.entity.ActivitySummary;
import com.wjd.service.ActivitySummaryService;
import com.wjd.utils.CurrentUserHolder;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/activities")
public class ActivitySummaryController {

    @Autowired
    private ActivitySummaryService summaryService;

    @PostMapping("/{id}/summary")
    @RequireRole("ORGANIZER")
    public Result<ActivitySummary> submitSummary(@PathVariable Long id,
                                                 @RequestBody @Valid ActivitySummaryRequest request) {
        Long creatorId = CurrentUserHolder.getUserId();
        return summaryService.submit(id, creatorId, request);
    }

    @GetMapping("/{id}/summary")
    public Result<ActivitySummary> getSummary(@PathVariable Long id) {
        return summaryService.getByActivity(id);
    }
}
