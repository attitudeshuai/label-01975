package com.zcps.school.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zcps.school.common.PageResult;
import com.zcps.school.entity.SchoolCalendar;
import com.zcps.school.mapper.SchoolCalendarMapper;
import com.zcps.school.service.SchoolCalendarService;
import cn.hutool.core.util.StrUtil;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SchoolCalendarServiceImpl extends ServiceImpl<SchoolCalendarMapper, SchoolCalendar> implements SchoolCalendarService {

    @Override
    public PageResult<SchoolCalendar> getPage(Integer pageNum, Integer pageSize, String semester, Integer eventType) {
        Page<SchoolCalendar> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SchoolCalendar> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StrUtil.isNotBlank(semester), SchoolCalendar::getSemester, semester)
               .eq(eventType != null, SchoolCalendar::getEventType, eventType)
               .orderByAsc(SchoolCalendar::getEventDate);
        Page<SchoolCalendar> result = this.page(page, wrapper);
        return PageResult.of(result.getTotal(), result.getRecords());
    }

    @Override
    public List<SchoolCalendar> getBySemester(String semester) {
        return baseMapper.selectBySemester(semester);
    }
}
