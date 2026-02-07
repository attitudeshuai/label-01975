package com.zcps.school.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zcps.school.common.PageResult;
import com.zcps.school.entity.ClassInfo;

import java.util.List;

public interface ClassInfoService extends IService<ClassInfo> {
    
    PageResult<ClassInfo> getPage(Integer pageNum, Integer pageSize, Integer grade, String className);
    
    List<ClassInfo> getAllClasses();
    
    void updateStudentCount(Long classId);
}
