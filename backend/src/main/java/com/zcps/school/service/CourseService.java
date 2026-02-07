package com.zcps.school.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zcps.school.common.PageResult;
import com.zcps.school.entity.Course;

public interface CourseService extends IService<Course> {
    
    PageResult<Course> getPage(Integer pageNum, Integer pageSize, String courseName, Integer courseType);
}
