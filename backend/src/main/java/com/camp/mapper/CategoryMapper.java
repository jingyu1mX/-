package com.camp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.camp.entity.Category;
import java.util.List;

public interface CategoryMapper extends BaseMapper<Category> {
    List<Category> findAll();
}
