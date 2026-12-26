package com.phms.service;

import java.util.List;

import com.phms.pojo.Notice;

public interface NoticeService {
    void update(Notice notice);

    void add(Notice notice);

    void deleteById(Long id);

    Object getAllByLimit(Notice notice);

    Notice getById(Long id);
    List<Notice> getLatestNotices(int limit);
    void view(Long id);
}
