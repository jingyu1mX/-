package com.camp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.camp.entity.User;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

public interface UserMapper extends BaseMapper<User> {
    User findByUsername(@Param("username") String username);
    User findById(@Param("id") Integer id);
    List<User> findPage(Map<String, Object> params);
    Long countPage(Map<String, Object> params);
    int updatePassword(@Param("id") Integer id, @Param("password") String password);
    int updateStatus(@Param("id") Integer id, @Param("status") Integer status);
}
