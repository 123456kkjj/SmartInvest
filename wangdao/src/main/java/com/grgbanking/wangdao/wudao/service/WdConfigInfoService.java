package com.grgbanking.wangdao.wudao.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.grgbanking.wangdao.base.entity.RPage;
import com.grgbanking.wangdao.wudao.entity.dto.WDConfigDto;
import com.grgbanking.wangdao.wudao.entity.vo.req.*;
import com.grgbanking.wangdao.wudao.entity.vo.resp.WDConfigListResp;
import com.grgbanking.wangdao.wudao.model.WdConfigInfoPO;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 *
 */
public interface WdConfigInfoService extends IService<WdConfigInfoPO> {


    /**
     * 添加配置信息
     * @param req
     */
    void addWDConfigInfo(WDConfigAddReq req);


    /**
     * 编辑配置信息
     * @param req
     */
    void editWDConfigInfo(WDConfigEditReq req);


    /**
     * 删除配置信息
     * @param req
     */
    void deleteWDConfigInfo(WDConfigDeleteReq req);


    /**
     * 分页获取配置信息列表
     * @param req
     * @return
     */
    RPage<WDConfigListResp> getWDConfigInfoByPage(WDConfigListReq req);


    /**
     * 获取所有配置信息
     */
    List<WDConfigListResp> getAllWDConfigInfo();


    /**
     * 配置推荐问题
     */
    void configRecommendQuestion(RecommendQuestionConfigReq req);



    /**
     * 获取默认配置信息
     * @return
     */
    WDConfigListResp getDefaultConfig();




}
