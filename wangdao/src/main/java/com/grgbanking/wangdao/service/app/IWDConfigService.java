package com.grgbanking.wangdao.service.app;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.grgbanking.wangdao.domain.model.AppWdConfig;
import com.grgbanking.wangdao.domain.param.app.*;

import javax.validation.constraints.NotNull;
import java.util.List;

public interface IWDConfigService extends IService<AppWdConfig> {

    /**
     * 创建
     */
    void create(WDConfigSaveReq req);

    /**
     * 删除
     * @param id 大模型id
     */
    void deleteById(@NotNull Long id);

    /**
     * 修改
     */
    void updateById(@NotNull Long id, WDConfigSaveReq req);

    /**
     * 获取当前用户可使用的列表
     * @return
     */
    List<WDConfigSimpleVO> authList();

    /**
     * 基础信息列表
     * @return
     */
    List<WDConfigSimpleVO> simpleList();

    /**
     * 分页查询大模型信息
     */
    IPage<AppWdConfig> pageQuery(WDConfigQueryReq req);


    AppWdConfig getNotNullById(Long id);

    /**
     * 详情
     * @param id
     * @return
     */
    WDConfigDetailVO detail(@NotNull Long id);

    /**
     * 获取默认模型
     * @return
     */
    WDConfigDetailVO defaultConfig();

    WDConfigRemoteDTO remoteInfo(Long id);

    /**
     * 保存悟道推荐问题配置
     * @param req
     */
    void saveRecommendQuestionConfig(RecommendQuestionSaveReq req);

    /**
     * 保存悟道推荐问题
     * @param configId 配置Id
     * @param recommendQuestionList 推荐问题列表
     */
    void addRecommendQuestion(Long configId, List<String> recommendQuestionList);

    /**
     * 获取悟道推荐问题
     * @param configId 悟道配置ID
     */
    RecommendQuestionSaveReq getRecommendQuestionConfig(Long configId);
}
