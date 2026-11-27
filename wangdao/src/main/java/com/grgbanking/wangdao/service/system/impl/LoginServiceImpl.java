package com.grgbanking.wangdao.service.system.impl;

import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.CircleCaptcha;
import cn.hutool.core.lang.Assert;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.grgbanking.wangdao.base.config.AppProperties;
import com.grgbanking.wangdao.base.config.CaptchaProperties;
import com.grgbanking.wangdao.base.constant.*;
import com.grgbanking.wangdao.base.exception.BaseException;
import com.grgbanking.wangdao.base.license.LicenseService;
import com.grgbanking.wangdao.base.license.LicenseStatus;
import com.grgbanking.wangdao.base.security.AuthenticationContextHolder;
import com.grgbanking.wangdao.base.security.pojo.LoginUser;
import com.grgbanking.wangdao.base.security.utils.TokenUtil;
import com.grgbanking.wangdao.domain.model.ChatAssistant;
import com.grgbanking.wangdao.domain.model.SysLoginLog;
import com.grgbanking.wangdao.domain.model.SysUser;
import com.grgbanking.wangdao.domain.param.login.*;
import com.grgbanking.wangdao.domain.param.user.SaveSysUserModel;
import com.grgbanking.wangdao.service.chat.IChatAssistantService;
import com.grgbanking.wangdao.service.chat.IChatAuthService;
import com.grgbanking.wangdao.service.system.ILoginService;
import com.grgbanking.wangdao.service.system.ISysLoginLogService;
import com.grgbanking.wangdao.service.system.ISysUserService;
import com.grgbanking.wangdao.service.system.IWXService;
import com.grgbanking.wangdao.utils.AESUtils;
import com.grgbanking.wangdao.utils.COPRSAUtils;
import com.grgbanking.wangdao.utils.CaptchaImageUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import java.util.concurrent.CompletableFuture;


/**
 * @author ryan
 * @version 1.0
 * @time 2023/6/25
 */
@Service
@Slf4j
public class LoginServiceImpl implements ILoginService {

    @Resource
    private AuthenticationManager authenticationManager;
    @Resource
    private ISysUserService sysUserService;
    @Resource
    private ISysLoginLogService sysLoginLogService;
    @Resource
    private IChatAssistantService chatModelService;
    @Resource
    private IWXService wxService;
    @Resource
    private TokenUtil tokenUtil;
    @Resource
    private IChatAuthService chatAuthService;
    @Resource
    private AppProperties appProperties;
    @Resource
    private LicenseService licenseService;

    @Override
    public String sysLogin(LoginBody loginBody, HttpServletRequest request){
        SysLoginLog loginLog = new SysLoginLog(LoginStatus.SUCCESS, LoginWay.PC, request.getRemoteAddr(), "电脑登录");

        String username = loginBody.getUsername();
        String password = loginBody.getPassword();
        String key = loginBody.getKey();
        String captcha = loginBody.getCaptcha();
        int type = loginBody.getType();

        loginLog.setUsername(username);

        if (type == 0) {
            // 校验验证码
            this.checkCaptcha(key, captcha);
        } else {
            // 校验滑动码
            this.slideLogin(key, captcha);
        }

        // 登录次数限制
        String limitStr = loginErrorCheck(username);

        String token;
        try {
            // 密码解码
            String decryptPwd = AESUtils.decrypt(password, key);
            Assert.notBlank(decryptPwd, "账号或密码错误");

            UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(username, decryptPwd);
            AuthenticationContextHolder.setContext(authenticationToken);
            // 该方法会去调用UserDetailsServiceImpl.loadUserByUsername
            Authentication authenticate = authenticationManager.authenticate(authenticationToken);

            // 清除登录计数
            tokenUtil.clearLoginErrorCount(username);

            LoginUser loginUser = (LoginUser)authenticate.getPrincipal();
            // 生成Token,将token存入redis中
            token = tokenUtil.createToken(loginUser);

            loginLog.setCreateId(loginUser.getUser().getId());
            log.info("{} 登录成功", username);
        } catch (Exception e) {
            // 登录错误计数
            tokenUtil.addLoginErrorCount(username);
            loginLog.setStatus(LoginStatus.FAILURE).setRemark(e.getMessage());
            // 异常处理
            if (e instanceof BadCredentialsException){
                throw new BaseException(ErrorCode.ACCOUNT_PASSWORD_ERROR,"账号或密码错误"+ limitStr);
            }else {
                throw new BaseException(e.getMessage() + limitStr);
            }
        } finally {
            // 记录到日志
            recordLoginInfo(loginLog);
        }

        return token;
    }

