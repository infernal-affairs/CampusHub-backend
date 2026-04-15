package com.wjd.controller;

import com.wjd.common.Result;
import com.wjd.service.FriendService;
import com.wjd.utils.CurrentUserHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/friends")
public class FriendController {

    @Autowired
    private FriendService friendService;

    @GetMapping("/search")
    public Result<List<Map<String, Object>>> search(@RequestParam String keyword) {
        Long userId = CurrentUserHolder.getUserId();
        return friendService.searchUsers(userId, keyword);
    }

    @PostMapping("/request")
    public Result<Void> sendRequest(@RequestBody Map<String, Object> body) {
        Long fromUserId = CurrentUserHolder.getUserId();
        Long toUserId = Long.valueOf(body.get("toUserId").toString());
        return friendService.sendRequest(fromUserId, toUserId);
    }

    @GetMapping("/requests")
    public Result<List<Map<String, Object>>> getReceivedRequests() {
        Long userId = CurrentUserHolder.getUserId();
        return friendService.getReceivedRequests(userId);
    }

    @GetMapping("/requests/sent")
    public Result<List<Map<String, Object>>> getSentRequests() {
        Long userId = CurrentUserHolder.getUserId();
        return friendService.getSentRequests(userId);
    }

    @PutMapping("/request/{id}/accept")
    public Result<Void> accept(@PathVariable Long id) {
        Long userId = CurrentUserHolder.getUserId();
        return friendService.acceptRequest(id, userId);
    }

    @PutMapping("/request/{id}/reject")
    public Result<Void> reject(@PathVariable Long id) {
        Long userId = CurrentUserHolder.getUserId();
        return friendService.rejectRequest(id, userId);
    }

    @GetMapping
    public Result<List<Map<String, Object>>> getFriendList() {
        Long userId = CurrentUserHolder.getUserId();
        return friendService.getFriendList(userId);
    }

    @PutMapping("/{friendId}/remark")
    public Result<Void> updateRemark(@PathVariable Long friendId, @RequestBody Map<String, String> body) {
        Long userId = CurrentUserHolder.getUserId();
        return friendService.updateRemark(userId, friendId, body.get("remark"));
    }

    @DeleteMapping("/{friendId}")
    public Result<Void> deleteFriend(@PathVariable Long friendId) {
        Long userId = CurrentUserHolder.getUserId();
        return friendService.deleteFriend(userId, friendId);
    }

    @GetMapping("/{friendId}/profile")
    public Result<Map<String, Object>> getFriendProfile(@PathVariable Long friendId) {
        Long userId = CurrentUserHolder.getUserId();
        return friendService.getFriendProfile(userId, friendId);
    }
}
