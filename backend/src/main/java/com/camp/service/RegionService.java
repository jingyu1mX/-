package com.camp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.camp.entity.Region;
import java.util.List;

public interface RegionService extends IService<Region> {
    /** 树形结构 */
    List<Region> tree();
}
