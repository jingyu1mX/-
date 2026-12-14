package com.camp.service;

import com.camp.entity.Banner;
import java.util.List;

public interface BannerService {
    List<Banner> findList(Integer status);
    Banner findById(Integer id);
    boolean add(Banner banner);
    boolean update(Banner banner);
    boolean delete(Integer id);
}
