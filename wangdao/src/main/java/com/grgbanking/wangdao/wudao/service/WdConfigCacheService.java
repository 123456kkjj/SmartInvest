package com.grgbanking.wangdao.wudao.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.grgbanking.wangdao.base.entity.RPage;
import com.grgbanking.wangdao.wudao.entity.dto.WDConfigDto;
import com.grgbanking.wangdao.wudao.entity.vo.req.WDConfigAddReq;
import com.grgbanking.wangdao.wudao.entity.vo.req.WDConfigDeleteReq;
import com.grgbanking.wangdao.wudao.entity.vo.req.WDConfigEditReq;
import com.grgbanking.wangdao.wudao.entity.vo.req.WDConfigListReq;
import com.grgbanking.wangdao.wudao.entity.vo.resp.WDConfigListResp;
import com.grgbanking.wangdao.wudao.model.WdConfigInfoPO;

import java.util.List;

/**
 *
 */
public interface WdConfigCacheService {






    /**
     * 获取配置信息
     * @return
     */
    WDConfigDto getWDDefaultConfigInfo();

    /**
     * 更新配置信息
     * @return
     */
    WDConfigDto updateWDDefaultConfigInfo();

    /**
     * 根据AppId获取配置信息
     * @return
     */
    WDConfigDto getWDConfigInfoByAppId(String appId);


    /**
     * 根据AppId更新配置信息
     * @param appId
     * @return
     */
    WDConfigDto updateWDConfigInfoByAppId(String appId);


    /**
     * 删除配置信息
     * @param appId
     */
    void deleteWDConfigInfoByAppId(String appId);
}
