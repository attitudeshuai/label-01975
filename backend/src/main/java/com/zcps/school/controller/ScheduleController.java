package com.zcps.school.controller;

import com.zcps.school.common.Result;
import com.zcps.school.entity.CourseSchedule;
import com.zcps.school.service.CourseScheduleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 课表管理控制器
 */
@RestController
@RequestMapping("/api/schedule")
public class ScheduleController {

    @Autowired
    private CourseScheduleService courseScheduleService;

    /**
     * 获取班级课表
     */
    @GetMapping("/class/{classId}")
    public Result<List<CourseSchedule>> getByClassId(
            @PathVariable Long classId,
            @RequestParam(required = false) String semester) {
        return Result.success(courseScheduleService.getByClassId(classId, semester));
    }

    /**
     * 新增课程安排
     */
    @PostMapping
    public Result<?> save(@RequestBody CourseSchedule schedule) {
        courseScheduleService.save(schedule);
        return Result.success("新增成功");
    }

    /**
     * 修改课程安排
     */
    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @RequestBody CourseSchedule schedule) {
        schedule.setId(id);
        courseScheduleService.updateById(schedule);
        return Result.success("修改成功");
    }

    /**
     * 删除课程安排
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        courseScheduleService.removeById(id);
        return Result.success("删除成功");
    }
}
