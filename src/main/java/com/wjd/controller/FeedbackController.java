package com.wjd.controller;

import com.wjd.common.Result;
import com.wjd.dto.FeedbackRequest;
import com.wjd.entity.ActivityFeedback;
import com.wjd.service.FeedbackService;
import com.wjd.utils.CurrentUserHolder;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/activities")
public class FeedbackController {

    @Autowired
    private FeedbackService feedbackService;

    @PostMapping("/{activityId}/feedback")
    public Result<ActivityFeedback> submit(@PathVariable Long activityId, @RequestBody @Valid FeedbackRequest request) {
        Long userId = CurrentUserHolder.getUserId();
        return feedbackService.submit(activityId, userId, request);
    }

    @GetMapping("/{activityId}/feedback")
    public Result<List<ActivityFeedback>> list(@PathVariable Long activityId) {
        return feedbackService.listByActivity(activityId);
    }

    @GetMapping("/{activityId}/feedback/stats")
    public Result<Map<String, Object>> stats(@PathVariable Long activityId) {
        return feedbackService.getStats(activityId);
    }
}
