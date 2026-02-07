package com.zcps.school.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zcps.school.common.PageResult;
import com.zcps.school.entity.Teacher;
import com.zcps.school.mapper.TeacherMapper;
import com.zcps.school.service.TeacherService;
import org.springframework.stereotype.Service;

@Service
public class TeacherServiceImpl extends ServiceImpl<TeacherMapper, Teacher> implements TeacherService {

    @Override
    public PageResult<Teacher> getPage(Integer pageNum, Integer pageSize, String name, String subject, Integer status) {
        Page<Teacher> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Teacher> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StrUtil.isNotBlank(name), Teacher::getName, name)
               .like(StrUtil.isNotBlank(subject), Teacher::getSubject, subject)
               .eq(status != null, Teacher::getStatus, status)
               .orderByDesc(Teacher::getCreateTime);
        Page<Teacher> result = this.page(page, wrapper);
        return PageResult.of(result.getTotal(), result.getRecords());
    }

    @Override
    public void saveTeacher(Teacher teacher) {
        if (teacher.getId() == null) {
            Long count = this.count();
            teacher.setTeacherNo(String.format("TCH%04d", count + 1));
        }
        this.saveOrUpdate(teacher);
    }
}
