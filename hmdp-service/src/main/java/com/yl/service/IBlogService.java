package com.yl.service;


import com.github.pagehelper.Page;
import com.github.pagehelper.PageInfo;
import com.yl.common.constants.RedisConstants;
import com.yl.common.response.Response;
import com.yl.domain.po.Blog;

public interface IBlogService {

    Response queryHotBlog(Integer current);

    Response queryBlogById(Long id);

    Response likeBlog(Long id);

    Response queryBlogLikes(Long id);

    Response saveBlog(Blog blog);

    Response queryBlogOfFollow(Long max, Integer offset);

    PageInfo<Blog> queryPageBlogByUserId(Long userId, Integer current);

}
