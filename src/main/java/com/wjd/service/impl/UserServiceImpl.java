package com.wjd.service.impl;

import com.wjd.common.Result;
import com.wjd.dto.ChangePasswordRequest;
import com.wjd.dto.UpdateProfileRequest;
import com.wjd.dto.UserProfileResponse;
import com.wjd.entity.*;
import com.wjd.mapper.*;
import com.wjd.service.UserService;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserAccountMapper userAccountMapper;

    @Autowired
    private UserRoleMapper userRoleMapper;

    @Autowired
    private StudentInfoMapper studentInfoMapper;

    @Autowired
    private OrganizerInfoMapper organizerInfoMapper;

    @Autowired
    private AdminInfoMapper adminInfoMapper;

    @Override
    public Result<UserProfileResponse> getProfile(Long userId) {
        UserAccount user = userAccountMapper.findById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }

        UserProfileResponse response = buildProfileResponse(user);
        return Result.success(response);
    }

    @Override
    public Result<Void> updateProfile(Long userId, UpdateProfileRequest request) {
        UserAccount user = userAccountMapper.findById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }

        user.setId(userId);
        if (request.getNickname() != null) {
            user.setNickname(request.getNickname());
        }
        if (request.getPhone() != null) {
            user.setPhone(request.getPhone());
        }
        if (request.getAvatar() != null) {
            user.setAvatar(request.getAvatar());
        }
        if (request.getGender() != null) {
            user.setGender(request.getGender());
        }
        if (request.getRealName() != null) {
            user.setRealName(request.getRealName());
        }

        userAccountMapper.updateProfile(user);
        return Result.success();
    }

    @Override
    public Result<Void> changePassword(Long userId, ChangePasswordRequest request) {
        // 校验两次密码是否一致
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            return Result.error("两次输入的新密码不一致");
        }

        // 校验密码强度
        if (!request.getNewPassword().matches("^(?=.*[a-zA-Z])(?=.*\\d).{8,}$")) {
            return Result.error("密码至少8位，且必须包含字母和数字");
        }

        UserAccount user = userAccountMapper.findById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }

        // 校验原密码
        if (!BCrypt.checkpw(request.getOldPassword(), user.getPassword())) {
            return Result.error("原密码错误");
        }

        // 新密码不能与原密码相同
        if (BCrypt.checkpw(request.getNewPassword(), user.getPassword())) {
            return Result.error("新密码不能与原密码相同");
        }

        String hashedPassword = BCrypt.hashpw(request.getNewPassword(), BCrypt.gensalt());
        userAccountMapper.updatePassword(userId, hashedPassword);
        return Result.success();
    }

    /**
     * 构建用户资料响应对象，包含角色扩展信息
     */
    public UserProfileResponse buildProfileResponse(UserAccount user) {
        UserProfileResponse response = new UserProfileResponse();
        response.setUserId(user.getId());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());
        response.setPhone(user.getPhone());
        response.setRealName(user.getRealName());
        response.setGender(user.getGender());
        response.setNickname(user.getNickname());
        response.setAvatar(user.getAvatar());
        response.setStatus(user.getStatus());
        response.setLoginFailCount(user.getLoginFailCount());
        response.setLockTime(user.getLockTime());
        if (user.getStatus() == 2 && user.getLockTime() != null) {
            response.setUnlockTime(user.getLockTime().plusMinutes(30));
        }
        response.setCreatedAt(user.getCreatedAt());

        // 角色列表
        List<String> roles = userRoleMapper.findRoleCodesByUserId(user.getId());
        response.setRoles(roles);

        // 学生信息
        if (roles.contains("STUDENT")) {
            StudentInfo student = studentInfoMapper.findByUserId(user.getId());
            if (student != null) {
                response.setStudentNo(student.getStudentNo());
                response.setClassName(student.getClassName());
                response.setEnrollmentYear(student.getEnrollmentYear());
                if (student.getEnrollmentYear() != null) {
                    // 学年计算：9月前属于上一学年，9月及之后属于当前学年
                    int currentYear = LocalDate.now().getYear();
                    int currentMonth = LocalDate.now().getMonthValue();
                    int academicYear = currentMonth >= 9 ? currentYear : currentYear - 1;
                    int grade = academicYear - student.getEnrollmentYear() + 1;
                    response.setGrade(Math.max(1, Math.min(4, grade)));
                }
            }
        }

        // 组织者信息
        if (roles.contains("ORGANIZER")) {
            OrganizerInfo organizer = organizerInfoMapper.findByUserId(user.getId());
            if (organizer != null) {
                response.setOrganizerStaffNo(organizer.getStaffNo());
                response.setDepartment(organizer.getDepartment());
            }
        }

        // 管理员信息
        if (roles.contains("ADMIN")) {
            AdminInfo admin = adminInfoMapper.findByUserId(user.getId());
            if (admin != null) {
                response.setAdminStaffNo(admin.getStaffNo());
            }
        }

        return response;
    }
}
