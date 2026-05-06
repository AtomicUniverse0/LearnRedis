package com.yl.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.yl.common.constants.RedisConstants;
import com.yl.common.constants.SystemConstants;
import com.yl.common.response.Response;
import com.yl.common.utils.UserHolder;
import com.yl.dao.IBlogDao;
import com.yl.domain.po.Blog;
import com.yl.domain.po.Follow;
import com.yl.domain.po.User;
import com.yl.domain.req.UserDTO;
import com.yl.domain.res.ScrollResult;
import com.yl.service.IBlogService;
import com.yl.service.IFollowService;
import com.yl.service.IUserService;
import com.yl.service.support.cache.IRedisService;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;


@Service
public class BlogServiceImpl implements IBlogService {

    @Resource
    private IUserService userService;

    @Resource
    private IFollowService followService;

    @Autowired
    private IBlogDao blogDao;

    @Autowired
    private IRedisService cacheService;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;


    @Override
    public Response queryHotBlog(Integer current) {
        PageHelper.startPage(current, SystemConstants.MAX_PAGE_SIZE); // 居然是MAX，不是CURRENT？
        List<Blog> records = blogDao.selectOrderByLiked();
        // 查询用户
        records.forEach(blog -> {
            this.queryBlogUser(blog);
            this.isBlogLiked(blog);
        });
        return Response.ok(records);
    }

    @Override
    public Response queryBlogById(Long id) {
        // 1.查询blog
        Blog blog = blogDao.selectById(id);
        if (blog == null) {
            return Response.fail("笔记不存在！");
        }
        // 2.查询blog有关的用户
        queryBlogUser(blog);
        // 3.查询blog是否被点赞
        isBlogLiked(blog);
        return Response.ok(blog);
    }

    private void isBlogLiked(Blog blog) {
        // 1.获取登录用户
        UserDTO user = UserHolder.getUser();
        if (user == null) {
            // 用户未登录，无需查询是否点赞
            return;
        }
        Long userId = user.getId();
        // 2.判断当前登录用户是否已经点赞
        String key = "blog:liked:" + blog.getId();
        Double score = stringRedisTemplate.opsForZSet().score(key, userId.toString());
        blog.setIsLike(score != null);
    }

    @Override
    public Response likeBlog(Long id) {
        // 1.获取登录用户
        Long userId = UserHolder.getUser().getId();
        // 2.判断当前登录用户是否已经点赞
        String key = RedisConstants.BLOG_LIKED_KEY + id;
        Double score = stringRedisTemplate.opsForZSet().score(key, userId.toString());
        if (score == null) {
            // 3.如果未点赞，可以点赞
            // 3.1.数据库点赞数 + 1
            boolean isSuccess = blogDao.incrLikedById(id);
            // 3.2.保存用户到Redis的set集合  zadd key value score
            if (isSuccess) {
                 stringRedisTemplate.opsForZSet().add(key, userId.toString(), System.currentTimeMillis());
            }
        } else {
            // 4.如果已点赞，取消点赞
            // 4.1.数据库点赞数 -1
            boolean isSuccess = blogDao.decrLikedById();
            // 4.2.把用户从Redis的set集合移除
            if (isSuccess) {
                stringRedisTemplate.opsForZSet().remove(key, userId.toString());
            }
        }
        return Response.ok();
    }

    @Override
    public Response queryBlogLikes(Long id) {
        String key = RedisConstants.BLOG_LIKED_KEY + id;
        // 1.查询top5的点赞用户 zrange key 0 4
        Set<String> top5 = stringRedisTemplate.opsForZSet().range(key, 0, 4);
        if (top5 == null || top5.isEmpty()) {
            return Response.ok(Collections.emptyList());
        }
        // 2.解析出其中的用户id
        List<Long> ids = top5.stream()
                .map(Long::valueOf)
                .collect(Collectors.toList());
        // 3.根据用户id查询用户 WHERE id IN ( 5 , 1 ) ORDER BY FIELD(id, 5, 1)
        List<UserDTO> userDTOS = userService.listByIdsKeepOrder(ids).stream()
                        .map(user -> {
                            UserDTO userDTO = new UserDTO();
                            BeanUtils.copyProperties(user, userDTO);
                            return userDTO;
                        })
                .collect(Collectors.toList());
        // 4.返回
        return Response.ok(userDTOS);
    }

