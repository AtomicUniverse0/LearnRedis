package com.yl.service.impl;

import com.yl.common.response.Response;
import com.yl.common.utils.RegexUtil;
import com.yl.dao.IUserDao;
import com.yl.domain.po.User;
import com.yl.domain.req.LoginFormDTO;
import com.yl.service.IUserService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;


@Slf4j
@Service
public class UserServiceImpl implements IUserService {
    @Resource
    private IUserDao userDao;

    @Override
    public Response sendCode(String phone, HttpSession session) {
        // 校验合法手机号
        if(!RegexUtil.isLegalPhone(phone)){
            return Response.fail("手机号格式不合法");
        }

        // 若合法，生成验证码
        String verifyCode = RandomStringUtils.randomNumeric(6);

        // 存储到session中
        session.setAttribute("verifyCode", verifyCode);

        // 调用第三方发送验证码
        // TODO: 倘若真的发了，如何确保对方真的收到了？
        log.info("已调用第三方向手机 {} 发送验证码: {}", phone, verifyCode);

        return Response.ok();
    }

    @Override
    public Response login(LoginFormDTO loginForm, HttpSession session) {
        return null;
    }

    @Override
    public Response sign() {
        return null;
    }

    @Override
    public Response signCount() {
        return null;
    }

    @Override
    public List<User> listByIds(List<Long> ids) {
        return userDao.queryByIds(ids);
    }

    @Override
    public User getById(Long userId) {
        return userDao.queryByIds(List.of(userId))
                .stream()
                .findFirst()
                .orElse(null);
    }

    @Override
    public List<User> listByIdsKeepOrder(List<Long> ids) {
        return userDao.queryByIdsKeepOrder(ids);
    }
}
