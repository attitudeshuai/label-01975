package com.zcps.school.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zcps.school.common.PageResult;
import com.zcps.school.entity.SchoolCalendar;

import java.util.List;

public interface SchoolCalendarService extends IService<SchoolCalendar> {
    
    PageResult<SchoolCalendar> getPage(Integer pageNum, Integer pageSize, String semester, Integer eventType);
    
    List<SchoolCalendar> getBySemester(String semester);
}
