package com.camp.controller;

import com.camp.common.Constants;
import com.camp.common.Result;
import com.camp.entity.Admin;
import com.camp.entity.User;
import com.camp.service.AdminService;
import com.camp.service.UserService;
import com.camp.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 认证控制器：登录/注册
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 登录
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");
        String role = body.get("role");

        if (role == null || role.isEmpty()) {
            // 自动判断：先查管理员再查用户
            Admin admin = adminService.login(username, password);
            if (admin != null) {
                return buildLoginResult(admin.getId(), admin.getUsername(), Constants.ROLE_ADMIN, admin.getName());
            }
            User user = userService.login(username, password);
            if (user != null) {
                return buildLoginResult(user.getId(), user.getUsername(), Constants.ROLE_USER, user.getName());
            }
            return Result.error("账号或密码错误");
        }

        if (Constants.ROLE_ADMIN.equals(role)) {
            Admin admin = adminService.login(username, password);
            if (admin == null) {
                return Result.error("账号或密码错误");
            }
            return buildLoginResult(admin.getId(), admin.getUsername(), Constants.ROLE_ADMIN, admin.getName());
        } else {
            User user = userService.login(username, password);
            if (user == null) {
                // 登录失败：再查下是不是账号已被封号
                if (userService.isBanned(username)) {
                    return Result.error("账号已被封号，请联系管理员");
                }
                return Result.error("账号或密码错误");
            }
            // 使用用户实体里的真实角色（普通 user / 商户 merchant）
            String actualRole = user.getRole() != null ? user.getRole() : Constants.ROLE_USER;
            // 如果请求端明确指定了 role 且不匹配，拒绝（防止普通 user 冒充 merchant）
            if (role != null && !role.isEmpty() && !role.equals(actualRole)) {
                return Result.error("该账号不支持以 " + role + " 身份登录");
            }
            return buildLoginResult(user.getId(), user.getUsername(), actualRole, user.getName());
        }
    }

    /**
     * 注册（仅普通用户）
     */
    @PostMapping("/register")
    public Result<Void> register(@RequestBody User user) {
        if (user.getUsername() == null || user.getPassword() == null) {
            return Result.error("账号密码不能为空");
        }
        if (userService.register(user)) {
            return Result.success();
        }
        return Result.error("该账号已存在");
    }

    private Result<Map<String, Object>> buildLoginResult(Integer userId, String username, String role, String name) {
        String token = jwtUtil.generate(userId, username, role);
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("role", role);
        data.put("userId", userId);
        data.put("username", username);
        data.put("name", name);
        return Result.success(data);
    }
}
