package com.zcps.school.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zcps.school.common.PageResult;
import com.zcps.school.entity.Activity;

public interface ActivityService extends IService<Activity> {
    
    PageResult<Activity> getPage(Integer pageNum, Integer pageSize, String title, Integer activityType, Integer status);
}
