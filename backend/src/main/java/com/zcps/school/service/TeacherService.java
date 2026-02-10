package com.zcps.school.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zcps.school.common.PageResult;
import com.zcps.school.entity.Teacher;

public interface TeacherService extends IService<Teacher> {
    
    PageResult<Teacher> getPage(Integer pageNum, Integer pageSize, String name, String subject, Integer status);
    
    void saveTeacher(Teacher teacher);
    
    /**
     * 删除教师（同时删除关联的用户账号）
     */
    void deleteTeacher(Long id);
}
