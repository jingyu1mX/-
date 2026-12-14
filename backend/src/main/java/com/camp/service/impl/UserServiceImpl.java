package com.camp.service.impl;

import com.camp.common.PageResult;
import com.camp.entity.User;
import com.camp.mapper.UserMapper;
import com.camp.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public User login(String username, String password) {
        User user = userMapper.findByUsername(username);
        if (user != null && passwordEncoder.matches(password, user.getPassword()) && user.getStatus() == 1) {
            return user;
        }
        return null;
    }

    @Override
    public boolean isBanned(String username) {
        User u = userMapper.findByUsername(username);
        return u != null && u.getStatus() != null && u.getStatus() != 1;
    }

    @Override
    public User findById(Integer id) {
        return userMapper.selectById(id);
    }

    @Override
    public User findByUsername(String username) {
        return userMapper.findByUsername(username);
    }

    @Override
    public boolean register(User user) {
        if (userMapper.findByUsername(user.getUsername()) != null) return false;
        user.setStatus(1);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userMapper.insert(user) > 0;
    }

    @Override
    public boolean add(User user) {
        if (userMapper.findByUsername(user.getUsername()) != null) return false;
        if (user.getStatus() == null) user.setStatus(1);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userMapper.insert(user) > 0;
    }

    @Override
    public boolean update(User user) {
        return userMapper.updateById(user) > 0;
    }

    @Override
    public boolean updatePassword(Integer id, String oldPassword, String newPassword) {
        User user = userMapper.selectById(id);
        if (user == null || !passwordEncoder.matches(oldPassword, user.getPassword())) return false;
        return userMapper.updatePassword(id, passwordEncoder.encode(newPassword)) > 0;
    }

    @Override
    public boolean resetPassword(Integer id, String newPassword) {
        return userMapper.updatePassword(id, passwordEncoder.encode(newPassword)) > 0;
    }

    @Override
    public boolean updateStatus(Integer id, Integer status) {
        return userMapper.updateStatus(id, status) > 0;
    }

    @Override
    public boolean deleteById(Integer id) {
        return userMapper.deleteById(id) > 0;
    }

    @Override
    public PageResult<User> findPage(Integer page, Integer pageSize, String keyword, Integer status) {
        HashMap<String, Object> params = new HashMap<>();
        params.put("offset", (page - 1) * pageSize);
        params.put("pageSize", pageSize);
        params.put("keyword", keyword);
        params.put("status", status);
        List<User> rows = userMapper.findPage(params);
        Long total = userMapper.countPage(params);
        return new PageResult<>(total, rows);
    }
}
