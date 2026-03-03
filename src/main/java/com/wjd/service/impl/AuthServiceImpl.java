package com.wjd.service.impl;

import com.wjd.common.Result;
import com.wjd.dto.*;
import com.wjd.entity.*;
import com.wjd.mapper.*;
import com.wjd.service.AuthService;
import com.wjd.service.EmailService;
import com.wjd.utils.JwtUtils;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Random;

@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private UserAccountMapper userAccountMapper;

    @Autowired
    private RoleMapper roleMapper;

    @Autowired
    private UserRoleMapper userRoleMapper;

    @Autowired
    private StudentInfoMapper studentInfoMapper;

    @Autowired
    private EmailVerificationMapper emailVerificationMapper;

    @Autowired
    private EmailService emailService;

    @Autowired
    private JwtUtils jwtUtils;

    @Override
    public Result<LoginResponse> login(LoginRequest request) {
        String account = request.getAccount();
        String password = request.getPassword();

        // 智能匹配账号：用户名/邮箱/手机号
        UserAccount user = userAccountMapper.findByAccount(account);

        // 尝试通过学号查找
        if (user == null) {
            user = userAccountMapper.findByStudentNo(account);
        }

        // 尝试通过工号查找
        if (user == null) {
            user = userAccountMapper.findByStaffNo(account);
        }

        // 用户不存在 - 返回通用错误信息（防枚举）
        if (user == null) {
            return Result.error("账号或密码错误");
        }

        // 检查账户状态
        if (user.getStatus() == 0) {
            return Result.error("账号未激活，请先完成邮箱验证");
        }
        if (user.getStatus() == 3) {
            return Result.error("账号已被禁用，请联系管理员");
        }
        if (user.getStatus() == 2) {
            if (user.getLockTime() != null) {
                LocalDateTime unlockTime = user.getLockTime().plusMinutes(30);
                if (LocalDateTime.now().isBefore(unlockTime)) {
                    String unlockTimeStr = unlockTime.format(DateTimeFormatter.ofPattern("HH:mm"));
                    return Result.error("账号已被锁定，请在 " + unlockTimeStr + " 后再试");
                } else {
                    // 自动解锁
                    userAccountMapper.updateStatus(user.getId(), 1);
                    userAccountMapper.resetLoginFailCount(user.getId());
                    user.setStatus(1);
                    user.setLoginFailCount(0);
                }
            }
        }

        // 校验密码
        if (!BCrypt.checkpw(password, user.getPassword())) {
            int failCount = (user.getLoginFailCount() == null ? 0 : user.getLoginFailCount()) + 1;
            userAccountMapper.updateLoginFailCount(user.getId(), failCount);

            if (failCount >= 5) {
                userAccountMapper.updateStatusAndLockTime(user.getId(), 2, LocalDateTime.now());
                return Result.error("密码错误次数过多，账号已被锁定30分钟");
            }

            return Result.error("账号或密码错误");
        }

        // 登录成功 - 重置失败次数
        userAccountMapper.resetLoginFailCount(user.getId());

        // 获取用户角色
        List<String> roles = userRoleMapper.findRoleCodesByUserId(user.getId());

        // 生成令牌
        String accessToken = jwtUtils.generateAccessToken(user.getId(), roles);
        String refreshToken = jwtUtils.generateRefreshToken(user.getId());

        // 构建响应
        LoginResponse response = new LoginResponse();
        response.setAccessToken(accessToken);
        response.setRefreshToken(refreshToken);
        response.setUserId(user.getId());
        response.setUsername(user.getUsername());
        response.setNickname(user.getNickname());
        response.setRoles(roles);

        return Result.success(response);
    }

    @Override
    @Transactional
    public Result<Void> register(RegisterRequest request) {
        // 校验两次密码是否一致
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            return Result.error("两次输入的密码不一致");
        }

        // 校验密码强度：至少8位，包含字母和数字
        if (!request.getPassword().matches("^(?=.*[a-zA-Z])(?=.*\\d).{8,}$")) {
            return Result.error("密码至少8位，且必须包含字母和数字");
        }

        // 校验用户名唯一性
        if (userAccountMapper.findByUsername(request.getUsername()) != null) {
            return Result.error("用户名已存在");
        }

        // 校验邮箱唯一性
        if (userAccountMapper.findByEmail(request.getEmail()) != null) {
            return Result.error("邮箱已被注册");
        }

        // 校验学号唯一性
        if (studentInfoMapper.findByStudentNo(request.getStudentNo()) != null) {
            return Result.error("学号已被注册");
        }

        // 校验邮箱验证码
        EmailVerification verification = emailVerificationMapper.findLatestByEmailAndType(request.getEmail(), 1);
        if (verification == null || verification.getUsed() == 1) {
            return Result.error("验证码无效，请重新获取");
        }
        if (LocalDateTime.now().isAfter(verification.getExpiredAt())) {
            return Result.error("验证码已过期，请重新获取");
        }
        if (!verification.getCode().equals(request.getCode())) {
            return Result.error("验证码错误");
        }

        // 标记验证码已使用
        emailVerificationMapper.markAsUsed(verification.getId());

        // 创建用户账户
        UserAccount user = new UserAccount();
        user.setUsername(request.getUsername());
        user.setPassword(BCrypt.hashpw(request.getPassword(), BCrypt.gensalt()));
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setRealName(request.getRealName());
        user.setGender(request.getGender());
        user.setNickname(request.getNickname());
        user.setStatus(1); // ACTIVE（注册时已通过邮箱验证）

        userAccountMapper.insert(user);

        // 创建学生信息
        StudentInfo studentInfo = new StudentInfo();
        studentInfo.setUserId(user.getId());
        studentInfo.setStudentNo(request.getStudentNo());
        studentInfo.setClassName(request.getClassName());
        studentInfo.setEnrollmentYear(request.getEnrollmentYear());

        studentInfoMapper.insert(studentInfo);

        // 分配学生角色
        Role studentRole = roleMapper.findByCode("STUDENT");
        if (studentRole != null) {
            UserRole userRole = new UserRole();
            userRole.setUserId(user.getId());
            userRole.setRoleId(studentRole.getId());
            userRoleMapper.insert(userRole);
        }

        return Result.success();
    }

    @Override
    public Result<Void> sendCode(SendCodeRequest request) {
        // 频率限制：同一邮箱60秒内只能发一次
        EmailVerification latest = emailVerificationMapper.findLatestByEmailAndType(request.getEmail(), request.getType());
        if (latest != null) {
            long seconds = Duration.between(latest.getCreatedAt(), LocalDateTime.now()).getSeconds();
            if (seconds < 60) {
                return Result.error("验证码发送过于频繁，请" + (60 - seconds) + "秒后再试");
            }
        }

        // 注册场景：检查邮箱是否已注册
        if (request.getType() == 1) {
            if (userAccountMapper.findByEmail(request.getEmail()) != null) {
                return Result.error("该邮箱已被注册");
            }
        }

        // 忘记密码场景：检查邮箱是否存在
        if (request.getType() == 2) {
            if (userAccountMapper.findByEmail(request.getEmail()) == null) {
                return Result.error("该邮箱未注册");
            }
        }

        // 生成6位验证码
        String code = String.format("%06d", new Random().nextInt(1000000));

        // 保存到数据库
        EmailVerification verification = new EmailVerification();
        verification.setEmail(request.getEmail());
        verification.setCode(code);
        verification.setType(request.getType());
        verification.setExpiredAt(LocalDateTime.now().plusMinutes(5));

        emailVerificationMapper.insert(verification);

        // 发送邮件
        emailService.sendVerificationCode(request.getEmail(), code, request.getType());

        return Result.success();
    }

    @Override
    @Transactional
    public Result<Void> forgotPassword(ForgotPasswordRequest request) {
        // 校验两次密码是否一致
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            return Result.error("两次输入的密码不一致");
        }

        // 校验密码强度
        if (!request.getNewPassword().matches("^(?=.*[a-zA-Z])(?=.*\\d).{8,}$")) {
            return Result.error("密码至少8位，且必须包含字母和数字");
        }

        // 查找用户
        UserAccount user = userAccountMapper.findByEmail(request.getEmail());
        if (user == null) {
            return Result.error("该邮箱未注册");
        }

        // 校验验证码
        EmailVerification verification = emailVerificationMapper.findLatestByEmailAndType(request.getEmail(), 2);
        if (verification == null || verification.getUsed() == 1) {
            return Result.error("验证码无效，请重新获取");
        }
        if (LocalDateTime.now().isAfter(verification.getExpiredAt())) {
            return Result.error("验证码已过期，请重新获取");
        }
        if (!verification.getCode().equals(request.getCode())) {
            return Result.error("验证码错误");
        }

        // 标记验证码已使用
        emailVerificationMapper.markAsUsed(verification.getId());

        // 更新密码
        String hashedPassword = BCrypt.hashpw(request.getNewPassword(), BCrypt.gensalt());
        userAccountMapper.updatePassword(user.getId(), hashedPassword);

        return Result.success();
    }
}
