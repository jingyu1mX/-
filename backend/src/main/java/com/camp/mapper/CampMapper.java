package com.camp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.camp.entity.Camp;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

public interface CampMapper extends BaseMapper<Camp> {
    /** 详情查询（JOIN 分类名） */
    Camp findById(@Param("id") Integer id);
    /** 自增浏览数 */
    int incrementViews(@Param("id") Integer id);
    /** 自定义分页（支持筛选 region/category/keyword） */
    List<Camp> findList(Map<String, Object> params);
    Long countList(Map<String, Object> params);
    /** 热榜 */
    List<Camp> findHot(@Param("limit") int limit);
    /** 所有营地（下拉/选择器用） */
    List<Camp> findAll();
    /** 所有地区名去重 */
    List<String> findAllRegions();
    /** 上下架状态 */
    int updateStatus(@Param("id") Integer id, @Param("status") Integer status);
    int incFavoriteCount(@Param("id") Integer id, @Param("delta") int delta);
    int incCommentCount(@Param("id") Integer id, @Param("delta") int delta);
}
