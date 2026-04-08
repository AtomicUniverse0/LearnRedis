package com.yl.service;

import com.yl.common.response.Response;
import com.yl.domain.po.User;
import com.yl.domain.req.LoginFormDTO;
import com.yl.domain.req.UserDTO;
import jakarta.servlet.http.HttpSession;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;

public interface IUserService{

    Response sendCode(String phone, HttpSession session);

    Response login(LoginFormDTO loginForm, HttpSession session);

    Response sign();

    Response signCount();

    User getById(Long userId);

    List<User> listByIds(List<Long> ids);
    // 与listByIds不同点在于，查出的User应该按照 ids 的顺序排列
    List<User> listByIdsKeepOrder(List<Long> ids);
}
