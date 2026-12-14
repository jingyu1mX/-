package com.camp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.camp.entity.Notice;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface NoticeMapper extends BaseMapper<Notice> {
    List<Notice> findList(@Param("type") String type);
    Notice findById(@Param("id") Integer id);
}
