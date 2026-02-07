package com.zcps.school.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 校园活动实体
 */
@Data
@TableName("activity")
public class Activity {
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 活动标题
     */
    private String title;
    
    /**
     * 活动内容
     */
    private String content;
    
    /**
     * 活动类型: 0-文艺, 1-体育, 2-学术, 3-社会实践, 4-其他
     */
    private Integer activityType;
    
    /**
     * 活动地点
     */
    private String location;
    
    /**
     * 开始时间
     */
    private LocalDateTime startTime;
    
    /**
     * 结束时间
     */
    private LocalDateTime endTime;
    
    /**
     * 状态: 0-未开始, 1-进行中, 2-已结束
     */
    private Integer status;
    
    /**
     * 发布人ID
     */
    private Long publisherId;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableField(exist = false)
    private String publisherName;
}
