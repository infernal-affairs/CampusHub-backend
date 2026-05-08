package com.wjd.dto;

import com.wjd.entity.RegistrationAnswer;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class RegistrationResponse {

    private Long id;
    private Long activityId;
    private String activityTitle;
    private LocalDateTime activityEndTime;
    private Long creatorId;
    private Long userId;
    private String username;
    private String realName;
    private String studentNo;
    private String className;
    private Integer enrollmentYear;
    private String status;
    private String checkinCode;
    private LocalDateTime registeredAt;
    private Boolean checkedIn;
    private LocalDateTime checkinTime;
    private String checkinType;
    private List<RegistrationAnswer> answers;
}
