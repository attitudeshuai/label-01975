package com.zcps.school.controller;

import com.zcps.school.common.PageResult;
import com.zcps.school.common.Result;
import com.zcps.school.entity.Activity;
import com.zcps.school.service.ActivityService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 校园活动控制器
 */
@RestController
@RequestMapping("/api/activity")
public class ActivityController {

    @Autowired
    private ActivityService activityService;

    @GetMapping("/list")
    public Result<PageResult<Activity>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Integer activityType,
            @RequestParam(required = false) Integer status) {
        return Result.success(activityService.getPage(pageNum, pageSize, title, activityType, status));
    }

    @GetMapping("/{id}")
    public Result<Activity> getById(@PathVariable Long id) {
        return Result.success(activityService.getById(id));
    }

    @PostMapping
    public Result<?> save(@RequestBody Activity activity, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        activity.setPublisherId(userId);
        // 如果前端传入了status=1，则为发布状态；否则为草稿
        if (activity.getStatus() == null || activity.getStatus() != 1) {
            activity.setStatus(0);
        }
        activityService.save(activity);
        return Result.success(activity.getStatus() == 1 ? "发布成功" : "保存成功");
    }

    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @RequestBody Activity activity) {
        activity.setId(id);
        activityService.updateById(activity);
        return Result.success("修改成功");
    }

    @PutMapping("/{id}/publish")
    public Result<?> publish(@PathVariable Long id) {
        Activity activity = activityService.getById(id);
        activity.setStatus(1);
        activityService.updateById(activity);
        return Result.success("发布成功");
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        activityService.removeById(id);
        return Result.success("删除成功");
    }
}
