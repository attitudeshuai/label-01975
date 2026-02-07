package com.zcps.school.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 课程安排实体
 */
@Data
@TableName("course_schedule")
public class CourseSchedule {
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 班级ID
     */
    private Long classId;
    
    /**
     * 课程ID
     */
    private Long courseId;
    
    /**
     * 授课教师ID
     */
    private Long teacherId;
    
    /**
     * 星期几(1-7)
     */
    private Integer weekDay;
    
    /**
     * 第几节课(1-8)
     */
    private Integer section;
    
    /**
     * 学期(如2025-2026-1)
     */
    private String semester;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    // 非数据库字段
    @TableField(exist = false)
    private String className;
    
    @TableField(exist = false)
    private String courseName;
    
    @TableField(exist = false)
    private String teacherName;
}
