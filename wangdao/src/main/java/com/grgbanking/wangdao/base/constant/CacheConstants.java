package com.grgbanking.wangdao.base.constant;

/**
 * 缓存的key 常量
 * @author ryan
 * @version 1.0
 * @time 2023/6/25
 */
public class CacheConstants
{
    /**
     * 登录用户 redis key
     */
    public static final String LOGIN_TOKEN_KEY = "login_tokens:";

    /**
     * 验证码 redis key
     */
    public static final String CAPTCHA_CODE_KEY = "captcha_codes:";

    /**
     * 参数管理 cache key
     */
    public static final String SYS_CONFIG_KEY = "sys_config:";

    /**
     * 字典管理 cache key
     */
    public static final String SYS_DICT_KEY = "sys_dict:";

    /**
     * 防重提交 redis key
     */
    public static final String REPEAT_SUBMIT_KEY = "repeat_submit:";

    /**
     * 限流 redis key
     */
    public static final String RATE_LIMIT_KEY = "rate_limit:";

    /**
     * 登录账户密码错误次数 redis key
     */
    public static final String PWD_ERR_CNT_KEY = "pwd_err_cnt:";

    /**
     * 微信接口通行凭证
     */
    public static final String WX_ACCESS_TOKEN_KEY = "WX_ACCESS_TOKEN:";

    /**
     * 微信用户手机号
     */
    public static final String WX_OPENID_PHONE_KEY = "WX_OPENID_PHONE:";

    /**
     * 防表单重复提交 redis key
     */
    public static final String PREVENT_DUPLICATION_PREFIX = "PREVENT_DUPLICATION_PREFIX:";

    public static final String FILE_CONTENT_PREFIX = "File_content_";

}
