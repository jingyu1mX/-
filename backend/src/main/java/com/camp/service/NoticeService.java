package com.camp.service;

import com.camp.entity.Notice;
import java.util.List;

public interface NoticeService {
    List<Notice> findList(String type);
    Notice findById(Integer id);
    boolean add(Notice notice);
    boolean update(Notice notice);
    boolean delete(Integer id);
}
