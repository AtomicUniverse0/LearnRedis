package com.yl.dao;

import com.yl.domain.po.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface IUserDao {

    List<User> queryByIds(@Param("ids") List<Long> ids);

    List<User> queryByIdsKeepOrder(@Param("ids") List<Long> ids);

    User queryByPhone(String phone);

     void insert(User user);
}
