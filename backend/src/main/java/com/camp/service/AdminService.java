package com.camp.service;

import com.camp.entity.Admin;

public interface AdminService {
    Admin login(String username, String password);
}
