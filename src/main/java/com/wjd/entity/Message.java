package com.wjd.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Message {

    private Long id;
    private Long senderId;
    private Long receiverId;
    private String content;
    private String contentType;
    private String conversationType;
    private Long relatedActivityId;
    private Integer isRead;
    private Integer deletedBySender;
    private Integer deletedByReceiver;
    private LocalDateTime createdAt;
}
