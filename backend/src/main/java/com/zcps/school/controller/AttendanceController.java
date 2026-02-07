package com.zcps.school.controller;

import com.zcps.school.common.PageResult;
import com.zcps.school.common.Result;
import com.zcps.school.entity.Attendance;
import com.zcps.school.service.AttendanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 考勤管理控制器
 */
@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {

    @Autowired
    private AttendanceService attendanceService;

    /**
     * 分页查询
     */
    @GetMapping("/list")
    public Result<PageResult<Attendance>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long classId,
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        return Result.success(attendanceService.getPage(pageNum, pageSize, classId, studentId, startDate, endDate));
    }

    /**
     * 录入考勤
     */
    @PostMapping
    public Result<?> save(@RequestBody Attendance attendance) {
        attendanceService.save(attendance);
        return Result.success("录入成功");
    }

    /**
     * 批量录入考勤
     */
    @PostMapping("/batch")
    public Result<?> saveBatch(@RequestBody List<Attendance> attendances) {
        attendanceService.saveBatch(attendances);
        return Result.success("批量录入成功");
    }

    /**
     * 考勤统计
     */
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getStatistics(
            @RequestParam(required = false) Long classId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        return Result.success(attendanceService.getStatistics(classId, startDate, endDate));
    }
}
