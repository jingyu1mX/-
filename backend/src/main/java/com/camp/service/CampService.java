package com.camp.service;

import com.camp.common.PageResult;
import com.camp.entity.Camp;
import java.util.List;

public interface CampService {
    Camp findById(Integer id);
    PageResult<Camp> findList(Integer page, Integer pageSize, String keyword, String region, Integer categoryId);
    List<Camp> findHot(Integer limit);
    List<String> findAllRegions();
    List<Camp> findAll();
    boolean add(Camp camp);
    boolean update(Camp camp);
    boolean delete(Integer id);
    boolean updateStatus(Integer id, Integer status);
}
