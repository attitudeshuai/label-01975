package com.zcps.school.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zcps.school.entity.CourseSchedule;
import com.zcps.school.mapper.CourseScheduleMapper;
import com.zcps.school.service.CourseScheduleService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CourseScheduleServiceImpl extends ServiceImpl<CourseScheduleMapper, CourseSchedule> implements CourseScheduleService {

    @Override
    public List<CourseSchedule> getByClassId(Long classId, String semester) {
        return baseMapper.selectByClassId(classId, semester);
    }
}
