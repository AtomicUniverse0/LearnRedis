package com.yl.service.impl;

import com.yl.dao.IUserDao;
import com.yl.dao.IUserInfoDao;
import com.yl.domain.po.UserInfo;
import com.yl.service.IUserInfoService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

@Service
public class UserInfoServiceImpl implements IUserInfoService {
    @Resource
    private IUserInfoDao userInfoDao;

    @Override
    public UserInfo selectByUserId(Long userId) {
        return userInfoDao.selectByUserid(userId);
    }
}
