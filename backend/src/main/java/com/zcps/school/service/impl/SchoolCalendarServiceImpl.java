package com.zcps.school.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zcps.school.entity.SchoolCalendar;
import com.zcps.school.mapper.SchoolCalendarMapper;
import com.zcps.school.service.SchoolCalendarService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SchoolCalendarServiceImpl extends ServiceImpl<SchoolCalendarMapper, SchoolCalendar> implements SchoolCalendarService {

    @Override
    public List<SchoolCalendar> getBySemester(String semester) {
        return baseMapper.selectBySemester(semester);
    }
}
