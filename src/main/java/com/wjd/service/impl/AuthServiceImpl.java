package com.wjd.service.impl;

import com.wjd.common.Result;
import com.wjd.dto.*;
import com.wjd.entity.*;
import com.wjd.mapper.*;
import com.wjd.service.AuthService;
import com.wjd.service.EmailService;
import com.wjd.service.RedisService;
import com.wjd.utils.JwtUtils;
import io.jsonwebtoken.Claims;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import java.util.Date;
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
    private EmailService emailService;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private RedisService redisService;

    @Value("${campushub.jwt.access-expiration}")
    private long accessExpiration;

    private static final String EMAIL_CODE_PREFIX = "email:code:";
    private static final String EMAIL_RATE_PREFIX  = "email:rate:";
    private static final String JWT_BLACKLIST_PREFIX = "jwt:blacklist:";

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

        // 处理锁定状态的自动解锁（不提前暴露账户存在性）
        if (user.getStatus() == 2 && user.getLockTime() != null) {
            LocalDateTime unlockTime = user.getLockTime().plusMinutes(30);
            if (LocalDateTime.now().isAfter(unlockTime)) {
                // 锁定已过期，自动解锁
                userAccountMapper.updateStatus(user.getId(), 1);
                userAccountMapper.resetLoginFailCount(user.getId());
                user.setStatus(1);
                user.setLoginFailCount(0);
            }
        }

        // 账户状态检查
        if (user.getStatus() == 3) {
            return Result.error("该账户已被禁用，请联系管理员");
        }
        if (user.getStatus() == 2) {
            long remaining = java.time.Duration.between(LocalDateTime.now(),
                    user.getLockTime().plusMinutes(30)).toMinutes();
            return Result.error("账号已被锁定，请" + Math.max(1, remaining) + "分钟后再试");
        }
        if (user.getStatus() != 1) {
            return Result.error("账号或密码错误");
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

        // 校验邮箱验证码（Redis）
        String codeKey = EMAIL_CODE_PREFIX + "1:" + request.getEmail();
        Object storedCode = redisService.get(codeKey);
        if (storedCode == null) {
            return Result.error("验证码无效或已过期，请重新获取");
        }
        if (!storedCode.toString().equals(request.getCode())) {
            return Result.error("验证码错误");
        }
        // 验证成功后立即删除，防止重复使用
        redisService.delete(codeKey);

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
        String rateKey = EMAIL_RATE_PREFIX + request.getType() + ":" + request.getEmail();

        // 频率限制：同一邮箱60秒内只能发一次（Redis）
        if (redisService.hasKey(rateKey)) {
            long remaining = redisService.getExpire(rateKey);
            return Result.error("验证码发送过于频繁，请" + remaining + "秒后再试");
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

        // 存入 Redis，5分钟有效
        String codeKey = EMAIL_CODE_PREFIX + request.getType() + ":" + request.getEmail();
        redisService.set(codeKey, code, 300);
        // 设置60秒发送频率限制
        redisService.set(rateKey, "1", 60);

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

        // 校验验证码（Redis）
        String codeKey = EMAIL_CODE_PREFIX + "2:" + request.getEmail();
        Object storedCode = redisService.get(codeKey);
        if (storedCode == null) {
            return Result.error("验证码无效或已过期，请重新获取");
        }
        if (!storedCode.toString().equals(request.getCode())) {
            return Result.error("验证码错误");
        }
        redisService.delete(codeKey);

        // 更新密码
        String hashedPassword = BCrypt.hashpw(request.getNewPassword(), BCrypt.gensalt());
        userAccountMapper.updatePassword(user.getId(), hashedPassword);

        return Result.success();
    }

    @Override
    public Result<Void> logout(String token) {
        try {
            Claims claims = jwtUtils.parseToken(token);
            Date expiration = claims.getExpiration();
            long ttlSeconds = (expiration.getTime() - System.currentTimeMillis()) / 1000;
            if (ttlSeconds > 0) {
                redisService.set(JWT_BLACKLIST_PREFIX + token, "1", ttlSeconds);
            }
        } catch (Exception ignored) { }
        return Result.success();
    }

    @Override
    public Result<LoginResponse> refreshToken(String refreshToken) {
        // 1. 校验 token 合法性
        if (!jwtUtils.validateToken(refreshToken)) {
            return Result.error("Refresh Token 已过期或无效，请重新登录");
        }

        // 2. 解析 token
        Claims claims = jwtUtils.parseToken(refreshToken);

        // 3. 校验是 refresh 类型
        String tokenType = claims.get("type", String.class);
        if (!"refresh".equals(tokenType)) {
            return Result.error("令牌类型无效");
        }

        // 4. 检查黑名单
        if (redisService.hasKey(JWT_BLACKLIST_PREFIX + refreshToken)) {
            return Result.error("Refresh Token 已被注销，请重新登录");
        }

        // 5. 获取用户信息
        Long userId = Long.parseLong(claims.getSubject());
        UserAccount user = userAccountMapper.findById(userId);
        if (user == null || user.getStatus() != 1) {
            return Result.error("用户不存在或已被禁用");
        }

        // 6. 获取最新角色
        List<String> roles = userRoleMapper.findRoleCodesByUserId(userId);

        // 7. 生成新 token 对
        String newAccessToken = jwtUtils.generateAccessToken(userId, roles);
        String newRefreshToken = jwtUtils.generateRefreshToken(userId);

        // 8. 将旧 refresh token 加入黑名单（防止重复使用）
        Date expiration = claims.getExpiration();
        long ttlSeconds = (expiration.getTime() - System.currentTimeMillis()) / 1000;
        if (ttlSeconds > 0) {
            redisService.set(JWT_BLACKLIST_PREFIX + refreshToken, "1", ttlSeconds);
        }

        // 9. 构建响应
        LoginResponse response = new LoginResponse();
        response.setAccessToken(newAccessToken);
        response.setRefreshToken(newRefreshToken);
        response.setUserId(userId);
        response.setUsername(user.getUsername());
        response.setNickname(user.getNickname());
        response.setRoles(roles);

        return Result.success(response);
    }
}
