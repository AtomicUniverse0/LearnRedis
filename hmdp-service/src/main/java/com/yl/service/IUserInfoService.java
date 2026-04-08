package com.yl.service;


import com.yl.domain.po.UserInfo;

public interface IUserInfoService {

    UserInfo selectByUserId(Long userId);
}
