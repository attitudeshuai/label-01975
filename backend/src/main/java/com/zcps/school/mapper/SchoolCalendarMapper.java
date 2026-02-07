package com.zcps.school.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zcps.school.entity.SchoolCalendar;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SchoolCalendarMapper extends BaseMapper<SchoolCalendar> {
    
    List<SchoolCalendar> selectBySemester(@Param("semester") String semester);
}
