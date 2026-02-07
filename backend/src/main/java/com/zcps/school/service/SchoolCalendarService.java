package com.zcps.school.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zcps.school.entity.SchoolCalendar;

import java.util.List;

public interface SchoolCalendarService extends IService<SchoolCalendar> {
    
    List<SchoolCalendar> getBySemester(String semester);
}
