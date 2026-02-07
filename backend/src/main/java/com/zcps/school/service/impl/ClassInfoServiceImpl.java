package com.zcps.school.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zcps.school.common.PageResult;
import com.zcps.school.entity.ClassInfo;
import com.zcps.school.entity.Student;
import com.zcps.school.mapper.ClassInfoMapper;
import com.zcps.school.mapper.StudentMapper;
import com.zcps.school.service.ClassInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ClassInfoServiceImpl extends ServiceImpl<ClassInfoMapper, ClassInfo> implements ClassInfoService {

    @Autowired
    private StudentMapper studentMapper;

    @Override
    public PageResult<ClassInfo> getPage(Integer pageNum, Integer pageSize, Integer grade, String className) {
        Page<ClassInfo> page = new Page<>(pageNum, pageSize);
        IPage<ClassInfo> result = baseMapper.selectClassPage(page, grade, className);
        return PageResult.of(result.getTotal(), result.getRecords());
    }

    @Override
    public List<ClassInfo> getAllClasses() {
        return baseMapper.selectAllWithTeacher();
    }

    @Override
    public void updateStudentCount(Long classId) {
        Long count = studentMapper.selectCount(new LambdaQueryWrapper<Student>()
                .eq(Student::getClassId, classId)
                .eq(Student::getStatus, 0));
        ClassInfo classInfo = new ClassInfo();
        classInfo.setId(classId);
        classInfo.setStudentCount(count.intValue());
        this.updateById(classInfo);
    }
}
