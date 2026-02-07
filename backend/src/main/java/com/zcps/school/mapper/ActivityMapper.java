package com.zcps.school.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zcps.school.entity.Activity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ActivityMapper extends BaseMapper<Activity> {
    
    IPage<Activity> selectActivityPage(Page<Activity> page, @Param("title") String title,
                                        @Param("activityType") Integer activityType, @Param("status") Integer status);
}
