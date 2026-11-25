package com.grgbanking.wangdao.service.system;

import com.grgbanking.wangdao.domain.model.ApplyUser;
import com.grgbanking.wangdao.domain.param.login.WXBindParam;
import com.grgbanking.wangdao.domain.param.login.WXBindResult;
import com.grgbanking.wangdao.domain.param.login.WXLoginResult;
import com.grgbanking.wangdao.domain.param.wx.WXPhoneInfo;

/**
 * 微信业务接口
 * @Description TODO
 * @Author ranyao
 * @Date 2023-08-25 9:37
 */
public interface IWXService {

    WXPhoneInfo getPhoneNumber(String code, String openid);

    WXLoginResult loginByCode(String code);

    WXBindResult bindByPhone(WXBindParam param);

    void subscribeSend(ApplyUser apply);
}
