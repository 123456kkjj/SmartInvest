package com.grgbanking.wangdao.service.system;

import com.grgbanking.wangdao.domain.param.login.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 微信业务接口
 * @Description TODO
 * @Author ranyao
 * @Date 2023-08-25 9:37
 */
public interface ILoginService {

    /**
     * 系统登录
     * @param loginBody
     * @param request
     * @return
     */
    String sysLogin(LoginBody loginBody, HttpServletRequest request);

    /**
     * 个人版自动登录（无需密码，用于单机版打开即用）
     */
    String personalAutoLogin(HttpServletRequest request);

    /**
     * 第三方平台登录
     */
    COPLoginResult appLogin(COPLoginBody loginBody, HttpServletRequest request);

    /**
     * 微信登录
     * @param param
     * @param request
     * @return
     */
    WXLoginResult wxLogin(WXLoginParam param, HttpServletRequest request);

    /**
     * 微信绑定
     * @param param
     * @param request
     * @return
     */
    WXBindResult wxBind(WXBindParam param, HttpServletRequest request);

    /**
     * 验证码
     * @param key
     * @param response
     * @throws IOException
     */
    void createCaptcha(String key, HttpServletResponse response) throws IOException;

    SlideData slideGet(String key);
}
