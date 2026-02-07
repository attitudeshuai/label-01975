package com.zcps.school.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zcps.school.entity.CourseSchedule;

import java.util.List;

public interface CourseScheduleService extends IService<CourseSchedule> {
    
    List<CourseSchedule> getByClassId(Long classId, String semester);
}
