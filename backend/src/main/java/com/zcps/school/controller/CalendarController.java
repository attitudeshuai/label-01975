package com.zcps.school.controller;

import com.zcps.school.common.PageResult;
import com.zcps.school.common.Result;
import com.zcps.school.entity.SchoolCalendar;
import com.zcps.school.service.SchoolCalendarService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 校历控制器
 */
@RestController
@RequestMapping("/api/calendar")
public class CalendarController {

    @Autowired
    private SchoolCalendarService calendarService;

    @GetMapping("/list")
    public Result<PageResult<SchoolCalendar>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String semester,
            @RequestParam(required = false) Integer eventType) {
        return Result.success(calendarService.getPage(pageNum, pageSize, semester, eventType));
    }
    
    @GetMapping("/semester")
    public Result<List<SchoolCalendar>> getBySemester(@RequestParam(required = false) String semester) {
        return Result.success(calendarService.getBySemester(semester));
    }

    @GetMapping("/{id}")
    public Result<SchoolCalendar> getById(@PathVariable Long id) {
        return Result.success(calendarService.getById(id));
    }

    @PostMapping
    public Result<?> save(@RequestBody SchoolCalendar calendar) {
        calendarService.save(calendar);
        return Result.success("新增成功");
    }

    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @RequestBody SchoolCalendar calendar) {
        calendar.setId(id);
        calendarService.updateById(calendar);
        return Result.success("修改成功");
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        calendarService.removeById(id);
        return Result.success("删除成功");
    }
}
