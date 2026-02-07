package com.zcps.school.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zcps.school.entity.Student;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface StudentMapper extends BaseMapper<Student> {
    
    IPage<Student> selectStudentPage(Page<Student> page, @Param("name") String name, 
                                      @Param("classId") Long classId, @Param("status") Integer status);
    
    List<Student> selectByClassId(@Param("classId") Long classId);
}
