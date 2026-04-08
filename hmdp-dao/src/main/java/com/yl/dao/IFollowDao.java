package com.yl.dao;

import com.yl.domain.po.Follow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface IFollowDao {
    boolean insert(Follow follow); // insert 返回受影响的行数。。。若成功，则返沪1，否则返回0

    boolean deleteByUidAndFUid(@Param("userId") Long userId, @Param("followUserId") Long followUserId);

    Integer countByUidAndFollowUid(@Param("userId") Long userId, @Param("followUserId") Long followUserId);

    List<Follow> selectByFollowerUserId(@Param("followerUserId") Long followerUserId);
}
