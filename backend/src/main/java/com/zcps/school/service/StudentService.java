package com.zcps.school.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zcps.school.common.PageResult;
import com.zcps.school.entity.Student;

import java.util.List;

public interface StudentService extends IService<Student> {
    
    PageResult<Student> getPage(Integer pageNum, Integer pageSize, String name, Long classId, Integer status);
    
    List<Student> getByClassId(Long classId);
    
    void saveStudent(Student student);
}
