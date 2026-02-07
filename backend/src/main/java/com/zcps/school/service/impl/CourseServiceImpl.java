package com.zcps.school.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zcps.school.common.PageResult;
import com.zcps.school.entity.Course;
import com.zcps.school.mapper.CourseMapper;
import com.zcps.school.service.CourseService;
import org.springframework.stereotype.Service;

@Service
public class CourseServiceImpl extends ServiceImpl<CourseMapper, Course> implements CourseService {

    @Override
    public PageResult<Course> getPage(Integer pageNum, Integer pageSize, String courseName, Integer courseType) {
        Page<Course> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Course> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StrUtil.isNotBlank(courseName), Course::getCourseName, courseName)
               .eq(courseType != null, Course::getCourseType, courseType)
               .orderByDesc(Course::getCreateTime);
        Page<Course> result = this.page(page, wrapper);
        return PageResult.of(result.getTotal(), result.getRecords());
    }
}
