package com.wjd.dto;

import lombok.Data;

import java.util.List;

@Data
public class RegistrationRequest {

    private List<AnswerItem> answers;

    @Data
    public static class AnswerItem {
        private Long questionId;
        private String answerText;
    }
}