    @Override
    public String personalAutoLogin(HttpServletRequest request) {
        if (appProperties == null || !appProperties.personalMode()) {
            throw new BaseException("当前非个人版，不提供自动登录");
        }
        LicenseStatus license = licenseService.status();
        if (license != null && (LicenseService.STATE_EXPIRED.equals(license.getState())
                || LicenseService.STATE_INVALID.equals(license.getState()))) {
            throw new BaseException("软件未激活或授权已过期，请先激活");
        }
        String username = appProperties.getPersonalUsername();
        SysUser user = sysUserService.selectUserByUserName(username);
        if (user == null) {
            throw new BaseException("个人版内置账号不存在：" + username);
        }
        LoginUser loginUser = new LoginUser(user);
        String token = tokenUtil.createToken(loginUser);

        SysLoginLog loginLog = new SysLoginLog(LoginStatus.SUCCESS, LoginWay.PC,
                request.getRemoteAddr(), "个人版自动登录");
        loginLog.setUsername(username);
        loginLog.setCreateId(user.getId());
        recordLoginInfo(loginLog);
        log.info("个人版自动登录：{}", username);
        return token;
    }

    public COPLoginResult appLogin(COPLoginBody loginBody, HttpServletRequest request){
        String loginToken = loginBody.getToken();
        String loginModel = loginBody.getModelCode();

        COPLoginResult result = new COPLoginResult();

        String from = Optional.ofNullable(request.getAttribute("_from")).map(Objects::toString).orElse("COP");
        UserDataSourceConstant userDataSource =  Optional.ofNullable(UserDataSourceConstant.nameOf(from)).orElse(UserDataSourceConstant.COP);

        SysLoginLog loginLog = new SysLoginLog(LoginStatus.SUCCESS, userDataSource.getValue(), request.getRemoteAddr(), userDataSource.getName() + "登录");

        String token = null;
        try {
            // OA登录的默认用户信息
            String json = Optional.ofNullable(request.getAttribute("_json")).map(Objects::toString).orElse("");
            if (UserDataSourceConstant.OA.getName().equals(from)) {
                if (Objects.nonNull(loginToken)) {
                    json = COPRSAUtils.decryptByPrivate(loginToken);
                }
            } else if (UserDataSourceConstant.HUB.getName().equals(from)) {
                //中台登录
                json = AESUtils.decrypt(loginToken, AESUtils.DEFAULT_KEY);
            } else {
                // 非OA登录
                json = COPRSAUtils.decryptByPrivate(loginToken);
            }
            JSONObject jsonObject = JSON.parseObject(json);
            String loginName = jsonObject.getString("loginName");
            String userName = jsonObject.getString("userName");
            String mobilePhone = jsonObject.getString("mobilePhone");
            String userCode = jsonObject.getString("userCode");
            Integer userType = jsonObject.getInteger("userType");
            Long tenantId = TenantConstants.defaultTenantId;
            Assert.notBlank(loginName, "用户信息错误");

            userName = StringUtils.isNotBlank(userName) ? userName : loginName;

            if (UserDataSourceConstant.OA.getName().equals(from)) {
                if (Objects.isNull(loginModel)) {
                    loginModel = jsonObject.getString("loginModel");;
                }
            } else if (UserDataSourceConstant.HUB.getName().equals(from)) {
                tenantId = jsonObject.getLong("tenantId");
                Assert.notNull(tenantId, "未正确获取账户信息");
                loginName = loginName + "@hub_" + tenantId;
            }

            // 设置助手权限
            Long assistantId = null;
            if (UserDataSourceConstant.COP.getName().equals(from)) {
                List<ChatAssistant> list = chatModelService.getByModelType(ModelTypeConstant.LEGAL.getValue());
                assistantId = Optional.ofNullable(list)
                        .flatMap(l -> l.stream().findFirst()).map(ChatAssistant::getId).orElse(null);
            } else if (StringUtils.isNotBlank(loginModel)) {
                ChatAssistant model = chatModelService.getOne(Wrappers.<ChatAssistant>lambdaQuery().eq(ChatAssistant::getModelCode, loginModel));
                assistantId = Optional.ofNullable(model).map(ChatAssistant::getId).orElse(null);
            }

            // 用户等级
            short herarchy = 0;
            if(Objects.nonNull(userType)){
                switch (userType){
                    case 0:
                        herarchy=(short) 1;
                        break;
                    case 1:
                        herarchy=(short) 100;
                        break;
                    default:
                        herarchy=(short) 0;
                }
            }

            SysUser sysUser = sysUserService.selectUserByUserName(loginName);
            if (Objects.isNull(sysUser)) {
                SaveSysUserModel saveSysUserModel = new SaveSysUserModel();
                saveSysUserModel.setUsername(loginName).setPassword(loginName)
                        .setNickName(userName).setWorkNum(userCode)
                        .setPhone(mobilePhone)
                        .setHierarchy(herarchy)
                        .setTenantId(tenantId)
                        .setDataSource(loginLog.getWay());
                sysUser = sysUserService.saveSysUser(saveSysUserModel);

            } else {

                if (!sysUser.getHierarchy().equals(herarchy)){
                    sysUser.setHierarchy(herarchy);
                    SaveSysUserModel saveSysUserModel = new SaveSysUserModel();
                    BeanUtils.copyProperties(sysUser,saveSysUserModel);
                    sysUserService.updateSysUser(sysUser.getId(), saveSysUserModel);
                }
            }

            // 检查用户是否拥有该助手权限，无则新建
            chatAuthService.saveUserAuth(sysUser.getId(), assistantId);

            LoginUser loginUser = new LoginUser(sysUser);

            // 生成Token,将token存入redis中
            token = tokenUtil.createToken(loginUser);
            loginLog.setUsername(sysUser.getUsername()).setCreateId(sysUser.getId());

            result.setToken(token);
            result.setExpireTime(loginUser.getExpireTime());
        } catch (Exception e) {
            log.error("[{}登录] 操作失败", from);
            loginLog.setStatus(LoginStatus.FAILURE).setRemark(from + "登录：" +e.getMessage());
            throw new BaseException(e.getMessage());
        } finally {
            // 记录到日志
            recordLoginInfo(loginLog);
        }
        return result;
    }

