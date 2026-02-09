package com.zcps.school.controller;

import com.zcps.school.common.Result;
import com.zcps.school.entity.Student;
import com.zcps.school.entity.User;
import com.zcps.school.mapper.StudentMapper;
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
    private StudentMapper studentMapper;

    /**
     * 获取家长关联的学生信息（包含班级和班主任）
     */
    @GetMapping("/student")
    public Result<Student> getStudent(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        User user = userService.getById(userId);
        
        // 根据家长手机号匹配学生（查询详细信息）
        if (user != null && user.getPhone() != null) {
            Student student = studentMapper.selectStudentByParentPhone(user.getPhone());
            return Result.success(student);
        }
        return Result.success(null);
    }
}
