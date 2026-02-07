package com.zcps.school.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zcps.school.common.Result;
import com.zcps.school.entity.Student;
import com.zcps.school.entity.User;
import com.zcps.school.service.StudentService;
import com.zcps.school.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 家长端控制器
 */
@RestController
@RequestMapping("/api/parent")
public class ParentController {

    @Autowired
    private UserService userService;
    
    @Autowired
    private StudentService studentService;

    /**
     * 获取家长关联的学生信息
     */
    @GetMapping("/student")
    public Result<Student> getStudent(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        User user = userService.getById(userId);
        
        // 根据家长手机号匹配学生
        if (user != null && user.getPhone() != null) {
            Student student = studentService.getOne(new LambdaQueryWrapper<Student>()
                    .eq(Student::getParentPhone, user.getPhone())
                    .last("LIMIT 1"));
            return Result.success(student);
        }
        return Result.success(null);
    }
}
