package com.wjd.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class RegistrationAnswer {

    private Long id;
    private Long registrationId;
    private Long questionId;
    private String answerText;
    private LocalDateTime createdAt;
}
