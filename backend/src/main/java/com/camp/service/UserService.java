package com.camp.service;

import com.camp.common.PageResult;
import com.camp.entity.User;

public interface UserService {
    /** 登录，返回 null 表示用户名不存在 / 密码错误 / 被封号 */
    User login(String username, String password);
    /** 返回封号状态：true=账号被封号 */
    boolean isBanned(String username);
    User findById(Integer id);
    User findByUsername(String username);
    /** 注册（普通用户） */
    boolean register(User user);
    /** 管理员新增用户 */
    boolean add(User user);
    /** 管理员/用户更新资料（不含密码/状态） */
    boolean update(User user);
    boolean updatePassword(Integer id, String oldPassword, String newPassword);
    /** 管理员重置密码 */
    boolean resetPassword(Integer id, String newPassword);
    boolean updateStatus(Integer id, Integer status);
    boolean deleteById(Integer id);
    PageResult<User> findPage(Integer page, Integer pageSize, String keyword, Integer status);
}
