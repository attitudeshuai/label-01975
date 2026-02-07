package com.zcps.school.controller;

import com.zcps.school.common.PageResult;
import com.zcps.school.common.Result;
import com.zcps.school.entity.Score;
import com.zcps.school.service.ScoreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 成绩管理控制器
 */
@RestController
@RequestMapping("/api/score")
public class ScoreController {

    @Autowired
    private ScoreService scoreService;

    /**
     * 分页查询
     */
    @GetMapping("/list")
    public Result<PageResult<Score>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) String semester) {
        return Result.success(scoreService.getPage(pageNum, pageSize, studentId, courseId, semester));
    }

    /**
     * 录入成绩
     */
    @PostMapping
    public Result<?> save(@RequestBody Score score) {
        scoreService.save(score);
        return Result.success("录入成功");
    }

    /**
     * 批量录入成绩
     */
    @PostMapping("/batch")
    public Result<?> saveBatch(@RequestBody List<Score> scores) {
        scoreService.saveBatch(scores);
        return Result.success("批量录入成功");
    }

    /**
     * 修改成绩
     */
    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @RequestBody Score score) {
        score.setId(id);
        scoreService.updateById(score);
        return Result.success("修改成功");
    }

    /**
     * 获取学生成绩
     */
    @GetMapping("/student/{studentId}")
    public Result<List<Score>> getByStudentId(@PathVariable Long studentId) {
        return Result.success(scoreService.getByStudentId(studentId));
    }
}
