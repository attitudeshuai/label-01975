package com.zcps.school.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zcps.school.entity.ClassInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ClassInfoMapper extends BaseMapper<ClassInfo> {
    
    IPage<ClassInfo> selectClassPage(Page<ClassInfo> page, @Param("grade") Integer grade, 
                                      @Param("className") String className);
    
    List<ClassInfo> selectAllWithTeacher();
}
