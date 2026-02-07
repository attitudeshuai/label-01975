package com.zcps.school.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zcps.school.common.PageResult;
import com.zcps.school.entity.Student;
import com.zcps.school.entity.User;
import com.zcps.school.mapper.StudentMapper;
import com.zcps.school.mapper.UserMapper;
import com.zcps.school.service.ClassInfoService;
import com.zcps.school.service.StudentService;
import com.zcps.school.util.PasswordUtil;
import cn.hutool.core.util.StrUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StudentServiceImpl extends ServiceImpl<StudentMapper, Student> implements StudentService {

    @Autowired
    private ClassInfoService classInfoService;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private PasswordUtil passwordUtil;

    @Override
    public PageResult<Student> getPage(Integer pageNum, Integer pageSize, String name, Long classId, Integer status) {
        Page<Student> page = new Page<>(pageNum, pageSize);
        IPage<Student> result = baseMapper.selectStudentPage(page, name, classId, status);
        return PageResult.of(result.getTotal(), result.getRecords());
    }

    @Override
    public List<Student> getByClassId(Long classId) {
        return baseMapper.selectByClassId(classId);
    }

    @Override
    @Transactional
    public void saveStudent(Student student) {
        boolean isNew = student.getId() == null;
        
        // 生成学号（新增时）
        if (isNew && StrUtil.isBlank(student.getStudentNo())) {
            Long count = this.count();
            student.setStudentNo(String.format("STU%06d", count + 1));
        }
        
        // 新增学生时，自动创建用户账号
        if (isNew) {
            // 1. 创建学生用户账号（学号作为用户名，密码123456）
            User studentUser = createUserIfNotExists(
                student.getStudentNo(), 
                student.getName(), 
                null,
                "STUDENT"
            );
            student.setUserId(studentUser.getId());
            
            // 2. 创建家长用户账号（手机号作为用户名，密码123456）
            if (StrUtil.isNotBlank(student.getParentPhone())) {
                createUserIfNotExists(
                    student.getParentPhone(),
                    student.getParentName(),
                    student.getParentPhone(),
                    "PARENT"
                );
            }
        }
        
        this.saveOrUpdate(student);
        
        // 更新班级学生数量
        if (student.getClassId() != null) {
            classInfoService.updateStudentCount(student.getClassId());
        }
    }
    
    /**
     * 创建用户账号（如果不存在）
     * @param username 用户名
     * @param realName 真实姓名
     * @param phone 手机号
     * @param role 角色
     * @return 用户对象
     */
    private User createUserIfNotExists(String username, String realName, String phone, String role) {
        // 检查用户是否已存在
        User existUser = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username)
                .last("LIMIT 1"));
        
        if (existUser != null) {
            return existUser;
        }
        
        // 创建新用户，密码默认123456
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordUtil.encode("123456"));
        user.setRealName(realName);
        user.setPhone(phone);
        user.setRole(role);
        user.setStatus(1);
        userMapper.insert(user);
        
        return user;
    }
}
