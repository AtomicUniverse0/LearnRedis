package com.yl.interceptor;

import cn.hutool.core.bean.BeanUtil;
import com.yl.common.constants.RedisConstants;
import com.yl.common.utils.UserHolder;
import com.yl.domain.req.UserDTO;
import com.yl.service.support.cache.IRedisService;
import io.micrometer.common.util.StringUtils;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Map;
import java.util.concurrent.TimeUnit;


@Slf4j
@Component
public class LoginInterceptor implements HandlerInterceptor {
    @Resource
    IRedisService cacheService;

    @Resource
    StringRedisTemplate stringRedisTemplate;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
//        log.info("当前拦截到的url是: {}", request.getRequestURL());
        String token = request.getHeader("authorization");
        if(StringUtils.isEmpty(token)){
            response.setStatus(401);
            log.error("登录拦截器：客户端的请求没有authorization字段");
            return false;
        }

        Map userDTOMap = cacheService.hashGet(RedisConstants.LOGIN_USER_KEY + token);
        if(userDTOMap == null || userDTOMap.isEmpty()){
            log.error("登录拦截器：userDTO是空的");
            response.setStatus(401);
            return false;
        }

        UserDTO userDTO = new UserDTO();
        BeanUtil.copyProperties(userDTOMap, userDTO);

        UserHolder.saveUser(userDTO);
        stringRedisTemplate.expire(token, RedisConstants.LOGIN_USER_TTL, TimeUnit.MINUTES);
        return true;
    }
}
