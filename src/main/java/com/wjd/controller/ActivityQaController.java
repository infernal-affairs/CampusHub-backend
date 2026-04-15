package com.wjd.controller;

import com.wjd.common.Result;
import com.wjd.entity.ActivityQa;
import com.wjd.service.ActivityQaService;
import com.wjd.utils.CurrentUserHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/activities/{activityId}/qa")
public class ActivityQaController {

    @Autowired
    private ActivityQaService activityQaService;

    /** 获取活动问答列表（问题+回复数） */
    @GetMapping
    public Result<List<ActivityQa>> listQuestions(@PathVariable Long activityId) {
        return activityQaService.listQuestions(activityId);
    }

    /** 获取某问题的所有回复 */
    @GetMapping("/{questionId}/replies")
    public Result<List<ActivityQa>> listReplies(@PathVariable Long activityId,
                                                 @PathVariable Long questionId) {
        return activityQaService.listReplies(questionId);
    }

    /** 发布问题 */
    @PostMapping
    public Result<ActivityQa> askQuestion(@PathVariable Long activityId,
                                           @RequestBody Map<String, String> body) {
        String content = body != null ? body.get("content") : null;
        Long userId = CurrentUserHolder.getUserId();
        return activityQaService.askQuestion(activityId, userId, content);
    }

    /** 回复问题（所有人可回复） */
    @PostMapping("/{questionId}/replies")
    public Result<ActivityQa> reply(@PathVariable Long activityId,
                                     @PathVariable Long questionId,
                                     @RequestBody Map<String, String> body) {
        String content = body != null ? body.get("content") : null;
        Long userId = CurrentUserHolder.getUserId();
        return activityQaService.reply(activityId, userId, questionId, content);
    }

    /** 删除（仅本人或管理员） */
    @DeleteMapping("/{qaId}")
    public Result<Void> delete(@PathVariable Long activityId, @PathVariable Long qaId) {
        Long userId = CurrentUserHolder.getUserId();
        List<String> roles = CurrentUserHolder.getRoles();
        return activityQaService.delete(qaId, userId, roles);
    }
}
