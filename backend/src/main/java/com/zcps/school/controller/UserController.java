package com.zcps.school.controller;

import com.zcps.school.common.PageResult;
import com.zcps.school.common.Result;
import com.zcps.school.entity.User;
import com.zcps.school.service.UserService;
import com.zcps.school.util.PasswordUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 用户管理控制器
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private PasswordUtil passwordUtil;

    @GetMapping("/list")
    public Result<PageResult<User>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String role) {
        return Result.success(userService.getPage(pageNum, pageSize, username, role));
    }

    @GetMapping("/{id}")
    public Result<User> getById(@PathVariable Long id) {
        User user = userService.getById(id);
        user.setPassword(null);
        return Result.success(user);
    }

    @PostMapping
    public Result<?> save(@RequestBody User user) {
        // 使用安全的密码加密
        user.setPassword(passwordUtil.encode("123456"));
        user.setStatus(1);
        userService.save(user);
        return Result.success("新增成功，默认密码：123456");
    }

    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @RequestBody User user) {
        user.setId(id);
        user.setPassword(null); // 不更新密码
        userService.updateById(user);
        return Result.success("修改成功");
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        userService.removeById(id);
        return Result.success("删除成功");
    }

    @PutMapping("/{id}/reset-password")
    public Result<?> resetPassword(@PathVariable Long id) {
        User user = new User();
        user.setId(id);
        user.setPassword(passwordUtil.encode("123456"));
        userService.updateById(user);
        return Result.success("密码已重置为123456");
    }
}
