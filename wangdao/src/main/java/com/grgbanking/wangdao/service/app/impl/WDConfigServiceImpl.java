package com.grgbanking.wangdao.service.app.impl;

import cn.hutool.core.lang.Assert;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import com.grgbanking.wangdao.base.config.SystemUserConfig;
import com.grgbanking.wangdao.base.constant.AppTypeConstants;
import com.grgbanking.wangdao.base.constant.WDRecommendQuestionTypeConstant;
import com.grgbanking.wangdao.base.security.AuthenticationContextHolder;
import com.grgbanking.wangdao.base.security.pojo.LoginUser;
import com.grgbanking.wangdao.converter.AppWDConfigConverter;
import com.grgbanking.wangdao.domain.model.AppRecommendQuestion;
import com.grgbanking.wangdao.domain.model.AppWdConfig;
import com.grgbanking.wangdao.domain.model.SysUser;
import com.grgbanking.wangdao.domain.param.app.*;
import com.grgbanking.wangdao.mapper.AppRecommendQuestionMapper;
import com.grgbanking.wangdao.mapper.AppWDConfigMapper;
import com.grgbanking.wangdao.service.app.IWDConfigService;
import com.grgbanking.wangdao.service.system.ISysRoleAppService;
import com.grgbanking.wangdao.wudao.enums.RecommendQuestionTypeEnum;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class WDConfigServiceImpl extends ServiceImpl<AppWDConfigMapper, AppWdConfig>
        implements IWDConfigService {

    private final AppWDConfigConverter baseConvert;
    private final SystemUserConfig systemUserConfig;
    private final ISysRoleAppService sysRoleAppService;
    private final AppRecommendQuestionMapper recommendQuestionMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(WDConfigSaveReq request) {
        // 数据校验
        this.saveValidate(null, request);
        // 配置默认推荐问题 【推荐问题类型未配置】
        if (request.getRecommendQuestionType() == null
                || request.getRecommendQuestionType().equals(RecommendQuestionTypeEnum.NO_CONFIG.getCode())) {
            request.setRecommendQuestionFlag(true);
            request.setRecommendQuestionType(RecommendQuestionTypeEnum.CALL_WUDAO.getCode());
        }
        AppWdConfig entity = baseConvert.saveRequestToEntity(request);
        boolean save = this.save(entity);

        Assert.isTrue(save, "保存模型失败");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateById(Long id, WDConfigSaveReq request) {
        // 检查数据记录是否存在
        AppWdConfig entity = this.getNotNullById(id);
        // 数据校验
        this.saveValidate(id, request);
        this.baseConvert.updateRequestToEntity(request, entity);
        boolean update = this.updateById(entity);

        Assert.isTrue(update,"修改失败");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteById(Long id) {
        // 检查数据记录是否存在
        AppWdConfig entity = this.getNotNullById(id);
        Assert.isFalse(entity.isDefaultKey(), "默认项不可删除");

        this.removeById(id);

        // 删除模型-角色权限关联
        sysRoleAppService.deleteByAppId(id, AppTypeConstants.WUDAO.getValue());
    }


    @Override
    public List<WDConfigSimpleVO> simpleList() {
        LambdaQueryWrapper<AppWdConfig> queryWrapper = Wrappers.<AppWdConfig>lambdaQuery().orderByAsc(AppWdConfig::getOrderNum);
        return baseConvert.entitiesToSimpleList(this.list(queryWrapper));
    }

    @Override
    public List<WDConfigSimpleVO> authList() {
        List<WDConfigSimpleVO> resultList = Lists.newArrayList();
        LoginUser loginUser = AuthenticationContextHolder.getLoginUser();
        if (Objects.isNull(loginUser)) {
            return resultList;
        }

        SysUser user = loginUser.getUser();
        String username = user.getUsername();
        LambdaQueryWrapper<AppWdConfig> queryWrapper = Wrappers.<AppWdConfig>lambdaQuery().orderByAsc(AppWdConfig::getOrderNum);
        if (! systemUserConfig.getAdminUser().equals(username)) {

            // 获取用户可使用的模型id列表
            Set<Long> botIds = sysRoleAppService.getUserAuth(user.getId(), AppTypeConstants.WUDAO.getValue());
            if (CollectionUtils.isEmpty(botIds)) {
                return resultList;
            }
            queryWrapper.in(AppWdConfig::getId, botIds);
        }

        resultList = baseConvert.entitiesToSimpleList(this.list(queryWrapper));

        return resultList;
    }

    @Override
    public IPage<AppWdConfig> pageQuery(WDConfigQueryReq request) {
        Page<AppWdConfig> page = new Page<>(request.getPageNo(), request.getPageSize());

        IPage<AppWdConfig> result = this.baseMapper.selectPage(page, Wrappers.<AppWdConfig>lambdaQuery()
                .like(StringUtils.isNotBlank(request.getAppName()), AppWdConfig::getAppName, request.getAppName())
                .like(StringUtils.isNotBlank(request.getAppid()), AppWdConfig::getAppid, request.getAppid())
                .orderByAsc(AppWdConfig::getOrderNum)
        );

        return result;
    }

    @Override
    public WDConfigDetailVO detail(Long id) {
        AppWdConfig entity = this.getNotNullById(id);
        WDConfigDetailVO detail = baseConvert.entityToDetailVO(entity);

        this.initRecommendQuestion(detail);
        return detail;
    }

    @Override
    public WDConfigDetailVO defaultConfig() {
        AppWdConfig entity = this.getOne(Wrappers.<AppWdConfig>lambdaQuery().eq(AppWdConfig::isDefaultKey, Boolean.TRUE).last("limit 1"));
        WDConfigDetailVO detail = baseConvert.entityToDetailVO(entity);
        this.initRecommendQuestion(detail);
        return detail;
    }

    @Override
    public WDConfigRemoteDTO remoteInfo(Long id) {
        AppWdConfig entity = this.getNotNullById(id);

        WDConfigRemoteDTO remote = new WDConfigRemoteDTO();
        remote.setAppid(entity.getAppid());
        remote.setAccessKey(entity.getAccessKey());
        remote.setSecretKey(entity.getSecretKey());
        remote.setServerUrl(entity.getServerUrl());

        return remote;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void saveRecommendQuestionConfig(RecommendQuestionSaveReq req) {
        AppWdConfig entity = this.getNotNullById(req.getConfigId());
        entity.setRecommendQuestionFlag(req.isRecommendQuestionFlag());
        if (req.isRecommendQuestionFlag()) {
            // 配置推荐问题类型
            entity.setRecommendQuestionType(req.getRecommendQuestionType());
            if (req.getRecommendQuestionType().equals(WDRecommendQuestionTypeConstant.LOCAL_CONFIG.getCode())) {
                // 设置本地推荐问题列表
                addRecommendQuestion(req.getConfigId(), req.getRecommendQuestionList());
            } else if (req.getRecommendQuestionType().equals(WDRecommendQuestionTypeConstant.CALL_SERVICE.getCode())) {
                entity.setRecommendQuestionUrl(req.getRecommendQuestionUrl());
            }
        }

        this.updateById(entity);
    }

    @Override
    public void addRecommendQuestion(Long configId, List<String> recommendQuestionList) {
        AppWdConfig entity = this.getNotNullById(configId);

        // 先删除原有的推荐问题列表
        recommendQuestionMapper.deleteByConfigId(configId);

        // 如果推荐问题列表为空
        if (recommendQuestionList.isEmpty()) {
            return;
        }

        // 添加新增的推荐问题列表
        for (String question : recommendQuestionList) {
            AppRecommendQuestion appRecommendQuestion = new AppRecommendQuestion();
            appRecommendQuestion.setQuestion(question);
            appRecommendQuestion.setConfigId(entity.getId());
            recommendQuestionMapper.insert(appRecommendQuestion);
        }
    }

    @Override
    public RecommendQuestionSaveReq getRecommendQuestionConfig(Long configId) {
        AppWdConfig entity = this.getNotNullById(configId);
        RecommendQuestionSaveReq result = new RecommendQuestionSaveReq();
        result.setConfigId(configId);
        result.setRecommendQuestionUrl(entity.getRecommendQuestionUrl());
        result.setRecommendQuestionType(entity.getRecommendQuestionType());
        result.setRecommendQuestionFlag(entity.isRecommendQuestionFlag());
        result.setRecommendQuestionList(recommendQuestionMapper.selectByConfigId(configId));
        return result;
    }


    private void initRecommendQuestion(WDConfigDetailVO detail) {
        List<String> recommendQuestions = recommendQuestionMapper.selectByConfigId(detail.getId());
        detail.setRecommendQuestionList(recommendQuestions);
    }


    public AppWdConfig getNotNullById(@NotNull Long id) {
        AppWdConfig entity = super.getById(id);
        Assert.notNull(entity, "配置不存在");
        return entity;
    }

    /**
     * 数据保存检查
     * @param id 主键
     * @param request
     */
    public void saveValidate(Long id, WDConfigSaveReq request){
        // 检查是否存在相同模型名
        long sameNameCount = this.count(Wrappers.<AppWdConfig>lambdaQuery()
                .ne(Objects.nonNull(id), AppWdConfig::getId, id)
                .eq(AppWdConfig::getAppName, request.getAppName()));
        Assert.isTrue(sameNameCount == 0,"存在相同应用名称");

        // 检查是否存在相同appid
        if (StringUtils.isNotBlank(request.getAppid())) {
            long sameCodeCount = this.count(Wrappers.<AppWdConfig>lambdaQuery()
                    .ne(Objects.nonNull(id), AppWdConfig::getId, id)
                    .eq(AppWdConfig::getAppid, request.getAppid()));
            Assert.isTrue(sameCodeCount == 0, "存在相同Appid配置");
        }

        // 检查是否已经存在默认模型
        if (request.isDefaultKey()) {
            long sameDefaultCount = this.count(Wrappers.<AppWdConfig>lambdaQuery()
                    .ne(Objects.nonNull(id), AppWdConfig::getId, id)
                    .eq(AppWdConfig::isDefaultKey, request.isDefaultKey()));
            Assert.isTrue(sameDefaultCount == 0, "同时只能存在1个默认配置");
        }
    }
}
