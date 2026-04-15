package com.wjd.controller;

import com.wjd.common.Result;
import com.wjd.service.BadgeService;
import com.wjd.utils.CurrentUserHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/badges")
public class BadgeController {

    @Autowired
    private BadgeService badgeService;

    @GetMapping
    public Result<Map<String, Object>> getBadges() {
        Long userId = CurrentUserHolder.getUserId();
        List<String> roles = CurrentUserHolder.getRoles();
        return badgeService.getBadges(userId, roles);
    }
}
