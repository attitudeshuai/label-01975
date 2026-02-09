package com.zcps.school.controller;

import com.zcps.school.common.PageResult;
import com.zcps.school.common.Result;
import com.zcps.school.entity.Notice;
import com.zcps.school.service.NoticeService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 公告管理控制器
 */
@RestController
@RequestMapping("/api/notice")
public class NoticeController {

    @Autowired
    private NoticeService noticeService;

    /**
     * 分页查询
     */
    @GetMapping("/list")
    public Result<PageResult<Notice>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Integer type,
            @RequestParam(required = false) Integer status) {
        return Result.success(noticeService.getPage(pageNum, pageSize, title, type, status));
    }

    /**
     * 获取公告详情
     */
    @GetMapping("/{id}")
    public Result<Notice> getById(@PathVariable Long id) {
        return Result.success(noticeService.getById(id));
    }

    /**
     * 新增公告
     */
    @PostMapping
    public Result<?> save(@RequestBody Notice notice, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        notice.setPublisherId(userId);
        // 如果前端传入了status=1，则为发布状态；否则为草稿
        if (notice.getStatus() == null || notice.getStatus() != 1) {
            notice.setStatus(0); // 默认草稿
        } else {
            notice.setPublishTime(java.time.LocalDateTime.now()); // 发布时设置发布时间
        }
        noticeService.save(notice);
        return Result.success(notice.getStatus() == 1 ? "发布成功" : "保存成功");
    }

    /**
     * 修改公告
     */
    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @RequestBody Notice notice) {
        notice.setId(id);
        noticeService.updateById(notice);
        return Result.success("修改成功");
    }

    /**
     * 删除公告
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        noticeService.removeById(id);
        return Result.success("删除成功");
    }

    /**
     * 发布公告
     */
    @PutMapping("/{id}/publish")
    public Result<?> publish(@PathVariable Long id) {
        noticeService.publish(id);
        return Result.success("发布成功");
    }
}
