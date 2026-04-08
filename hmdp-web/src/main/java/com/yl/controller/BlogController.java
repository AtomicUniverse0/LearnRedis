package com.yl.controller;


import com.github.pagehelper.Page;
import com.github.pagehelper.PageInfo;
import com.yl.common.constants.SystemConstants;
import com.yl.common.response.Response;
import com.yl.common.utils.UserHolder;
import com.yl.domain.po.Blog;
import com.yl.domain.req.UserDTO;
import com.yl.service.IBlogService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/blog")
public class BlogController {

    @Resource
    private IBlogService blogService;

    @PostMapping
    public Response saveBlog(@RequestBody Blog blog) {
        return blogService.saveBlog(blog);
    }

    @PutMapping("/like/{id}")
    public Response likeBlog(@PathVariable("id") Long id) {
        return blogService.likeBlog(id);
    }

    @GetMapping("/of/me")
    public Response queryMyBlog(@RequestParam(value = "current", defaultValue = "1") Integer current) {
        // 获取登录用户
        UserDTO user = UserHolder.getUser();
        // 根据用户查询
        PageInfo<Blog> page = blogService.queryPageBlogByUserId(user.getId(), current);
        // 获取当前页数据
        List<Blog> records = page.getList();
        return Response.ok(records);
    }

    @GetMapping("/hot")
    public Response queryHotBlog(@RequestParam(value = "current", defaultValue = "1") Integer current) {
        return blogService.queryHotBlog(current);
    }

    @GetMapping("/{id}")
    public Response queryBlogById(@PathVariable("id") Long id) {
        return blogService.queryBlogById(id);
    }

    @GetMapping("/likes/{id}")
    public Response queryBlogLikes(@PathVariable("id") Long id) {
        return blogService.queryBlogLikes(id);
    }

    @GetMapping("/of/user")
    public Response queryBlogByUserId(
            @RequestParam(value = "current", defaultValue = "1") Integer current,
            @RequestParam("id") Long id) {
        // 根据用户查询
        PageInfo<Blog> blogPageInfo = blogService.queryPageBlogByUserId(id, current);
        // 获取当前页数据
        return Response.ok(blogPageInfo.getList());
    }

    @GetMapping("/of/follow")
    public Response queryBlogOfFollow(
            @RequestParam("lastId") Long max, @RequestParam(value = "offset", defaultValue = "0") Integer offset){
        return blogService.queryBlogOfFollow(max, offset);
    }
}
