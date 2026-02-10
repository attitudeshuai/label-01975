package com.zcps.school.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zcps.school.common.PageResult;
import com.zcps.school.entity.Teacher;
import com.zcps.school.entity.User;
import com.zcps.school.mapper.TeacherMapper;
import com.zcps.school.mapper.UserMapper;
import com.zcps.school.service.TeacherService;
import com.zcps.school.util.PasswordUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TeacherServiceImpl extends ServiceImpl<TeacherMapper, Teacher> implements TeacherService {

    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private PasswordUtil passwordUtil;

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
    @Transactional
    public void saveTeacher(Teacher teacher) {
        boolean isNew = teacher.getId() == null;
        
        // 生成工号（新增时）- 格式：T + 3位数字序号，如 T001, T002
        if (isNew && StrUtil.isBlank(teacher.getTeacherNo())) {
            Long count = this.count();
            teacher.setTeacherNo(String.format("T%03d", count + 1));
        }
        
        this.saveOrUpdate(teacher);
        
        // 新增教师时，同时创建用户账号
        if (isNew) {
            createUserIfNotExists(
                teacher.getTeacherNo(),
                teacher.getName(),
                teacher.getPhone(),
                "TEACHER"
            );
        }
    }
    
    /**
     * 创建用户账号（如果不存在）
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
    
    @Override
    @Transactional
    public void deleteTeacher(Long id) {
        // 1. 获取教师信息
        Teacher teacher = this.getById(id);
        if (teacher == null) {
            return;
        }
        
        String teacherNo = teacher.getTeacherNo();
        Long userId = teacher.getUserId();
        
        // 2. 删除教师记录
        this.removeById(id);
        
        // 3. 删除关联的教师用户账号
        // 优先通过userId删除，如果没有userId则通过工号删除
        if (userId != null) {
            userMapper.deleteById(userId);
        } else if (StrUtil.isNotBlank(teacherNo)) {
            userMapper.delete(new LambdaQueryWrapper<User>()
                    .eq(User::getUsername, teacherNo));
        }
    }
}
