package com.camp.service.impl;

import com.camp.entity.Notice;
import com.camp.mapper.NoticeMapper;
import com.camp.service.NoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NoticeServiceImpl implements NoticeService {

    @Autowired
    private NoticeMapper noticeMapper;

    @Override
    public List<Notice> findList(String type) {
        return noticeMapper.findList(type);
    }

    @Override
    public Notice findById(Integer id) {
        return noticeMapper.findById(id);
    }

    @Override
    public boolean add(Notice notice) {
        if (notice.getType() == null || notice.getType().isEmpty()) notice.setType("公告");
        return noticeMapper.insert(notice) > 0;
    }

    @Override
    public boolean update(Notice notice) {
        return noticeMapper.updateById(notice) > 0;
    }

    @Override
    public boolean delete(Integer id) {
        return noticeMapper.deleteById(id) > 0;
    }
}
