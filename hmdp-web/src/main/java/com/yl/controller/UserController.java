package com.yl.controller;

import com.yl.common.response.Response;
import com.yl.common.utils.UserHolder;
import com.yl.domain.po.User;
import com.yl.domain.po.UserInfo;
import com.yl.domain.req.LoginFormDTO;
import com.yl.domain.req.UserDTO;
import com.yl.service.IUserInfoService;
import com.yl.service.IUserService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/user")
public class UserController {

    @Resource
    private IUserService userService;

    @Resource
    private IUserInfoService userInfoService;

    /**
     * 发送手机验证码
     */
    @PostMapping("code")
    public Response sendCode(@RequestParam("phone") String phone, HttpSession session) {
        // 发送短信验证码并保存验证码
        Response response = userService.sendCode(phone);
        log.info("/code: phone:{} result:{}", phone, response);
        return response;
    }

    /**
     * 登录功能
     * @param loginForm 登录参数，包含手机号、验证码；或者手机号、密码
     */
    @PostMapping("/login")
    public Response login(@RequestBody LoginFormDTO loginForm){
        // 实现登录功能
        Response response = userService.login(loginForm);
        log.info("/login: phone:{}, code:{}, result:{}", loginForm.getPhone(), loginForm.getCode(), response);
        return response;
    }

    /**
     * 登出功能
     * @return 无
     */
    @PostMapping("/logout")
    public Response logout(){

        // TODO 实现登出功能
        return Response.fail("功能未完成");
    }

    @GetMapping("/me")
    public Response me(){
        // 获取当前登录的用户并返回
        UserDTO user = UserHolder.getUser();
        log.info("/me: response: {}", user);
        return Response.ok(user);
    }

    @GetMapping("/info/{id}")
    public Response info(@PathVariable("id") Long userId){
        // 查询详情
        UserInfo info = userInfoService.selectByUserId(userId);
        if (info == null) {
            // 没有详情，应该是第一次查看详情
            return Response.ok();
        }
        info.setCreateTime(null);
        info.setUpdateTime(null);
        // 返回
        return Response.ok(info);
    }

    @GetMapping("/{id}")
    public Response queryUserById(@PathVariable("id") Long userId){
        // 查询详情
        User user = userService.getById(userId);
        if (user == null) {
            return Response.ok();
        }
        UserDTO userDTO = new UserDTO();
        BeanUtils.copyProperties(user, userDTO);
        // 返回
        return Response.ok(userDTO);
    }

    @PostMapping("/sign")
    public Response sign(){
        return userService.sign();
    }

    @GetMapping("/sign/count")
    public Response signCount(){
        return userService.signCount();
    }

}