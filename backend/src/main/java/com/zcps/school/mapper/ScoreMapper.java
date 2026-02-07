package com.zcps.school.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zcps.school.entity.Score;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ScoreMapper extends BaseMapper<Score> {
    
    IPage<Score> selectScorePage(Page<Score> page, @Param("studentId") Long studentId,
                                  @Param("courseId") Long courseId, @Param("semester") String semester);
    
    List<Score> selectByStudentId(@Param("studentId") Long studentId);
}
