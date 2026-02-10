package com.zcps.school.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zcps.school.common.PageResult;
import com.zcps.school.common.Result;
import com.zcps.school.entity.Student;
import com.zcps.school.entity.User;
import com.zcps.school.mapper.StudentMapper;
import com.zcps.school.service.StudentService;
import com.zcps.school.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 学生管理控制器
 */
@RestController
@RequestMapping("/api/student")
public class StudentController {

    @Autowired
    private StudentService studentService;
    
    @Autowired
    private StudentMapper studentMapper;
    
    @Autowired
    private UserService userService;

    @GetMapping("/list")
    public Result<PageResult<Student>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long classId,
            @RequestParam(required = false) Integer status) {
        return Result.success(studentService.getPage(pageNum, pageSize, name, classId, status));
    }

    @GetMapping("/{id}")
    public Result<Student> getById(@PathVariable Long id) {
        // 返回包含班级和班主任信息的学生详情
        return Result.success(studentMapper.selectStudentDetail(id));
    }

    @PostMapping
    public Result<?> save(@RequestBody Student student) {
        student.setStatus(0);
        studentService.saveStudent(student);
        return Result.success("新增成功");
    }

    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @RequestBody Student student) {
        student.setId(id);
        studentService.saveStudent(student);
        return Result.success("修改成功");
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        studentService.deleteStudent(id);
        return Result.success("删除成功");
    }

    @GetMapping("/class/{classId}")
    public Result<List<Student>> getByClassId(@PathVariable Long classId) {
        return Result.success(studentService.getByClassId(classId));
    }

    /**
     * 学生端 - 获取当前登录学生的信息（包含班级和班主任）
     */
    @GetMapping("/my-info")
    public Result<Student> getMyInfo(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        User user = userService.getById(userId);
        
        if (user != null) {
            // 通过用户名(学号)查找学生，获取包含班级和班主任信息的详情
            Student student = studentService.getOne(new LambdaQueryWrapper<Student>()
                    .eq(Student::getStudentNo, user.getUsername())
                    .last("LIMIT 1"));
            if (student != null) {
                // 获取详细信息
                return Result.success(studentMapper.selectStudentDetail(student.getId()));
            }
        }
        return Result.success(null);
    }
}
