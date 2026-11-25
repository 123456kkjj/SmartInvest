package com.grgbanking.wangdao.service.system.impl;

import cn.hutool.core.lang.Assert;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.grgbanking.wangdao.base.constant.AuditStatusConstant;
import com.grgbanking.wangdao.base.constant.CacheConstants;
import com.grgbanking.wangdao.base.constant.ModelTypeConstant;
import com.grgbanking.wangdao.base.constant.WechatLoginStatusConstant;
import com.grgbanking.wangdao.domain.model.ApplyUser;
import com.grgbanking.wangdao.domain.model.ChatAssistant;
import com.grgbanking.wangdao.domain.model.SysUser;
import com.grgbanking.wangdao.domain.param.login.WXBindParam;
import com.grgbanking.wangdao.domain.param.login.WXBindResult;
import com.grgbanking.wangdao.domain.param.login.WXLoginResult;
import com.grgbanking.wangdao.domain.param.wx.*;
import com.grgbanking.wangdao.mapper.ApplyUserMapper;
import com.grgbanking.wangdao.service.chat.IChatAuthService;
import com.grgbanking.wangdao.service.chat.IChatAssistantService;
import com.grgbanking.wangdao.service.system.ISysUserService;
import com.grgbanking.wangdao.service.system.IWXService;
import com.grgbanking.wangdao.utils.RedisCache;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * @Description TODO
 * @Author ranyao
 * @Date 2023-08-25 9:38
 */
@Service
@Slf4j
public class WXServiceImpl implements IWXService {

    @Value("${wx.appid}")
    private String appid;

    @Value("${wx.secret}")
    private String secret;

    @Value("${wx.template}")
    private String template;

    @Value("${spring.profiles.active}")
    private String active;

    @Autowired
    private RedisCache redisCache;
    @Resource
    private ISysUserService sysUserService;
    @Resource
    private IChatAssistantService chatModelService;
    @Resource
    private ApplyUserMapper applyUserMapper;
    @Resource
    private IChatAuthService chatAuthService;

    private String getWechatToken () {

        String redidsKey = CacheConstants.WX_ACCESS_TOKEN_KEY + active;

        String accessToken = redisCache.getCacheObject(redidsKey);
        if (StringUtils.isNotBlank(accessToken)) {
            return accessToken;
        }

        for (int i = 0; i < 3; i++) {
            String url = "https://api.weixin.qq.com/cgi-bin/token?grant_type=client_credential&appid=" + appid +"&secret=" + secret;
            try {
                log.info("[微信] 获取token ===> {}",  url);
                String rest = HttpUtil.get(url);
                log.info("[微信] 获取token <=== {}：\r{}",  url, rest);

                WXTokenResponse weChatToken = JSON.parseObject(rest, WXTokenResponse.class);
                if (weChatToken.getErrcode() == null || weChatToken.getErrcode().equals(0)) {
                    accessToken = weChatToken.getAccess_token();
                    redisCache.setCacheObject(redidsKey, accessToken, weChatToken.getExpires_in() - 10, TimeUnit.SECONDS);
                    break;
                }
            } catch (Exception e) {
                log.error("[微信] 获取token请求失败", e);
            }
        }

        return accessToken;
    }

    public WXPhoneInfo getPhoneNumber(String code, String openid) {
        String wechatToken = getWechatToken();
        Assert.notBlank(wechatToken, "微信服务异常，请重试");

        String redisKey = CacheConstants.WX_OPENID_PHONE_KEY + openid;
        WXPhoneInfo phoneInfo = null;
        try {
            phoneInfo = redisCache.getCacheObject(redisKey);
            if (Objects.nonNull(phoneInfo)) {
                return phoneInfo;
            }
        } catch (Exception e) {
            log.error("[微信] 获取手机缓存失败, openid:{}", openid, e);
        }

        String url = "https://api.weixin.qq.com/wxa/business/getuserphonenumber?access_token=" +  wechatToken;
        try {
            HashMap<String, String> map = new HashMap<>();
            map.put("code", code);

            log.info("[微信] 获取手机 [{}] ===> {}", code, url);
            String rest = HttpUtil.post(url, JSON.toJSONString(map));
            log.info("[微信] 获取手机 [{}] <=== {}：\r{}", code, url, rest);

            WXPhoneResponse weChatSession = JSON.parseObject(rest, WXPhoneResponse.class);
            Assert.isTrue(weChatSession.getErrcode() == null || weChatSession.getErrcode().equals(0), weChatSession.getErrmsg());

            phoneInfo = weChatSession.getPhone_info();
            redisCache.setCacheObject(redisKey, phoneInfo);
            return phoneInfo;
        } catch (Exception e) {
            log.error("[微信] 获取手机请求异常， openid:{}", openid, e);
            Assert.isTrue(false, "服务异常，请重试");
        }

        return null;
    }

    // 前端通过code获取微信session信息
    public WXLoginResponse code2Session(String code) {

        String url = "https://api.weixin.qq.com/sns/jscode2session?appid=" + appid + "&secret=" + secret + "&js_code=" + code + "&grant_type=authorization_code";
        try {
            log.info("[微信] 获取session [{}] ===> {}", code, url);
            String rest = HttpUtil.get(url);
            log.info("[微信] 获取session [{}] <=== {}：\r{}", code, url, rest);
            WXLoginResponse loginResponse = JSON.parseObject(rest, WXLoginResponse.class);

            Assert.isTrue(loginResponse.getErrcode() == null || loginResponse.getErrcode().equals(0), loginResponse.getErrmsg());

            return loginResponse;
        } catch (Exception e) {
            log.error("[微信] 获取session请求错误：{}", code, e);
            Assert.isTrue(false, e.getMessage());
        }

        return null;
    }

