package com.zcps.school.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 校历实体
 */
@Data
@TableName("school_calendar")
public class SchoolCalendar {
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 事件标题
     */
    private String title;
    
    /**
     * 事件描述
     */
    private String description;
    
    /**
     * 事件日期
     */
    private LocalDate eventDate;
    
    /**
     * 事件类型: 0-教学, 1-考试, 2-放假, 3-活动, 4-其他
     */
    private Integer eventType;
    
    /**
     * 所属学期
     */
    private String semester;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
