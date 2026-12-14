package com.camp.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.camp.entity.Region;
import com.camp.mapper.RegionMapper;
import com.camp.service.RegionService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class RegionServiceImpl extends ServiceImpl<RegionMapper, Region> implements RegionService {

    @Override
    public List<Region> tree() {
        List<Region> all = list(new LambdaQueryWrapper<Region>().orderByAsc(Region::getSort));
        Map<Integer, List<Region>> grouped = all.stream()
            .collect(Collectors.groupingBy(r -> r.getParentId() == null ? 0 : r.getParentId()));
        // 扁平返回即可，前端处理层级
        return all;
    }
}