    public WXLoginResult loginByCode(String code){
        WXLoginResponse loginResponse = code2Session(code);
        String openid = loginResponse.getOpenid();

        SysUser sysUser = sysUserService.getOne(Wrappers.<SysUser>lambdaQuery()
                .eq(SysUser::getDataIdentify, openid)
        );

        WXLoginResult result = new WXLoginResult();
        result.setOpenid(openid);

        WechatLoginStatusConstant loginStatus = WechatLoginStatusConstant.NO_APPLY;
        if (Objects.nonNull(sysUser)) {

            List<ChatAssistant> modelList = chatModelService.getByModelType(ModelTypeConstant.COMMON.getValue());
            Long assistantId = Optional.ofNullable(modelList)
                    .flatMap(l -> l.stream().findFirst()).map(ChatAssistant::getId).orElse(null);
            chatAuthService.saveUserAuth(sysUser.getId(), assistantId);

            result.setSysUser(sysUser);
            loginStatus = WechatLoginStatusConstant.PASSED;
        } else {
            ApplyUser apply = applyUserMapper.selectOne(Wrappers.<ApplyUser>lambdaQuery()
                    .eq(ApplyUser::getOpenId, openid)
                    .orderByDesc(ApplyUser::getCreateTime)
                    .last("limit 1")
            );

            if (Objects.nonNull(apply)) {
                result.setApplyInfo(apply);

                Integer auditStatus = apply.getAuditStatus();
                if (auditStatus == 0) {
                    loginStatus = WechatLoginStatusConstant.AUDITING;
                } else if (auditStatus == 2) {
                    loginStatus = WechatLoginStatusConstant.NO_PASS;
                    result.setMsg(apply.getRemark());
                }
            }
        }
        result.setStatus(loginStatus.getValue());

        log.info("[微信] 登录：code：{}, openid：{}, status:{}", code, openid, loginStatus.getValue());
        return result;
    }

    public WXBindResult bindByPhone(WXBindParam param){
        String openid = param.getOpenid();

        WXPhoneInfo phoneInfo = this.getPhoneNumber(param.getPhoneCode(), openid);
        Assert.notNull(phoneInfo, "手机号获取失败");

        WXBindResult result = new WXBindResult();
        result.setOpenid(openid);

        String phoneNumber = phoneInfo.getPurePhoneNumber();
        SysUser sysUser = sysUserService.selectUserByPhone(phoneNumber);
        if (Objects.nonNull(sysUser)) {
            sysUserService.update(Wrappers.<SysUser>lambdaUpdate()
                    .set(SysUser::getDataIdentify, openid)
                    .eq(SysUser::getId, sysUser.getId())
            );
            result.setSysUser(sysUser);
            result.setStatus(1);
        } else {
            result.setPhoneNumber(phoneNumber);
            result.setStatus(0);
        }

       return result;
    }

    /**
     * 发送订阅消息
     */
    @Async
    public void subscribeSend(ApplyUser apply) {
        Long applyId = apply.getId();

        String wechatToken = getWechatToken();
        if (Objects.isNull(apply.getNoticeFlag()) || ! apply.getNoticeFlag()) {
            log.info("[微信] 申请{} 不发送通知", applyId);
            return;
        }

        String remark = apply.getRemark();
        AuditStatusConstant auditStatusConstant = AuditStatusConstant.valueOf(apply.getAuditStatus()).get();
        if (StringUtils.isBlank(remark)) {
            remark = "无";
        }
        String env = "formal";
        Integer applyEnv = apply.getApplyEnv();
        if (Objects.isNull(applyEnv) || applyEnv.equals(3)) {
            env = "formal";
        } else if (applyEnv.equals(1)) {
            env = "developer";
        } else if (applyEnv.equals(2)) {
            env = "trial";
        }

        String requestResult = null;
        String url = "https://api.weixin.qq.com/cgi-bin/message/subscribe/send?access_token=" +  wechatToken;
        try {
            Assert.notBlank(wechatToken, "获取accessToken失败");

            WXSubscribeRequest request = new WXSubscribeRequest();
            request.setPage("pages/login/index");
            request.setTemplate_id(template);
            request.setTouser(apply.getOpenId());
            request.setData(new WXSubscribeData(apply.getUsername(), apply.getCompany(), auditStatusConstant.getDesc(), remark));
            request.setMiniprogram_state(env);
            String requestJson = JSON.toJSONString(request);

            log.info("[微信] 发送订阅消息 ===> {}：\r{}", url, requestJson);
            requestResult = HttpUtil.post(url, requestJson);
            log.info("[微信] 发送订阅消息 <=== {}：\r{}", url, requestResult);

            WXBaseResponse wxResponse = JSON.parseObject(requestResult, WXBaseResponse.class);
            Assert.isTrue(wxResponse.getErrcode() == null || wxResponse.getErrcode().equals(0), wxResponse.getErrmsg());

        } catch (Exception e) {
            log.error("[微信] 发送订阅消息， openid:{}", apply.getOpenId(), e);
        }

        try {
            applyUserMapper.update(null, Wrappers.<ApplyUser>lambdaUpdate()
                    .set(ApplyUser::getNoticeResult, requestResult)
                    .eq(ApplyUser::getId, applyId)
            );
        } catch (Exception e) {
            log.error("[微信] 保存发送订阅消息结果失败：{}", applyId, e);
        }
    }
}