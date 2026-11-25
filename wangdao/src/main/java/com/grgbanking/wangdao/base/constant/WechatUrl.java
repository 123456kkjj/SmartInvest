package com.grgbanking.wangdao.base.constant;

/**
 * @Description TODO
 * @Author ranyao
 * @Date 2023-08-25 9:36
 */
public enum WechatUrl {

    JS_CODE_2_SESSION("https://api.weixin.qq.com/sns/jscode2session")
    ,GET_ACCESS_TOKEN("https://api.weixin.qq.com/cgi-bin/token")
    ,SEND_TEMPLATE_MESSAGE("https://api.weixin.qq.com/cgi-bin/message/wxopen/template/send")
    ;

    private String url;

    WechatUrl() {
    }

    WechatUrl(String url) {
        this.url = url;
    }

    public String getUrl() {
        return url;
    }

    public WechatUrl setUrl(String url) {
        this.url = url;
        return this;
    }
}
