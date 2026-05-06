package com.yl.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import com.yl.common.constants.RedisConstants;
import com.yl.common.response.Response;
import com.yl.common.utils.RegexUtil;
import com.yl.dao.IUserDao;
import com.yl.domain.po.User;
import com.yl.domain.req.LoginFormDTO;
import com.yl.domain.req.UserDTO;
import com.yl.service.IUserService;
import com.yl.service.support.cache.IRedisService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;


@Slf4j
@Service
public class UserServiceImpl implements IUserService {
    @Resource
    private IUserDao userDao;

    @Resource
    private IRedisService cacheService;

//    private static String verifyCodeKey = "verfiyCodeKey";
//    private static String verifyPhoneKey = "verifyPhoneKey";
    private static String randomNickNamePrefix = "user_";
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    /**
     *  原本我想的是，存一个 (验证码, 手机) 的k-v pair，
     *  不过似乎风险很大，比如万一多次调用时，使用不同的phone，那么session就会快速膨胀,session似乎没有局部元素的过期设置
     *
     *  下一步，把基于seesion的登录，改成基于redis的登录
     *
     * @param phone
     * @return
     */
    @Override
    public Response sendCode(String phone) {
        // 校验合法手机号
        if(!RegexUtil.isLegalPhone(phone)){
            return Response.fail("手机号格式不合法");
        }

        // 若合法，生成验证码
        String verifyCode = RandomStringUtils.randomNumeric(6);

        //存到redis中
        cacheService.set(RedisConstants.LOGIN_CODE_KEY + verifyCode, phone, RedisConstants.LOGIN_CODE_TTL, TimeUnit.MINUTES);

        // 调用第三方发送验证码
        // 倘若真的发了，如何确保对方真的收到了？ 没收到，让用户重来一次就好了
        log.info("已调用第三方向手机 {} 发送验证码: {}", phone, verifyCode);

        return Response.ok();
    }

    // 暂时不支持密码登录
    @Override
    public Response login(LoginFormDTO loginForm) {
        // 检查和上次使用的手机号是否相同
        String redisCodeKey = RedisConstants.LOGIN_CODE_KEY + loginForm.getCode();
        String verifyPhone= cacheService.get(redisCodeKey, String.class);
        if(verifyPhone == null || !verifyPhone.equals(loginForm.getPhone())){
            log.info("[yl_debug]: reidsCodeKey:{} verifyPhone: {}", redisCodeKey, verifyPhone);
            return Response.fail("手机号无效");
        }

        // 检查数据库中有无这个手机号，若无则自动创建
        User user = userDao.queryByPhone(verifyPhone); // 是不是换成 count 性能会更高？ 不过登录功能一般不是性能瓶颈吧。。。
        if(user == null){
            // 创造新的用户
            String newNickName =  randomNickNamePrefix + RandomStringUtils.randomAlphabetic(8);
            user = User.builder()
                            .phone(verifyPhone)
                                    .nickName(newNickName)
                                            .build();
            userDao.insert(user); // 数据库中的phone是唯一的，理论上单机模式下不会引发失败，但分布式场景下。。。
        }

        UserDTO userDTO = UserDTO.builder()
                .id(user.getId())
                        .icon(user.getIcon())
                                .nickName(user.getNickName())
                                        .build();

        // 随机生成一个token，用于绑定用户信息
        // 强伪随机数生成器产生。128 位中有 122 位是完全随机的, 碰撞概率极低
        String token = UUID.randomUUID().toString();
        String redisUserKey = RedisConstants.LOGIN_USER_KEY + token;
        // 保存一下用户
        cacheService.hashSet(redisUserKey, BeanUtil.beanToMap(
                userDTO,
                new HashMap<>(),
                CopyOptions.create()
                        .setIgnoreNullValue(true)
                        .setFieldValueEditor((fileName, fileValue) -> {
                            if(fileValue == null) return null;
                            return fileValue.toString();
                        })
                )
        );
        stringRedisTemplate.expire(redisUserKey, RedisConstants.LOGIN_USER_TTL, TimeUnit.MINUTES);

        return Response.ok(token);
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
