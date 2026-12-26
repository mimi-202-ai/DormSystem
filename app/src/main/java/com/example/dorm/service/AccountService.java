package com.example.dorm.service;

import android.content.Context;

import com.example.dorm.dao.UserDao;
import com.example.dorm.model.User;
import com.example.dorm.util.MD5Util;

public class AccountService {

    private final UserDao userDao;

    public AccountService(Context context) {
        this.userDao = new UserDao(context);
    }

    /**
     * 登录校验
     * 成功返回 User 对象，失败返回 null
     */
    public User login(String account, String password) {
        if (account == null || account.trim().isEmpty()) {
            return null;
        }
        if (password == null || password.length() < 6) {
            return null;
        }

        User user = userDao.findByAccount(account.trim());
        if (user == null) {
            return null;
        }
        if (user.status != 1) {
            return null;
        }

        String inputHash = MD5Util.md5(password);
        if (!inputHash.equalsIgnoreCase(user.password)) {
            return null;
        }
        return user;
    }

    /**
     * 修改密码
     */
    public int changePwd(int userId, String oldPwd, String newPwd) {
        if (oldPwd == null || newPwd == null || newPwd.length() < 6) {
            return -1;
        }
        User user = userDao.findById(userId);
        if (user == null) {
            return -1;
        }
        String oldHash = MD5Util.md5(oldPwd);
        if (!oldHash.equalsIgnoreCase(user.password)) {
            return -2; // 旧密码错误
        }
        String newHash = MD5Util.md5(newPwd);
        return userDao.updatePassword(userId, newHash);
    }
}