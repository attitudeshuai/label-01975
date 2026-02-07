package com.zcps.school.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zcps.school.common.PageResult;
import com.zcps.school.entity.User;

public interface UserService extends IService<User> {
    
    User login(String username, String password);
    
    PageResult<User> getPage(Integer pageNum, Integer pageSize, String username, String role);
    
    void updatePassword(Long userId, String oldPassword, String newPassword);
}
