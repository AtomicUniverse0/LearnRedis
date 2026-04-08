package com.yl.dao;

import com.yl.domain.po.UserInfo;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface IUserInfoDao {
    UserInfo selectByUserid(Long userId);
}
