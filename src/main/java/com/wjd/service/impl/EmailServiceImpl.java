package com.wjd.service.impl;

import com.wjd.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailServiceImpl implements EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String from;

    @Override
    public void sendVerificationCode(String to, String code, int type) {
        String subject = type == 1 ? "CampusHub - 注册验证码" : "CampusHub - 密码重置验证码";
        String action = type == 1 ? "注册" : "重置密码";
        String content = String.format(
                "您好！\n\n您正在进行%s操作，验证码为：%s\n\n该验证码5分钟内有效，请勿将验证码泄露给他人。\n\n如非本人操作，请忽略此邮件。\n\nCampusHub 校园活动平台",
                action, code
        );

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(content);

        mailSender.send(message);
    }
}
