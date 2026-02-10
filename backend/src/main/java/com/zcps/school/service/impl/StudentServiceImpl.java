package com.zcps.school.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zcps.school.common.PageResult;
import com.zcps.school.entity.ClassInfo;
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

import java.time.LocalDate;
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
        
        // 生成学号（新增时）- 格式：入学年份(4位) + 年级代码(2位) + 班级号(2位) + 学生序号(2位)
        // 例如：2024010101 表示2024年入学，1年级1班的第1位学生
        if (isNew && StrUtil.isBlank(student.getStudentNo())) {
            student.setStudentNo(generateStudentNo(student));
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
     * 生成学号
     * 格式：入学年份(4位) + 年级代码(2位) + 班级号(2位) + 学生序号(2位)
     * 例如：2024010101 表示2024年入学，1年级1班的第1位学生
     */
    private String generateStudentNo(Student student) {
        // 获取入学年份，如果没有设置入学日期，则使用当前年份
        int enrollYear;
        if (student.getEnrollDate() != null) {
            enrollYear = student.getEnrollDate().getYear();
        } else {
            enrollYear = LocalDate.now().getYear();
        }
        
        // 获取班级信息
        ClassInfo classInfo = classInfoService.getById(student.getClassId());
        int grade = classInfo != null ? classInfo.getGrade() : 1;
        int classNo = classInfo != null ? classInfo.getClassNo() : 1;
        
        // 查询该班级已有学生数量，作为序号基础
        Long countInClass = this.count(new LambdaQueryWrapper<Student>()
                .eq(Student::getClassId, student.getClassId()));
        int studentSeq = countInClass.intValue() + 1;
        
        // 生成学号：年份(4位) + 年级(2位) + 班级(2位) + 序号(2位)
        return String.format("%d%02d%02d%02d", enrollYear, grade, classNo, studentSeq);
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
    
    @Override
    @Transactional
    public void deleteStudent(Long id) {
        // 1. 获取学生信息
        Student student = this.getById(id);
        if (student == null) {
            return;
        }
        
        Long classId = student.getClassId();
        Long userId = student.getUserId();
        String parentPhone = student.getParentPhone();
        String studentNo = student.getStudentNo();
        
        // 2. 删除学生记录
        this.removeById(id);
        
        // 3. 删除关联的学生用户账号
        // 优先通过userId删除，如果没有userId则通过学号删除
        if (userId != null) {
            userMapper.deleteById(userId);
        } else if (StrUtil.isNotBlank(studentNo)) {
            userMapper.delete(new LambdaQueryWrapper<User>()
                    .eq(User::getUsername, studentNo));
        }
        
        // 4. 删除家长账号（如果没有其他孩子关联同一手机号）
        if (StrUtil.isNotBlank(parentPhone)) {
            // 检查是否还有其他学生使用同一家长手机号
            Long otherChildrenCount = this.count(new LambdaQueryWrapper<Student>()
                    .eq(Student::getParentPhone, parentPhone));
            if (otherChildrenCount == 0) {
                // 没有其他孩子了，删除家长账号
                userMapper.delete(new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, parentPhone));
            }
        }
        
        // 5. 更新班级学生人数
        if (classId != null) {
            classInfoService.updateStudentCount(classId);
        }
    }
}
