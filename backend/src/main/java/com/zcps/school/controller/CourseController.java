package com.zcps.school.controller;

import com.zcps.school.common.PageResult;
import com.zcps.school.common.Result;
import com.zcps.school.entity.Course;
import com.zcps.school.service.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 课程管理控制器
 */
@RestController
@RequestMapping("/api/course")
public class CourseController {

    @Autowired
    private CourseService courseService;

    /**
     * 分页查询
     */
    @GetMapping("/list")
    public Result<PageResult<Course>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String courseName,
            @RequestParam(required = false) Integer courseType) {
        return Result.success(courseService.getPage(pageNum, pageSize, courseName, courseType));
    }

    /**
     * 获取课程详情
     */
    @GetMapping("/{id}")
    public Result<Course> getById(@PathVariable Long id) {
        return Result.success(courseService.getById(id));
    }

    /**
     * 新增课程
     */
    @PostMapping
    public Result<?> save(@RequestBody Course course) {
        courseService.save(course);
        return Result.success("新增成功");
    }

    /**
     * 修改课程
     */
    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @RequestBody Course course) {
        course.setId(id);
        courseService.updateById(course);
        return Result.success("修改成功");
    }

    /**
     * 删除课程
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        courseService.removeById(id);
        return Result.success("删除成功");
    }

    /**
     * 获取所有课程（下拉）
     */
    @GetMapping("/all")
    public Result<List<Course>> getAll() {
        return Result.success(courseService.list());
    }
}
