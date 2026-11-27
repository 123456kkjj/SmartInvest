package com.grgbanking.wangdao.base.security.utils;

import cn.hutool.core.util.StrUtil;
import com.grgbanking.wangdao.base.constant.CacheConstants;
import com.grgbanking.wangdao.base.constant.Constants;
import com.grgbanking.wangdao.base.security.pojo.LoginUser;
import com.grgbanking.wangdao.utils.JwtUtil;
import com.grgbanking.wangdao.utils.RedisCache;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * @author ryan
 * @version 1.0
 * @time 2023/6/25
 */
@Component
@Slf4j
public class TokenUtil {

    // 令牌自定义标识
    @Value("${token.header}")
    private String header;

    // 令牌秘钥
    @Value("${token.secret}")
    private String secret;

    // 令牌有效期（默认30分钟）
    @Value("${token.expireTime}")
    private int expireTime;

    protected static final long MILLIS_SECOND = 1000;

    protected static final long MILLIS_MINUTE = 60 * MILLIS_SECOND;

    private static final Long MILLIS_MINUTE_TEN = 20 * 60 * 1000L;

    @Autowired
    private RedisCache redisCache;

    /**
     * 获取redis中的login对象
     *
     * @param userId
     * @return
     */
    public String getRedisTokenKey(String userId) {
        return CacheConstants.LOGIN_TOKEN_KEY + userId;

    }

    /**
     * 获取token值
     *
     * @param request
     * @return
     */
    public String getToken(HttpServletRequest request) {
        String token = request.getHeader(Constants.TOKEN);
        if (!StringUtils.hasLength(token)) {
            token = request.getParameter("token");
        }
        if (StringUtils.hasText(token) && token.startsWith(Constants.TOKEN_PREFIX)) {
            token = token.replace(Constants.TOKEN_PREFIX, "");
        }
        return token;
    }

    /**
     * 通过token获取id，通过redis中的key获取loginUser对象
     *
     * @param request
     * @return
     */
    public LoginUser getLoginUser(HttpServletRequest request) {
        String token = getToken(request);
        if (StringUtils.hasText(token)) {
            try {
                Claims claims = JwtUtil.parse(token);
                String userId = String.valueOf(claims.get(Constants.JWT_ID));
                String userKey = getRedisTokenKey(userId);
                LoginUser loginUser = redisCache.getCacheObject(userKey);
                return loginUser;
            } catch (Exception e) {

            }

        }
        return null;

    }


    /**
     * 按用户ID删除redis中的登录信息（退出登录、修改密码后强制下线）
     *
     * @param userId 用户ID
     */
    public void delLoginUserByUserId(String userId) {
        if (StringUtils.hasText(userId)) {
            redisCache.deleteObject(getRedisTokenKey(userId));
        }
    }

    /**
     * 使用JwtUtil创建token
     *
     * @param loginUser
     * @return
     */
    public String createToken(LoginUser loginUser) {
        Long id = loginUser.getUser().getId();
        Map<String, Object> map = new HashMap<>();
        // 将loginUser信息存入redis中
        refreshToken(loginUser);
        map.put(Constants.JWT_ID, id);
        String token = Constants.TOKEN_PREFIX + JwtUtil.jwt(map);
        return token;
    }

    /**
     * 设置用户身份信息
     */
    public void setLoginUser(LoginUser loginUser) {
        if (!Objects.isNull(loginUser)) {
            refreshToken(loginUser);
        }
    }

    /**
     * 验证令牌有效期，相差不足20分钟，自动刷新缓存
     * @param loginUser
     */
    public void verifyToken(LoginUser loginUser) {
        long expireTime = loginUser.getExpireTime();
        long currentTime = System.currentTimeMillis();
        if (expireTime - currentTime <= MILLIS_MINUTE_TEN) {
            refreshToken(loginUser);
        }
    }

    /**
     * 刷新令牌有效期
     *
     * @param loginUser 登录信息
     */
    public void refreshToken(LoginUser loginUser){
        loginUser.setExpireTime(System.currentTimeMillis() + expireTime * MILLIS_MINUTE);
        // 根据uuid将loginUser缓存
        String userKey = getRedisTokenKey(loginUser.getUser().getId().toString());
        redisCache.setCacheObject(userKey, loginUser, expireTime, TimeUnit.MINUTES);
    }

    /**
     * 获取redis中的验证码对象
     *
     * @param key
     * @return
     */
    private String getRedisCaptchaKey(String key) {
        return CacheConstants.CAPTCHA_CODE_KEY + key;
    }

    public void setCaptcha(String key, String captchaCode, Integer expireTime){
        String captchaKey = getRedisCaptchaKey(key);
        redisCache.setCacheObject(captchaKey, captchaCode, expireTime, TimeUnit.SECONDS);
    }

    public String getCaptcha(String key){
        if (StrUtil.isNotBlank(key)) {
            String captchaKey = getRedisCaptchaKey(key);
            String captchaCode = redisCache.getCacheObject(captchaKey);
            return captchaCode;
        }

        return null;
    }

    public void delCaptcha(String key){
        String captchaKey = getRedisCaptchaKey(key);
        redisCache.deleteObject(captchaKey);
    }

    /**
     * 获取redis中的密码错误次数对象
     * @param username
     * @return
     */
    private String getRedisPwdErrorCountKey(String username){
        return CacheConstants.PWD_ERR_CNT_KEY + username;
    }

    /**
     * 记录用户登录错误次数
     * @param username
     */
    public void addLoginErrorCount(String username){
        String reidsKey = getRedisPwdErrorCountKey(username);
        Long increment = redisCache.increment(reidsKey);
        if (increment == 1) {
            redisCache.expire(reidsKey, 60 * 5);
        }
    }

    /**
     * 清除用户登录错误计数
     * @param username
     */
    public void clearLoginErrorCount(String username){
        String reidsKey = getRedisPwdErrorCountKey(username);
        redisCache.deleteObject(reidsKey);
    }

    /**
     * 获取用户登录错误计数
     * @param username
     * @return
     */
    public int getLoginErrorCount(String username){
        String reidsKey = getRedisPwdErrorCountKey(username);
        Integer count = redisCache.getCacheObject(reidsKey);
        if (Objects.isNull(count)) {
            count = 0;
        }

        return count;
    }
}
