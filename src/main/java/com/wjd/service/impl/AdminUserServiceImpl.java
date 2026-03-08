package com.wjd.service.impl;

import com.wjd.common.Result;
import com.wjd.dto.*;
import com.wjd.entity.*;
import com.wjd.mapper.AdminInfoMapper;
import com.wjd.mapper.OrganizerInfoMapper;
import com.wjd.mapper.RoleMapper;
import com.wjd.mapper.UserAccountMapper;
import com.wjd.mapper.UserRoleMapper;
import com.wjd.service.AdminUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AdminUserServiceImpl implements AdminUserService {

    @Autowired
    private UserAccountMapper userAccountMapper;

    @Autowired
    private UserRoleMapper userRoleMapper;

    @Autowired
    private RoleMapper roleMapper;

    @Autowired
    private OrganizerInfoMapper organizerInfoMapper;

    @Autowired
    private AdminInfoMapper adminInfoMapper;

    @Autowired
    private com.wjd.mapper.StudentInfoMapper studentInfoMapper;

    @Autowired
    private UserServiceImpl userService;

    @Override
    public Result<PageResponse<UserProfileResponse>> listUsers(AdminUserQuery query) {
        int offset = (query.getPageNum() - 1) * query.getPageSize();
        int limit = query.getPageSize();

        Long total = userAccountMapper.countUsers(query.getKeyword(), query.getStatus(), query.getRoleCode());
        List<UserAccount> users = userAccountMapper.listUsers(
                query.getKeyword(), query.getStatus(), query.getRoleCode(), offset, limit);

        List<UserProfileResponse> records = users.stream()
                .map(userService::buildProfileResponse)
                .collect(Collectors.toList());

        PageResponse<UserProfileResponse> page = PageResponse.of(records, total, query.getPageNum(), query.getPageSize());
        return Result.success(page);
    }

    @Override
    public Result<UserProfileResponse> getUserDetail(Long userId) {
        UserAccount user = userAccountMapper.findById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        return Result.success(userService.buildProfileResponse(user));
    }

    @Override
    public Result<Void> updateUserStatus(Long userId, Integer status) {
        UserAccount user = userAccountMapper.findById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }

        // 不允许对自己进行状态操作（由 Controller 层检查）
        // 状态值校验：1-ACTIVE, 3-DISABLED
        if (status != 1 && status != 3) {
            return Result.error("无效的状态值，仅支持启用(1)和禁用(3)");
        }

        if (user.getStatus().equals(status)) {
            String statusText = status == 1 ? "启用" : "禁用";
            return Result.error("该用户已处于" + statusText + "状态");
        }

        userAccountMapper.updateStatus(userId, status);

        // 如果是启用操作，同时重置登录失败计数
        if (status == 1) {
            userAccountMapper.resetLoginFailCount(userId);
        }

        return Result.success();
    }

    @Override
    @Transactional
    public Result<Void> assignRole(Long userId, AssignRoleRequest request) {
        UserAccount user = userAccountMapper.findById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }

        Role role = roleMapper.findByCode(request.getRoleCode());
        if (role == null) {
            return Result.error("角色不存在");
        }

        // 检查用户是否已拥有该角色
        List<String> existingRoles = userRoleMapper.findRoleCodesByUserId(userId);
        if (existingRoles.contains(request.getRoleCode())) {
            return Result.error("该用户已拥有此角色");
        }

        // 分配角色
        UserRole userRole = new UserRole();
        userRole.setUserId(userId);
        userRole.setRoleId(role.getId());
        userRoleMapper.insert(userRole);

        // 如果是组织者角色，创建组织者扩展信息
        if ("ORGANIZER".equals(request.getRoleCode())) {
            if (request.getStaffNo() == null || request.getStaffNo().isBlank()) {
                return Result.error("分配组织者角色时必须提供工号");
            }
            // 检查工号唯一性
            if (organizerInfoMapper.findByStaffNo(request.getStaffNo()) != null) {
                return Result.error("该工号已被使用");
            }
            OrganizerInfo info = new OrganizerInfo();
            info.setUserId(userId);
            info.setStaffNo(request.getStaffNo());
            info.setDepartment(request.getDepartment());
            organizerInfoMapper.insert(info);
        }

        // 如果是管理员角色，创建管理员扩展信息
        if ("ADMIN".equals(request.getRoleCode())) {
            if (request.getStaffNo() == null || request.getStaffNo().isBlank()) {
                return Result.error("分配管理员角色时必须提供工号");
            }
            if (adminInfoMapper.findByStaffNo(request.getStaffNo()) != null) {
                return Result.error("该工号已被使用");
            }
            AdminInfo info = new AdminInfo();
            info.setUserId(userId);
            info.setStaffNo(request.getStaffNo());
            adminInfoMapper.insert(info);
        }

        return Result.success();
    }

    @Override
    @Transactional
    public Result<Void> revokeRole(Long userId, String roleCode) {
        UserAccount user = userAccountMapper.findById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }

        Role role = roleMapper.findByCode(roleCode);
        if (role == null) {
            return Result.error("角色不存在");
        }

        // 检查用户是否拥有该角色
        List<String> existingRoles = userRoleMapper.findRoleCodesByUserId(userId);
        if (!existingRoles.contains(roleCode)) {
            return Result.error("该用户未拥有此角色");
        }

        // 不允许移除用户的最后一个角色
        if (existingRoles.size() <= 1) {
            return Result.error("不能移除用户的最后一个角色");
        }

        // 移除角色
        userRoleMapper.deleteByUserIdAndRoleId(userId, role.getId());

        // 如果是组织者角色，同时删除组织者扩展信息
        if ("ORGANIZER".equals(roleCode)) {
            organizerInfoMapper.deleteByUserId(userId);
        }

        // 如果是管理员角色，同时删除管理员扩展信息
        if ("ADMIN".equals(roleCode)) {
            adminInfoMapper.deleteByUserId(userId);
        }

        return Result.success();
    }

    @Override
    public Result<Void> resetPassword(Long userId) {
        UserAccount user = userAccountMapper.findById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        // 重置为默认密码：如有学号取后6位，否则用 "Abc123456"
        String defaultPwd = "Abc123456";
        com.wjd.entity.StudentInfo si = studentInfoMapper.findByUserId(userId);
        if (si != null && si.getStudentNo() != null && si.getStudentNo().length() >= 6) {
            defaultPwd = si.getStudentNo().substring(si.getStudentNo().length() - 6);
        }
        String hashed = org.mindrot.jbcrypt.BCrypt.hashpw(defaultPwd, org.mindrot.jbcrypt.BCrypt.gensalt());
        userAccountMapper.updatePassword(userId, hashed);
        return Result.success();
    }
}
