package com.zcps.school.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zcps.school.common.PageResult;
import com.zcps.school.entity.Attendance;
import com.zcps.school.mapper.AttendanceMapper;
import com.zcps.school.service.AttendanceService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AttendanceServiceImpl extends ServiceImpl<AttendanceMapper, Attendance> implements AttendanceService {

    @Override
    public PageResult<Attendance> getPage(Integer pageNum, Integer pageSize, Long classId, Long studentId,
                                           String startDate, String endDate) {
        Page<Attendance> page = new Page<>(pageNum, pageSize);
        IPage<Attendance> result = baseMapper.selectAttendancePage(page, classId, studentId, startDate, endDate);
        return PageResult.of(result.getTotal(), result.getRecords());
    }

    @Override
    @Transactional
    public void saveBatch(List<Attendance> attendances) {
        this.saveOrUpdateBatch(attendances);
    }

    @Override
    public Map<String, Object> getStatistics(Long classId, String startDate, String endDate) {
        LambdaQueryWrapper<Attendance> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(classId != null, Attendance::getClassId, classId)
               .ge(startDate != null, Attendance::getAttendanceDate, LocalDate.parse(startDate))
               .le(endDate != null, Attendance::getAttendanceDate, LocalDate.parse(endDate));
        
        List<Attendance> list = this.list(wrapper);
        
        long total = list.size();
        long present = list.stream().filter(a -> a.getStatus() == 0).count();
        long late = list.stream().filter(a -> a.getStatus() == 1).count();
        long early = list.stream().filter(a -> a.getStatus() == 2).count();
        long leave = list.stream().filter(a -> a.getStatus() == 3).count();
        long absent = list.stream().filter(a -> a.getStatus() == 4).count();
        
        Map<String, Object> result = new HashMap<>();
        result.put("total", total);
        result.put("present", present);
        result.put("late", late);
        result.put("early", early);
        result.put("leave", leave);
        result.put("absent", absent);
        result.put("attendanceRate", total > 0 ? String.format("%.2f%%", present * 100.0 / total) : "0%");
        
        return result;
    }
}
