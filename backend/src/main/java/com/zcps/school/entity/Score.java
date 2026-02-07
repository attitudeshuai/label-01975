package com.zcps.school.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 成绩实体
 */
@Data
@TableName("score")
public class Score {
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 学生ID
     */
    private Long studentId;
    
    /**
     * 课程ID
     */
    private Long courseId;
    
    /**
     * 考试类型: 期中/期末/单元测试
     */
    private String examType;
    
    /**
     * 成绩
     */
    private BigDecimal score;
    
    /**
     * 学期
     */
    private String semester;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    // 非数据库字段
    @TableField(exist = false)
    private String studentName;
    
    @TableField(exist = false)
    private String studentNo;
    
    @TableField(exist = false)
    private String courseName;
}
