package com.zcps.school.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zcps.school.entity.Attendance;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface AttendanceMapper extends BaseMapper<Attendance> {
    
    IPage<Attendance> selectAttendancePage(Page<Attendance> page, @Param("classId") Long classId,
                                            @Param("studentId") Long studentId, @Param("startDate") String startDate,
                                            @Param("endDate") String endDate);
}
