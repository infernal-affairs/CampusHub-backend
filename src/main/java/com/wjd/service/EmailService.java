package com.wjd.service;

public interface EmailService {

    void sendVerificationCode(String to, String code, int type);
}
