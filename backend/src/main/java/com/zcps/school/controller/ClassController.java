package com.zcps.school.controller;

import com.zcps.school.common.PageResult;
import com.zcps.school.common.Result;
import com.zcps.school.entity.ClassInfo;
import com.zcps.school.service.ClassInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 班级管理控制器
 */
@RestController
@RequestMapping("/api/class")
public class ClassController {

    @Autowired
    private ClassInfoService classInfoService;

    /**
     * 分页查询
     */
    @GetMapping("/list")
    public Result<PageResult<ClassInfo>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer grade,
            @RequestParam(required = false) String className) {
        return Result.success(classInfoService.getPage(pageNum, pageSize, grade, className));
    }

    /**
     * 获取班级详情
     */
    @GetMapping("/{id}")
    public Result<ClassInfo> getById(@PathVariable Long id) {
        return Result.success(classInfoService.getById(id));
    }

    /**
     * 新增班级
     */
    @PostMapping
    public Result<?> save(@RequestBody ClassInfo classInfo) {
        classInfo.setStudentCount(0);
        classInfoService.save(classInfo);
        return Result.success("新增成功");
    }

    /**
     * 修改班级
     */
    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @RequestBody ClassInfo classInfo) {
        classInfo.setId(id);
        classInfoService.updateById(classInfo);
        return Result.success("修改成功");
    }

    /**
     * 删除班级
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        classInfoService.removeById(id);
        return Result.success("删除成功");
    }

    /**
     * 获取所有班级（下拉）
     */
    @GetMapping("/all")
    public Result<List<ClassInfo>> getAll() {
        return Result.success(classInfoService.getAllClasses());
    }
}
