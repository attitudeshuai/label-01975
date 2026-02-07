package com.zcps.school.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zcps.school.common.PageResult;
import com.zcps.school.entity.Score;
import com.zcps.school.mapper.ScoreMapper;
import com.zcps.school.service.ScoreService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ScoreServiceImpl extends ServiceImpl<ScoreMapper, Score> implements ScoreService {

    @Override
    public PageResult<Score> getPage(Integer pageNum, Integer pageSize, Long studentId, Long courseId, String semester) {
        Page<Score> page = new Page<>(pageNum, pageSize);
        IPage<Score> result = baseMapper.selectScorePage(page, studentId, courseId, semester);
        return PageResult.of(result.getTotal(), result.getRecords());
    }

    @Override
    public List<Score> getByStudentId(Long studentId) {
        return baseMapper.selectByStudentId(studentId);
    }

    @Override
    @Transactional
    public void saveBatch(List<Score> scores) {
        this.saveOrUpdateBatch(scores);
    }
}
