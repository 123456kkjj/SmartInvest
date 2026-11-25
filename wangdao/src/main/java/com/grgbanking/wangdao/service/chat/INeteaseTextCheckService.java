package com.grgbanking.wangdao.service.chat;

import com.grgbanking.wangdao.domain.param.textcheck.NeteaseTextCheckResponse;

/**
 * @author zting5
 * @description
 * @date 2024/8/7 15:52
 * @since
 */
public interface INeteaseTextCheckService {

    /**
     * 是否开启配置
     */
    boolean isEnabled();

    NeteaseTextCheckResponse textCheck(String content, String type);

}