    @Override
    public WXLoginResult wxLogin(WXLoginParam param, HttpServletRequest request){
        String code = param.getCode();
        WXLoginResult result = null;

        SysLoginLog loginLog = new SysLoginLog(LoginStatus.SUCCESS, LoginWay.WECHAT, request.getRemoteAddr(), "微信登录");
        try {
            result = wxService.loginByCode(code);

            loginLog.setUsername(result.getOpenid());

            SysUser sysUser = result.getSysUser();
            if (Objects.nonNull(sysUser)) {
                LoginUser loginUser = new LoginUser(sysUser);

                // 生成Token,将token存入redis中
                String token = tokenUtil.createToken(loginUser);
                result.setToken(token);

                loginLog.setUsername(sysUser.getUsername()).setCreateId(sysUser.getId());
            }

        } catch (Exception e) {
            log.error("[微信登录] 操作失败");
            loginLog.setStatus(LoginStatus.FAILURE).setRemark("微信登录：" +e.getMessage());
            throw new BaseException(e.getMessage());
        } finally {
            // 记录到日志
            recordLoginInfo(loginLog);
        }

        return result;
    }

    @Override
    public WXBindResult wxBind(WXBindParam param, HttpServletRequest request){

        SysLoginLog loginLog = new SysLoginLog(LoginStatus.SUCCESS, LoginWay.WECHAT, request.getRemoteAddr(), "微信绑定");

        WXBindResult result = null;
        try {
            result = wxService.bindByPhone(param);

            loginLog.setUsername(result.getOpenid());

            SysUser sysUser = result.getSysUser();
            if (Objects.nonNull(sysUser)) {
                LoginUser loginUser = new LoginUser(sysUser);

                // 生成Token,将token存入redis中
                String token = tokenUtil.createToken(loginUser);
                result.setToken(token);
                loginLog.setUsername(sysUser.getUsername()).setCreateId(sysUser.getId());
            }

        } catch (Exception e) {
            log.error("[微信绑定] 操作失败");
            loginLog.setStatus(LoginStatus.FAILURE).setRemark("微信绑定："+e.getMessage());
            throw new BaseException(e.getMessage());
        } finally {
            // 记录到日志
            recordLoginInfo(loginLog);
        }

        return result;
    }

