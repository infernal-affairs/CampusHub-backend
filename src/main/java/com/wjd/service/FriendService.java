package com.wjd.service;

import com.wjd.common.Result;

import java.util.List;
import java.util.Map;

public interface FriendService {

    Result<List<Map<String, Object>>> searchUsers(Long currentUserId, String keyword);

    Result<Void> sendRequest(Long fromUserId, Long toUserId);

    Result<List<Map<String, Object>>> getReceivedRequests(Long userId);

    Result<List<Map<String, Object>>> getSentRequests(Long userId);

    Result<Void> acceptRequest(Long requestId, Long userId);

    Result<Void> rejectRequest(Long requestId, Long userId);

    Result<List<Map<String, Object>>> getFriendList(Long userId);

    Result<Void> updateRemark(Long userId, Long friendId, String remark);

    Result<Void> deleteFriend(Long userId, Long friendId);

    Result<Map<String, Object>> getFriendProfile(Long userId, Long friendId);
}
