package com.zcps.school.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zcps.school.common.PageResult;
import com.zcps.school.entity.Attendance;

import java.util.List;
import java.util.Map;

public interface AttendanceService extends IService<Attendance> {
    
    PageResult<Attendance> getPage(Integer pageNum, Integer pageSize, Long classId, Long studentId,
                                    String startDate, String endDate);
    
    void saveBatch(List<Attendance> attendances);
    
    Map<String, Object> getStatistics(Long classId, String startDate, String endDate);
}
