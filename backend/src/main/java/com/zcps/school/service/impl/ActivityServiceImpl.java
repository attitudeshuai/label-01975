package com.zcps.school.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zcps.school.common.PageResult;
import com.zcps.school.entity.Activity;
import com.zcps.school.mapper.ActivityMapper;
import com.zcps.school.service.ActivityService;
import org.springframework.stereotype.Service;

@Service
public class ActivityServiceImpl extends ServiceImpl<ActivityMapper, Activity> implements ActivityService {

    @Override
    public PageResult<Activity> getPage(Integer pageNum, Integer pageSize, String title, Integer activityType, Integer status) {
        Page<Activity> page = new Page<>(pageNum, pageSize);
        IPage<Activity> result = baseMapper.selectActivityPage(page, title, activityType, status);
        return PageResult.of(result.getTotal(), result.getRecords());
    }
}
