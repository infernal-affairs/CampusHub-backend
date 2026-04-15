package com.wjd.service.impl;

import com.wjd.common.Result;
import com.wjd.entity.*;
import com.wjd.mapper.*;
import com.wjd.service.FriendService;
import com.wjd.service.RedisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class FriendServiceImpl implements FriendService {

    @Autowired
    private FriendRequestMapper friendRequestMapper;
    @Autowired
    private FriendshipMapper friendshipMapper;
    @Autowired
    private UserAccountMapper userAccountMapper;
    @Autowired
    private UserRoleMapper userRoleMapper;
    @Autowired
    private StudentInfoMapper studentInfoMapper;
    @Autowired
    private OrganizerInfoMapper organizerInfoMapper;
    @Autowired
    private MessageMapper messageMapper;
    @Autowired
    private RedisService redisService;

    @Override
    public Result<List<Map<String, Object>>> searchUsers(Long currentUserId, String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return Result.success(Collections.emptyList());
        }
        String kw = keyword.trim();
        Set<Long> foundIds = new LinkedHashSet<>();
        List<UserAccount> results = new ArrayList<>();

        // 按用户名
        UserAccount byUsername = userAccountMapper.findByUsername(kw);
        if (byUsername != null && !byUsername.getId().equals(currentUserId)) {
            foundIds.add(byUsername.getId());
            results.add(byUsername);
        }
        // 按学号
        UserAccount byStudentNo = userAccountMapper.findByStudentNo(kw);
        if (byStudentNo != null && !byStudentNo.getId().equals(currentUserId) && !foundIds.contains(byStudentNo.getId())) {
            foundIds.add(byStudentNo.getId());
            results.add(byStudentNo);
        }
        // 按工号
        UserAccount byStaffNo = userAccountMapper.findByStaffNo(kw);
        if (byStaffNo != null && !byStaffNo.getId().equals(currentUserId) && !foundIds.contains(byStaffNo.getId())) {
            foundIds.add(byStaffNo.getId());
            results.add(byStaffNo);
        }
        // 按手机号
        UserAccount byPhone = userAccountMapper.findByAccount(kw);
        if (byPhone != null && !byPhone.getId().equals(currentUserId) && !foundIds.contains(byPhone.getId())) {
            foundIds.add(byPhone.getId());
            results.add(byPhone);
        }
        // 按昵称模糊搜索（需要新方法）
        List<UserAccount> byNickname = userAccountMapper.findByNicknameLike(kw);
        if (byNickname != null) {
            for (UserAccount u : byNickname) {
                if (!u.getId().equals(currentUserId) && !foundIds.contains(u.getId())) {
                    foundIds.add(u.getId());
                    results.add(u);
                }
            }
        }

        // 过滤掉管理员
        List<Map<String, Object>> list = new ArrayList<>();
        for (UserAccount u : results) {
            List<String> roles = userRoleMapper.findRoleCodesByUserId(u.getId());
            if (roles.contains("ADMIN")) continue;

            Map<String, Object> card = new HashMap<>();
            card.put("userId", u.getId());
            card.put("username", u.getUsername());
            card.put("nickname", u.getNickname());
            card.put("avatar", u.getAvatar());
            card.put("roles", roles);

            // 好友状态
            boolean isFriend = friendshipMapper.areFriends(currentUserId, u.getId());
            card.put("isFriend", isFriend);

            FriendRequest pending = friendRequestMapper.findPendingBetween(currentUserId, u.getId());
            card.put("hasPendingRequest", pending != null);

            if (roles.contains("STUDENT")) {
                StudentInfo si = studentInfoMapper.findByUserId(u.getId());
                if (si != null) card.put("studentNo", si.getStudentNo());
            }
            if (roles.contains("ORGANIZER")) {
                OrganizerInfo oi = organizerInfoMapper.findByUserId(u.getId());
                if (oi != null) {
                    card.put("staffNo", oi.getStaffNo());
                    card.put("department", oi.getDepartment());
                }
            }
            list.add(card);
            if (list.size() >= 20) break;
        }
        return Result.success(list);
    }

    @Override
    public Result<Void> sendRequest(Long fromUserId, Long toUserId) {
        if (fromUserId.equals(toUserId)) return Result.error("不能添加自己为好友");

        UserAccount toUser = userAccountMapper.findById(toUserId);
        if (toUser == null) return Result.error("用户不存在");

        List<String> toRoles = userRoleMapper.findRoleCodesByUserId(toUserId);
        if (toRoles.contains("ADMIN")) return Result.error("不能添加管理员为好友");

        if (friendshipMapper.areFriends(fromUserId, toUserId)) return Result.error("你们已经是好友了");

        FriendRequest existing = friendRequestMapper.findPendingBetween(fromUserId, toUserId);
        if (existing != null) return Result.error("已有待处理的好友申请");

        FriendRequest req = new FriendRequest();
        req.setFromUserId(fromUserId);
        req.setToUserId(toUserId);
        req.setStatus("PENDING");
        friendRequestMapper.insert(req);

        redisService.delete("badge:" + toUserId);
        return Result.success();
    }

    @Override
    public Result<List<Map<String, Object>>> getReceivedRequests(Long userId) {
        List<FriendRequest> requests = friendRequestMapper.findPendingByToUser(userId);
        List<Map<String, Object>> list = new ArrayList<>();
        for (FriendRequest r : requests) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", r.getId());
            item.put("fromUserId", r.getFromUserId());
            item.put("status", r.getStatus());
            item.put("createdAt", r.getCreatedAt());
            UserAccount from = userAccountMapper.findById(r.getFromUserId());
            if (from != null) {
                item.put("fromNickname", from.getNickname() != null ? from.getNickname() : from.getUsername());
                item.put("fromAvatar", from.getAvatar());
                item.put("fromUsername", from.getUsername());
            }
            list.add(item);
        }
        return Result.success(list);
    }

    @Override
    public Result<List<Map<String, Object>>> getSentRequests(Long userId) {
        List<FriendRequest> requests = friendRequestMapper.findByFromUser(userId);
        List<Map<String, Object>> list = new ArrayList<>();
        for (FriendRequest r : requests) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", r.getId());
            item.put("toUserId", r.getToUserId());
            item.put("status", r.getStatus());
            item.put("createdAt", r.getCreatedAt());
            UserAccount to = userAccountMapper.findById(r.getToUserId());
            if (to != null) {
                item.put("toNickname", to.getNickname() != null ? to.getNickname() : to.getUsername());
                item.put("toAvatar", to.getAvatar());
                item.put("toUsername", to.getUsername());
            }
            list.add(item);
        }
        return Result.success(list);
    }

    @Override
    @Transactional
    public Result<Void> acceptRequest(Long requestId, Long userId) {
        FriendRequest req = friendRequestMapper.findById(requestId);
        if (req == null) return Result.error("申请不存在");
        if (!req.getToUserId().equals(userId)) return Result.error("无权操作");
        if (!"PENDING".equals(req.getStatus())) return Result.error("申请已处理");

        friendRequestMapper.updateStatus(requestId, "ACCEPTED");

        // 双向建立好友关系
        Friendship f1 = new Friendship();
        f1.setUserId(req.getFromUserId());
        f1.setFriendId(req.getToUserId());
        friendshipMapper.insert(f1);

        Friendship f2 = new Friendship();
        f2.setUserId(req.getToUserId());
        f2.setFriendId(req.getFromUserId());
        friendshipMapper.insert(f2);

        redisService.delete("badge:" + req.getFromUserId());
        redisService.delete("badge:" + req.getToUserId());
        return Result.success();
    }

    @Override
    public Result<Void> rejectRequest(Long requestId, Long userId) {
        FriendRequest req = friendRequestMapper.findById(requestId);
        if (req == null) return Result.error("申请不存在");
        if (!req.getToUserId().equals(userId)) return Result.error("无权操作");
        if (!"PENDING".equals(req.getStatus())) return Result.error("申请已处理");

        friendRequestMapper.updateStatus(requestId, "REJECTED");
        return Result.success();
    }

    @Override
    public Result<List<Map<String, Object>>> getFriendList(Long userId) {
        List<Friendship> friendships = friendshipMapper.findByUserId(userId);
        List<Map<String, Object>> list = new ArrayList<>();
        for (Friendship f : friendships) {
            UserAccount friend = userAccountMapper.findById(f.getFriendId());
            if (friend == null) continue;
            Map<String, Object> item = new HashMap<>();
            item.put("friendId", f.getFriendId());
            item.put("remark", f.getRemark());
            item.put("nickname", friend.getNickname() != null ? friend.getNickname() : friend.getUsername());
            item.put("username", friend.getUsername());
            item.put("avatar", friend.getAvatar());
            item.put("createdAt", f.getCreatedAt());
            list.add(item);
        }
        return Result.success(list);
    }

    @Override
    public Result<Void> updateRemark(Long userId, Long friendId, String remark) {
        if (!friendshipMapper.areFriends(userId, friendId)) return Result.error("对方不是你的好友");
        friendshipMapper.updateRemark(userId, friendId, remark);
        return Result.success();
    }

    @Override
    @Transactional
    public Result<Void> deleteFriend(Long userId, Long friendId) {
        if (!friendshipMapper.areFriends(userId, friendId)) return Result.error("对方不是你的好友");

        // 插入 SYSTEM_UNFRIEND 消息给对方
        Message sysMsg = new Message();
        sysMsg.setSenderId(userId);
        sysMsg.setReceiverId(friendId);
        sysMsg.setContent("对方已解除好友关系");
        sysMsg.setContentType("SYSTEM_UNFRIEND");
        sysMsg.setConversationType("FRIEND");
        messageMapper.insert(sysMsg);

        // 解除好友关系
        friendshipMapper.deleteBoth(userId, friendId);

        redisService.delete("badge:" + friendId);
        redisService.delete("msg:unread:" + friendId);
        return Result.success();
    }

    @Override
    public Result<Map<String, Object>> getFriendProfile(Long userId, Long friendId) {
        if (!friendshipMapper.areFriends(userId, friendId)) return Result.error("对方不是你的好友");

        UserAccount friend = userAccountMapper.findById(friendId);
        if (friend == null) return Result.error("用户不存在");

        Friendship fs = friendshipMapper.findByUserAndFriend(userId, friendId);

        Map<String, Object> profile = new HashMap<>();
        profile.put("userId", friend.getId());
        profile.put("username", friend.getUsername());
        profile.put("nickname", friend.getNickname());
        profile.put("avatar", friend.getAvatar());
        profile.put("gender", friend.getGender());
        profile.put("remark", fs != null ? fs.getRemark() : null);

        List<String> roles = userRoleMapper.findRoleCodesByUserId(friendId);
        profile.put("roles", roles);

        if (roles.contains("STUDENT")) {
            StudentInfo si = studentInfoMapper.findByUserId(friendId);
            if (si != null) {
                profile.put("studentNo", si.getStudentNo());
                profile.put("className", si.getClassName());
            }
        }
        if (roles.contains("ORGANIZER")) {
            OrganizerInfo oi = organizerInfoMapper.findByUserId(friendId);
            if (oi != null) {
                profile.put("staffNo", oi.getStaffNo());
                profile.put("department", oi.getDepartment());
            }
        }
        return Result.success(profile);
    }
}
