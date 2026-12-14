package com.camp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.camp.entity.Banner;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface BannerMapper extends BaseMapper<Banner> {
    List<Banner> findList(@Param("status") Integer status);
    Banner findById(@Param("id") Integer id);
}
