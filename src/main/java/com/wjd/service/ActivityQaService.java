package com.wjd.service;

import com.wjd.common.Result;
import com.wjd.entity.ActivityQa;

import java.util.List;

public interface ActivityQaService {

    Result<List<ActivityQa>> listQuestions(Long activityId);

    Result<List<ActivityQa>> listReplies(Long questionId);

    Result<ActivityQa> askQuestion(Long activityId, Long userId, String content);

    Result<ActivityQa> reply(Long activityId, Long userId, Long questionId, String content);

    Result<Void> delete(Long qaId, Long userId, List<String> roles);
}
