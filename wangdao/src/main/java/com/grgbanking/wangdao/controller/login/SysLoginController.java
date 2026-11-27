package com.grgbanking.wangdao.controller.login;

import com.grgbanking.wangdao.base.constant.Constants;
import com.grgbanking.wangdao.base.constant.UserDataSourceConstant;
import com.grgbanking.wangdao.base.entity.R;
import com.grgbanking.wangdao.domain.param.login.COPLoginBody;
import com.grgbanking.wangdao.domain.param.login.COPLoginResult;
import com.grgbanking.wangdao.domain.param.login.LoginBody;
import com.grgbanking.wangdao.domain.param.login.SlideData;
import com.grgbanking.wangdao.service.system.ILoginService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * @author ryan
 * @version 1.0
 * @time 2023/6/25
 */
@Api(tags = "系统 - 登录")
@RestController
public class SysLoginController {

    @Autowired
    private ILoginService loginService;

    @ApiOperation("登录接口")
    @PostMapping("/login")
    public R login(@RequestBody @Valid LoginBody loginBody, HttpServletRequest request){
        String token = loginService.sysLogin(loginBody, request);
        Map<String, Object> map = new HashMap<>();
        map.put(Constants.TOKEN,token);
        return R.ok(map,"登录成功");
    }

    @ApiOperation("个人版自动登录")
    @PostMapping("/app/auto-login")
    public R personalAutoLogin(HttpServletRequest request){
        String token = loginService.personalAutoLogin(request);
        Map<String, Object> map = new HashMap<>();
        map.put(Constants.TOKEN,token);
        return R.ok(map,"登录成功");
    }

    @ApiOperation("验证码接口")
    @GetMapping("/captcha")
    public void captcha(@RequestParam String key, HttpServletResponse response) throws IOException {
        loginService.createCaptcha(key, response);
    }

    @ApiOperation("滑动码获取")
    @GetMapping("/slide")
    public R<SlideData> slide(@RequestParam String key) {
        return R.ok(loginService.slideGet(key));
    }

    @ApiOperation("COP平台登录")
    @PostMapping(value = "/appLogin")
    public R<COPLoginResult> appLogin(@RequestBody @Valid COPLoginBody loginBody, HttpServletRequest request){
        COPLoginResult result = loginService.appLogin(loginBody, request);
        return R.ok(result,"登录成功");
    }

    @ApiOperation("中台平台登录")
    @PostMapping(value = "/hubLogin")
    public R<COPLoginResult> hubLogin(@RequestBody @Valid COPLoginBody loginBody, HttpServletRequest request){
        request.setAttribute("_from", UserDataSourceConstant.HUB.getName());
        COPLoginResult result = loginService.appLogin(loginBody, request);
        return R.ok(result,"登录成功");
    }

    @ApiOperation("OA平台登录")
    @PostMapping(value = "/oaLogin")
    public R<COPLoginResult> oaLogin(@RequestBody(required = false) COPLoginBody loginBody, HttpServletRequest request){
        loginBody = Optional.ofNullable(loginBody).orElse(new COPLoginBody());
        String json = "{\"loginName\":\"OA_USER\",\"userName\":\"OA_USER\",\"mobilePhone\":\"-\",\"userCode\":\"-\",\"loginModel\":\"gzgov\"}";
        request.setAttribute("_from", UserDataSourceConstant.OA.getName());
        request.setAttribute("_json", json);
        COPLoginResult result = loginService.appLogin(loginBody, request);
        return R.ok(result,"登录成功");
    }
}
