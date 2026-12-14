package com.camp.service.impl;

import com.camp.common.PageResult;
import com.camp.entity.Camp;
import com.camp.mapper.CampMapper;
import com.camp.service.CampService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;

@Service
public class CampServiceImpl implements CampService {

    @Autowired
    private CampMapper campMapper;

    @Override
    public Camp findById(Integer id) {
        campMapper.incrementViews(id);
        return campMapper.findById(id);
    }

    @Override
    public PageResult<Camp> findList(Integer page, Integer pageSize, String keyword, String region, Integer categoryId) {
        HashMap<String, Object> params = new HashMap<>();
        params.put("offset", (page - 1) * pageSize);
        params.put("pageSize", pageSize);
        params.put("keyword", keyword);
        params.put("region", region);
        params.put("categoryId", categoryId);
        List<Camp> rows = campMapper.findList(params);
        Long total = campMapper.countList(params);
        return new PageResult<>(total, rows);
    }

    @Override
    public List<Camp> findHot(Integer limit) {
        return campMapper.findHot(limit);
    }

    @Override
    public List<String> findAllRegions() {
        return campMapper.findAllRegions();
    }

    @Override
    public List<Camp> findAll() {
        return campMapper.findAll();
    }

    @Override
    public boolean add(Camp camp) {
        if (camp.getStatus() == null) camp.setStatus(1);
        return campMapper.insert(camp) > 0;
    }

    @Override
    public boolean update(Camp camp) {
        return campMapper.updateById(camp) > 0;
    }

    @Override
    public boolean delete(Integer id) {
        return campMapper.deleteById(id) > 0;
    }

    @Override
    public boolean updateStatus(Integer id, Integer status) {
        return campMapper.updateStatus(id, status) > 0;
    }
}
