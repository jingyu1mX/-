package com.camp.service.impl;

import com.camp.entity.Banner;
import com.camp.mapper.BannerMapper;
import com.camp.service.BannerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BannerServiceImpl implements BannerService {

    @Autowired
    private BannerMapper bannerMapper;

    @Override
    public List<Banner> findList(Integer status) {
        return bannerMapper.findList(status);
    }

    @Override
    public Banner findById(Integer id) {
        return bannerMapper.findById(id);
    }

    @Override
    public boolean add(Banner banner) {
        if (banner.getStatus() == null) banner.setStatus(1);
        if (banner.getSort() == null) banner.setSort(0);
        return bannerMapper.insert(banner) > 0;
    }

    @Override
    public boolean update(Banner banner) {
        return bannerMapper.updateById(banner) > 0;
    }

    @Override
    public boolean delete(Integer id) {
        return bannerMapper.deleteById(id) > 0;
    }
}
