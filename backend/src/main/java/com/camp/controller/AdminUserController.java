package com.camp.controller;

import com.camp.common.PageResult;
import com.camp.common.Result;
import com.camp.entity.User;
import com.camp.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 管理员-用户管理（增删改查 + 封号/解封 + 重置密码）
 */
@RestController
@RequestMapping("/admin/user")
public class AdminUserController {

    @Autowired
    private UserService userService;

    /** 用户分页查询 */
    @GetMapping("/list")
    public Result<PageResult<User>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        PageResult<User> result = userService.findPage(page, pageSize, keyword, status);
        // 不向前端返回密码字段（含加密后的哈希）
        if (result.getRows() != null) {
            result.getRows().forEach(u -> u.setPassword(null));
        }
        return Result.success(result);
    }

    /** 用户详情 */
    @GetMapping("/{id}")
    public Result<User> detail(@PathVariable Integer id) {
        User u = userService.findById(id);
        if (u == null) return Result.error("不存在");
        u.setPassword(null);
        return Result.success(u);
    }

    /** 新增用户 */
    @PostMapping
    public Result<Void> add(@RequestBody User user) {
        if (user.getUsername() == null || user.getPassword() == null) {
            return Result.error("账号密码不能为空");
        }
        if (userService.findByUsername(user.getUsername()) != null) {
            return Result.error("账号已存在");
        }
        // 管理员新增：默认给普通 user 角色
        if (user.getRole() == null) user.setRole("user");
        if (userService.add(user)) return Result.success();
        return Result.error("新增失败");
    }

    /** 编辑用户（不含密码/状态） */
    @PutMapping
    public Result<Void> update(@RequestBody User user) {
        if (user.getId() == null) return Result.error("缺少用户ID");
        // 不允许通过这个接口修改密码/状态
        user.setPassword(null);
        user.setStatus(null);
        user.setRole(null);
        if (userService.update(user)) return Result.success();
        return Result.error("修改失败");
    }

    /** 删除用户 */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        if (userService.deleteById(id)) return Result.success();
        return Result.error("删除失败");
    }

    /** 封号 / 解封：status 1=正常 0=已封号 */
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Integer id, @RequestBody Map<String, Integer> body) {
        Integer status = body.get("status");
        if (status == null) return Result.error("缺少 status");
        if (userService.updateStatus(id, status)) return Result.success();
        return Result.error("操作失败");
    }

    /** 重置密码（默认给 123456，由前端弹窗自定义） */
    @PutMapping("/{id}/reset-password")
    public Result<Void> resetPassword(@PathVariable Integer id, @RequestBody Map<String, String> body) {
        String pwd = body.get("password");
        if (pwd == null || pwd.length() < 6) return Result.error("新密码至少 6 位");
        if (userService.resetPassword(id, pwd)) return Result.success();
        return Result.error("重置失败");
    }
}
