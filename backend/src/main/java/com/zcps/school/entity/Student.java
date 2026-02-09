package com.zcps.school.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 学生实体
 */
@Data
@TableName("student")
public class Student {
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 学号
     */
    private String studentNo;

    private String name;
    
    /**
     * 性别: 0-女, 1-男
     */
    private Integer gender;
    
    private LocalDate birthDate;
    
    /**
     * 民族
     */
    private String nation;
    
    /**
     * 身份证号
     */
    private String idCard;
    
    /**
     * 班级ID
     */
    private Long classId;
    
    /**
     * 入学日期
     */
    private LocalDate enrollDate;
    
    /**
     * 家长姓名
     */
    private String parentName;
    
    /**
     * 家长电话
     */
    private String parentPhone;
    
    /**
     * 家庭住址
     */
    private String address;
    
    /**
     * 状态: 0-在读, 1-休学, 2-转出, 3-毕业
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
    
    // 非数据库字段
    @TableField(exist = false)
    private String className;
    
    @TableField(exist = false)
    private Integer grade;
    
    @TableField(exist = false)
    private String teacherName;
}
