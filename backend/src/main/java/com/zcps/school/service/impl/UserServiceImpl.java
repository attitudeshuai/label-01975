package com.zcps.school.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zcps.school.common.PageResult;
import com.zcps.school.entity.User;
import com.zcps.school.exception.BusinessException;
import com.zcps.school.mapper.UserMapper;
import com.zcps.school.service.UserService;
import com.zcps.school.util.PasswordUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.hutool.core.util.StrUtil;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private PasswordUtil passwordUtil;

    @Override
    public User login(String username, String password) {
        User user = this.getOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username));
        if (user == null) {
            throw new BusinessException("用户名不存在");
        }
        if (!passwordUtil.matches(password, user.getPassword())) {
            throw new BusinessException("密码错误");
        }
        if (user.getStatus() == 0) {
            throw new BusinessException("账号已被禁用");
        }
        return user;
    }

    @Override
    public PageResult<User> getPage(Integer pageNum, Integer pageSize, String username, String role) {
        Page<User> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StrUtil.isNotBlank(username), User::getUsername, username)
               .eq(StrUtil.isNotBlank(role), User::getRole, role)
               .orderByDesc(User::getCreateTime);
        Page<User> result = this.page(page, wrapper);
        // 清除密码
        result.getRecords().forEach(u -> u.setPassword(null));
        return PageResult.of(result.getTotal(), result.getRecords());
    }

    @Override
    public void updatePassword(Long userId, String oldPassword, String newPassword) {
        User user = this.getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (!passwordUtil.matches(oldPassword, user.getPassword())) {
            throw new BusinessException("原密码错误");
        }
        user.setPassword(passwordUtil.encode(newPassword));
        this.updateById(user);
    }

    /**
     * 创建用户时加密密码
     */
    public void createUserWithEncodedPassword(User user, String rawPassword) {
        user.setPassword(passwordUtil.encode(rawPassword));
        this.save(user);
    }

    /**
     * 重置密码
     */
    public void resetPassword(Long userId, String newPassword) {
        User user = new User();
        user.setId(userId);
        user.setPassword(passwordUtil.encode(newPassword));
        this.updateById(user);
    }
}
