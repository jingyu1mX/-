package com.camp.controller;

import com.camp.common.Result;
import com.camp.entity.User;
import com.camp.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * 用户：个人资料、密码修改
 */
@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 查看个人资料
     */
    @GetMapping("/profile")
    public Result<User> profile(HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        User user = userService.findById(userId);
        user.setPassword(null);
        return Result.success(user);
    }

    /**
     * 修改个人资料
     */
    @PutMapping("/profile")
    public Result<Void> updateProfile(@RequestBody User user, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        user.setId(userId);
        user.setPassword(null);
        user.setStatus(null);
        if (userService.update(user)) {
            return Result.success();
        }
        return Result.error("修改失败");
    }

    /**
     * 修改密码
     */
    @PutMapping("/password")
    public Result<Void> updatePassword(@RequestBody Map<String, String> body, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        String oldPwd = body.get("oldPassword");
        String newPwd = body.get("newPassword");
        if (userService.updatePassword(userId, oldPwd, newPwd)) {
            return Result.success();
        }
        return Result.error("原密码错误");
    }
}