    private void recordLoginInfo(SysLoginLog sysLoginLog){
        if (Objects.isNull(sysLoginLog) || Objects.isNull(sysLoginLog.getStatus()) || Objects.isNull(sysLoginLog.getWay())) {
            return;
        }
        CompletableFuture.runAsync(() -> {
            try {
                sysLoginLogService.save(sysLoginLog);
            } catch (Exception e) {
                log.error("保存登录日志失败");
            }
        });
    }

    @Override
    public void createCaptcha(String key, HttpServletResponse response) throws IOException {
        Assert.notBlank(key, "验证码key不能为空");

        // 利用 hutool 工具，生成验证码图片资源
        CircleCaptcha captcha = CaptchaUtil.createCircleCaptcha(CaptchaProperties.width, CaptchaProperties.height, CaptchaProperties.length, 10);

        tokenUtil.setCaptcha(key, captcha.getCode(), CaptchaProperties.time.intValue());

        response.setContentType(MediaType.IMAGE_PNG_VALUE);
        response.setHeader(HttpHeaders.PRAGMA, "No-cache");
        response.setHeader(HttpHeaders.CACHE_CONTROL, "No-cache");
        response.setDateHeader(HttpHeaders.EXPIRES, 0L);

        captcha.write(response.getOutputStream());
    }

    public void checkCaptcha(String key, String value) {

        String captchaCode = tokenUtil.getCaptcha(key);

        Assert.notBlank(value, "请输入验证码");

        Assert.notBlank(captchaCode, "验证码已过期");

        Assert.isTrue(captchaCode.equalsIgnoreCase(value), "验证码不正确");
    }

    public SlideData slideGet(String key) {
        Assert.notBlank(key, "验证码key不能为空");

        // 生成随机位置和背景图
        int target = new Random().nextInt(200) + 50; // 50-250之间的随机位置
        String backgroundImage = CaptchaImageUtils.generateBase64BackgroundImage();
        String cutoutImage = CaptchaImageUtils.generateBase64CutoutImage(target);
        String encryptedPosition = CaptchaImageUtils.encryptPosition(target, key);

        // 存入缓存，设置过期时间
        String redisKey = "slide-check-" + key;
        tokenUtil.setCaptcha(redisKey, target + "", CaptchaProperties.time.intValue());

        return new SlideData(backgroundImage, cutoutImage, key, encryptedPosition);
    }

    public void slideLogin(String key, String captcha) {

        String encryptKey = AESUtils.encrypt(key, key);
        Assert.isTrue(captcha.equals(encryptKey), "请通过滑动码验证");

     /*   String redisKey = "slide-check-" + key;
        String targetValue = tokenUtil.getCaptcha(redisKey);
        Assert.notBlank(targetValue, "验证码已过期");

        // 验证滑动位置是否匹配（允许一定误差）
        Integer target = Integer.valueOf(targetValue);
        Integer position = Integer.valueOf(captcha);

        Assert.isTrue(Math.abs(position - target) < 5, "验证码错误");
        tokenUtil.delCaptcha(redisKey)*/;
    }


    private String loginErrorCheck(String username) {
        // 登录次数限制
        long totalErrorCount = 10L;
        long pwdErrorCount = tokenUtil.getLoginErrorCount(username);
        long availableCount = totalErrorCount - pwdErrorCount;
        String limitStr = "";
        if (availableCount <= 5) {
            limitStr = "， "+availableCount+"次登录错误后账户将被限制。";
        }
        log.info("{} 登录错误次数：{}", username, pwdErrorCount);
        Assert.isTrue(pwdErrorCount < totalErrorCount, "账户限制中，请5分钟后再试");
        return limitStr;
    }
}