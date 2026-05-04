package com.yl.service.impl;

import com.yl.common.response.Response;
import com.yl.common.utils.UserHolder;
import com.yl.dao.IFollowDao;
import com.yl.domain.po.Follow;
import com.yl.domain.req.UserDTO;
import com.yl.service.IFollowService;
import com.yl.service.IUserService;
import com.yl.service.support.cache.ICacheService;
import jakarta.annotation.Resource;
import net.sf.jsqlparser.statement.create.view.ForceOption;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.beans.BeanUtils;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class FollowServiceImpl implements IFollowService {

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Resource
    private ICacheService cacheService;

    @Resource
    private IUserService userService;

    @Resource
    private IFollowDao followDao;

    @Override
    public Response follow(Long followUserId, Boolean isFollow) {
        // 1.获取登录用户
        Long userId = UserHolder.getUser().getId();
        String key = "follows:" + userId;
        // 1.判断到底是关注还是取关
        if (isFollow) {
            // 2.关注，新增数据
            Follow follow = Follow.builder()
                    .followUserId(followUserId)
                    .userId(userId)
                    .build();
            boolean isSuccess = followDao.insert(follow);
            if (isSuccess) {
                // 把关注用户的id，放入redis的set集合 sadd userId followerUserId
                stringRedisTemplate.opsForSet().add(key, followUserId.toString());
            }
        } else {
            // 3.取关，删除 delete from tb_follow where user_id = ? and follow_user_id = ?
            boolean isSuccess = followDao.deleteByUidAndFUid(userId, followUserId);
            if (isSuccess) {
                // 把关注用户的id从Redis集合中移除
                stringRedisTemplate.opsForSet().remove(key, followUserId.toString());
            }
        }
        return Response.ok();
    }

    @Override
    public Response isFollow(Long followUserId) {
        // 1.获取登录用户
        Long userId = UserHolder.getUser().getId();
        // 2.查询是否关注 select count(*) from tb_follow where user_id = ? and follow_user_id = ?
        Integer count = followDao.countByUidAndFollowUid(userId, followUserId);
        // 3.判断
        return Response.ok(count > 0);
    }

    @Override
    public Response followCommons(Long id) {
        // 1.获取当前用户
        Long userId = UserHolder.getUser().getId();
        String key = "follows:" + userId;
        // 2.求交集
        String key2 = "follows:" + id;
        Set<String> intersect = stringRedisTemplate.opsForSet().intersect(key, key2);
        if (intersect == null || intersect.isEmpty()) {
            // 无交集
            return Response.ok(Collections.emptyList());
        }
        // 3.解析id集合
        List<Long> ids = intersect.stream().map(Long::valueOf).collect(Collectors.toList());
        // 4.查询用户
        List<UserDTO> users = userService.listByIds(ids)
                .stream()
                .map(user -> {
                    UserDTO userDTO = new UserDTO();
                    BeanUtils.copyProperties(user, userDTO);
                    return userDTO;
                })
                .collect(Collectors.toList());
        return Response.ok(users);
    }

    @Override
    public List<Follow> selectByFollowerUserId(Long followerUserId) {
        return followDao.selectByFollowerUserId(followerUserId);
    }
}