    // 这个功能倒是可以留意一下，推送的实现实现是头一次见，居然是给所有关注者主动推送
    @Override
    public Response saveBlog(Blog blog) {
        // 1.获取登录用户
        UserDTO user = UserHolder.getUser();
        blog.setUserId(user.getId());
        // 2.保存探店笔记
        boolean isSuccess = blogDao.insert(blog);
        if(!isSuccess){
            return Response.fail("新增笔记失败!");
        }

        // 3.查询笔记作者的所有粉丝 select * from tb_follow where follow_user_id = ?
        List<Follow> follows = followService.selectByFollowerUserId(user.getId());
        // 4.推送笔记id给所有粉丝
        for (Follow follow : follows) {
            // 4.1.获取粉丝id
            Long userId = follow.getUserId();
            // 4.2.推送
            String key = RedisConstants.FEED_KEY + userId;
            stringRedisTemplate.opsForZSet().add(key, blog.getId().toString(), System.currentTimeMillis());
        }
        // 5.返回id
        return Response.ok(blog.getId());
    }

    // 没理解最后返回的offset的作用
    @Override
    public Response queryBlogOfFollow(Long max, Integer offset) {
        // 1.获取当前用户
        Long userId = UserHolder.getUser().getId();
        // 2.查询收件箱 ZREVRANGEBYSCORE key Max Min LIMIT offset count
        String key = RedisConstants.FEED_KEY + userId;

        // 按照分数（时间戳）从大到小，拉取最新的两个博客，并支持分页偏移
        Set<ZSetOperations.TypedTuple<String>> typedTuples = cacheService.zsetGetTopnWithOffset(key, 0L, max, offset, 2);
        // 3.非空判断
        if (typedTuples == null || typedTuples.isEmpty()) {
            return Response.ok();
        }

        // 4.解析数据：blogId、minTime（时间戳）、offset
        List<Long> ids = new ArrayList<>(typedTuples.size());
        long minTime = 0; // 2
        int os = 1; // 2
        for (ZSetOperations.TypedTuple<String> tuple : typedTuples) { // 5 4 4 2 2
            // 4.1.获取id
            ids.add(Long.valueOf(tuple.getValue()));
            // 4.2.获取分数(时间戳）
            long time = tuple.getScore().longValue();
            if(time == minTime){
                os++;
            }else{
                minTime = time;
                os = 1;
            }
        }

        // 5.根据id查询blog
        List<Blog> blogs = blogDao.selectAndOrderByIds(ids);

        for (Blog blog : blogs) {
            // 5.1.查询blog有关的用户
            queryBlogUser(blog);
            // 5.2.查询blog是否被点赞
            isBlogLiked(blog);
        }

        // 6.封装并返回
        ScrollResult r = ScrollResult.builder()
                .list(blogs)
                .offset(os)
                .minTime(minTime)
                .build();

        return Response.ok(r);
    }

    @Override
    public PageInfo<Blog> queryPageBlogByUserId(Long userId, Integer current) {
        PageHelper.startPage(current, SystemConstants.MAX_PAGE_SIZE);
        List<Blog> blogs = blogDao.selectByUserId(userId);
        return new PageInfo<>(blogs);
    }

    /*
    * 根据blog的userId，将DB中的user信息填入blog中
    * */
    private void queryBlogUser(Blog blog) {
        Long userId = blog.getUserId();
        User user = userService.getById(userId);
        blog.setName(user.getNickName());
        blog.setIcon(user.getIcon());
    }
}
