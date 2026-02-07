package com.zcps.school.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zcps.school.common.PageResult;
import com.zcps.school.entity.Score;

import java.util.List;

public interface ScoreService extends IService<Score> {
    
    PageResult<Score> getPage(Integer pageNum, Integer pageSize, Long studentId, Long courseId, String semester);
    
    List<Score> getByStudentId(Long studentId);
    
    void saveBatch(List<Score> scores);
}
