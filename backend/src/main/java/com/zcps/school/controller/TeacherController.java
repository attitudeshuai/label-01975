package com.zcps.school.controller;

import com.zcps.school.common.PageResult;
import com.zcps.school.common.Result;
import com.zcps.school.entity.Teacher;
import com.zcps.school.service.TeacherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 教师管理控制器
 */
@RestController
@RequestMapping("/api/teacher")
public class TeacherController {

    @Autowired
    private TeacherService teacherService;

    /**
     * 分页查询
     */
    @GetMapping("/list")
    public Result<PageResult<Teacher>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String subject,
            @RequestParam(required = false) Integer status) {
        return Result.success(teacherService.getPage(pageNum, pageSize, name, subject, status));
    }

    /**
     * 获取教师详情
     */
    @GetMapping("/{id}")
    public Result<Teacher> getById(@PathVariable Long id) {
        return Result.success(teacherService.getById(id));
    }

    /**
     * 新增教师
     */
    @PostMapping
    public Result<?> save(@RequestBody Teacher teacher) {
        teacher.setStatus(0); // 默认在职
        teacherService.saveTeacher(teacher);
        return Result.success("新增成功");
    }

    /**
     * 修改教师
     */
    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @RequestBody Teacher teacher) {
        teacher.setId(id);
        teacherService.saveTeacher(teacher);
        return Result.success("修改成功");
    }

    /**
     * 删除教师
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        teacherService.deleteTeacher(id);
        return Result.success("删除成功");
    }

    /**
     * 获取所有教师（下拉）
     */
    @GetMapping("/all")
    public Result<List<Teacher>> getAll() {
        return Result.success(teacherService.list());
    }
}
