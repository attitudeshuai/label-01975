package com.zcps.school.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zcps.school.common.PageResult;
import com.zcps.school.entity.Notice;
import com.zcps.school.mapper.NoticeMapper;
import com.zcps.school.service.NoticeService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class NoticeServiceImpl extends ServiceImpl<NoticeMapper, Notice> implements NoticeService {

    @Override
    public PageResult<Notice> getPage(Integer pageNum, Integer pageSize, String title, Integer type, Integer status) {
        Page<Notice> page = new Page<>(pageNum, pageSize);
        IPage<Notice> result = baseMapper.selectNoticePage(page, title, type, status);
        return PageResult.of(result.getTotal(), result.getRecords());
    }

    @Override
    public void publish(Long id) {
        Notice notice = new Notice();
        notice.setId(id);
        notice.setStatus(1);
        notice.setPublishTime(LocalDateTime.now());
        this.updateById(notice);
    }
}
