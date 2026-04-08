package com.yl.service;

import com.yl.common.response.Response;
import com.yl.domain.po.Follow;

import java.util.List;

public interface IFollowService {

    Response follow(Long followUserId, Boolean isFollow);

    Response isFollow(Long followUserId);

    Response followCommons(Long id);

    List<Follow> selectByFollowerUserId(Long followerUserId);
}
