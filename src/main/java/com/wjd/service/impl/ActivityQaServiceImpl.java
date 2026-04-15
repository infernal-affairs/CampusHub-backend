package com.wjd.service.impl;

import com.wjd.common.Result;
import com.wjd.entity.Activity;
import com.wjd.entity.ActivityQa;
import com.wjd.mapper.ActivityMapper;
import com.wjd.mapper.ActivityQaMapper;
import com.wjd.service.ActivityQaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ActivityQaServiceImpl implements ActivityQaService {

    @Autowired
    private ActivityQaMapper qaMapper;

    @Autowired
    private ActivityMapper activityMapper;

    @Override
    public Result<List<ActivityQa>> listQuestions(Long activityId) {
        return Result.success(qaMapper.findQuestionsByActivity(activityId));
    }

    @Override
    public Result<List<ActivityQa>> listReplies(Long questionId) {
        return Result.success(qaMapper.findRepliesByQuestion(questionId));
    }

    @Override
    public Result<ActivityQa> askQuestion(Long activityId, Long userId, String content) {
        if (content == null || content.trim().isEmpty()) {
            return Result.error("问题内容不能为空");
        }
        Activity activity = activityMapper.findById(activityId);
        if (activity == null) return Result.error("活动不存在");

        ActivityQa qa = new ActivityQa();
        qa.setActivityId(activityId);
        qa.setUserId(userId);
        qa.setContent(content.trim());
        qaMapper.insert(qa);
        return Result.success(qa);
    }

    @Override
    public Result<ActivityQa> reply(Long activityId, Long userId, Long questionId, String content) {
        if (content == null || content.trim().isEmpty()) {
            return Result.error("回复内容不能为空");
        }
        ActivityQa parent = qaMapper.findById(questionId);
        if (parent == null || parent.getParentId() != null) {
            return Result.error("问题不存在");
        }

        ActivityQa qa = new ActivityQa();
        qa.setActivityId(activityId);
        qa.setUserId(userId);
        qa.setParentId(questionId);
        qa.setContent(content.trim());
        qaMapper.insert(qa);
        return Result.success(qa);
    }

    @Override
    public Result<Void> delete(Long qaId, Long userId, List<String> roles) {
        ActivityQa qa = qaMapper.findById(qaId);
        if (qa == null) return Result.error("记录不存在");

        boolean isAdmin = roles != null && roles.contains("ADMIN");
        if (!qa.getUserId().equals(userId) && !isAdmin) {
            return Result.error(403, "无权删除");
        }
        qaMapper.deleteById(qaId);
        return Result.success();
    }
}
