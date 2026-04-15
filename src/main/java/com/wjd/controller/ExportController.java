package com.wjd.controller;

import com.wjd.entity.Activity;
import com.wjd.entity.ActivityRegistration;
import com.wjd.entity.StudentInfo;
import com.wjd.entity.UserAccount;
import com.wjd.mapper.ActivityMapper;
import com.wjd.mapper.ActivityRegistrationMapper;
import com.wjd.mapper.StudentInfoMapper;
import com.wjd.mapper.UserAccountMapper;
import com.wjd.utils.CurrentUserHolder;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.PrintWriter;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/export")
public class ExportController {

    @Autowired
    private ActivityRegistrationMapper registrationMapper;

    @Autowired
    private ActivityMapper activityMapper;

    @Autowired
    private UserAccountMapper userAccountMapper;

    @Autowired
    private StudentInfoMapper studentInfoMapper;

    @GetMapping("/activities/{activityId}/registrations")
    public void exportRegistrations(@PathVariable Long activityId, HttpServletResponse response) throws Exception {
        List<String> roles = CurrentUserHolder.getRoles();
        Long currentUserId = CurrentUserHolder.getUserId();

        Activity activity = activityMapper.findById(activityId);
        if (activity == null) {
            response.setStatus(404);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":404,\"message\":\"活动不存在\"}");
            return;
        }

        boolean isAdmin = roles != null && roles.contains("ADMIN");
        boolean isCreator = activity.getCreatorId().equals(currentUserId);
        if (!isAdmin && !isCreator) {
            response.setStatus(403);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":403,\"message\":\"无权限导出\"}");
            return;
        }

        List<ActivityRegistration> regs = registrationMapper.findByActivityId(activityId);

        String fileName = URLEncoder.encode("报名名单_" + activity.getTitle() + ".csv", StandardCharsets.UTF_8);
        response.setContentType("text/csv;charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + fileName + "\"");
        response.setCharacterEncoding("UTF-8");

        PrintWriter writer = response.getWriter();
        // BOM for Excel UTF-8 compatibility
        writer.write('\ufeff');
        writer.println("序号,用户名,真实姓名,学号,报名时间,签到码");

        int idx = 1;
        for (ActivityRegistration reg : regs) {
            UserAccount user = userAccountMapper.findById(reg.getUserId());
            StudentInfo si = studentInfoMapper.findByUserId(reg.getUserId());
            String username = user != null ? user.getUsername() : "";
            String realName = user != null && user.getRealName() != null ? user.getRealName() : "";
            String studentNo = si != null && si.getStudentNo() != null ? si.getStudentNo() : "";
            String regTime = reg.getRegisteredAt() != null ? reg.getRegisteredAt().toString() : "";
            String code = reg.getCheckinCode() != null ? reg.getCheckinCode() : "";

            writer.println(idx + "," + escapeCsv(username) + "," + escapeCsv(realName) + "," + escapeCsv(studentNo) + "," + escapeCsv(regTime) + "," + escapeCsv(code));
            idx++;
        }
        writer.flush();
    }

    private String escapeCsv(String value) {
        if (value == null || value.isEmpty()) return "";
        // 防止CSV注入：如果字段以公式触发字符开头，前缀单引号中断公式解析
        if (value.charAt(0) == '=' || value.charAt(0) == '+' || value.charAt(0) == '-' || value.charAt(0) == '@'
                || value.charAt(0) == '\t' || value.charAt(0) == '\r') {
            value = "'" + value;
        }
        // 包含逗号、双引号、换行符时用双引号包裹
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            value = "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
