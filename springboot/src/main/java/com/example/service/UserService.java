package com.example.service;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.example.entity.Account;
import com.example.entity.Admin;
import com.example.entity.User;
import com.example.exception.CustomException;
import com.example.mapper.UserMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class UserService {
    @Resource
    private UserMapper userMapper;

    public PageInfo<User> selectPage(Integer pageNum, Integer pageSize, String name){
        PageHelper.startPage(pageNum, pageSize);
        List<User> users = userMapper.selectAll(name);
        return PageInfo.of(users);
    }

    public void deleteById(Integer id){
        userMapper.deleteById(id);
    }

    public void add(User user) {
        String username = user.getUsername();
        User User = userMapper.selectByUsername(username);
        if (User != null){
            throw new CustomException("account unavailable");
        }
        if (StrUtil.isBlank(user.getPassword())){
            // default password
            user.setPassword("123");
        }
        if (StrUtil.isBlank(user.getName())){
            // default name
            user.setName(user.getUsername());
        }
        user.setRole("User");    // default password
        user.setAccount(BigDecimal.ZERO);    // default password
        userMapper.insert(user);
    }

    public void update(User user) {
        userMapper.updateById(user);
    }

    public Account login(Account account) {
        Account dbUser = userMapper.selectByUsername(account.getUsername());
        if (ObjectUtil.isNull(dbUser)) {
            throw new CustomException("用户不存在");
        }
        if (!account.getPassword().equals(dbUser.getPassword())) {
            throw new CustomException("账号或密码错误");
        }
        return dbUser;
    }

    public User selectById(Integer id) {
        return userMapper.selectById(id);
    }

    public void updatePassword(Account account) {
        User dbUser = userMapper.selectByUsername(account.getUsername());
        if (ObjectUtil.isNull(dbUser )) {
            throw new CustomException("用户不存在");
        }
        if (!account.getPassword().equals(dbUser .getPassword())) {
            throw new CustomException("原密码错误");
        }
        dbUser .setPassword(account.getNewPassword());
        userMapper.updateById(dbUser );
    }
}
