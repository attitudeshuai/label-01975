package com.zcps.school.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zcps.school.common.PageResult;
import com.zcps.school.entity.Notice;

public interface NoticeService extends IService<Notice> {
    
    PageResult<Notice> getPage(Integer pageNum, Integer pageSize, String title, Integer type, Integer status);
    
    void publish(Long id);
}
