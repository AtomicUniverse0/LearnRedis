package com.yl.dao;

import com.yl.domain.po.Blog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface IBlogDao {
    List<Blog> selectOrderByLiked();

    Blog selectById(Long id);

    boolean incrLikedById(Long id);

    boolean decrLikedById();

    boolean insert(Blog blog);

    /*
    * 查询ids对应的博客，并且博客的排序应该遵从ids的
    * */
    List<Blog> selectAndOrderByIds(List<Long> ids);

    List<Blog> selectByUserId(@Param("userId") Long userId);
}
