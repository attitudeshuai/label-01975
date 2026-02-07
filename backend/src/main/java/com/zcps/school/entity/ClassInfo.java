package com.zcps.school.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 班级实体
 */
@Data
@TableName("class_info")
public class ClassInfo {
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 年级(1-6)
     */
    private Integer grade;
    
    /**
     * 班级序号
     */
    private Integer classNo;
    
    /**
     * 班级名称
     */
    private String className;
    
    /**
     * 班主任ID
     */
    private Long teacherId;
    
    /**
     * 学生数量
     */
    private Integer studentCount;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    // 非数据库字段
    @TableField(exist = false)
    private String teacherName;
}
