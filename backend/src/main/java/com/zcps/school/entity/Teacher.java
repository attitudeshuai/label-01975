package com.zcps.school.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 教师实体
 */
@Data
@TableName("teacher")
public class Teacher {
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 工号
     */
    private String teacherNo;

    private String name;
    
    /**
     * 性别: 0-女, 1-男
     */
    private Integer gender;
    
    private LocalDate birthDate;
    
    private String phone;
    
    private String email;
    
    /**
     * 入职日期
     */
    private LocalDate hireDate;
    
    /**
     * 职称
     */
    private String title;
    
    /**
     * 所教科目
     */
    private String subject;
    
    /**
     * 状态: 0-在职, 1-离职, 2-退休
     */
    private Integer status;
    
    /**
     * 关联用户ID
     */
    private Long userId;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
