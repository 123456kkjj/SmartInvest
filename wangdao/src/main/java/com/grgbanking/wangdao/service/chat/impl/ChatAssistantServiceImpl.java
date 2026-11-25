package com.grgbanking.wangdao.service.chat.impl;

import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.base.Joiner;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.grgbanking.wangdao.base.config.SystemUserConfig;
import com.grgbanking.wangdao.base.constant.AppTypeConstants;
import com.grgbanking.wangdao.base.constant.AssistantTypeConstants;
import com.grgbanking.wangdao.base.constant.ModelTypeConstant;
import com.grgbanking.wangdao.base.constant.ModelUseConstant;
import com.grgbanking.wangdao.base.security.AuthenticationContextHolder;
import com.grgbanking.wangdao.base.security.pojo.LoginUser;
import com.grgbanking.wangdao.converter.ChatModelConverter;
import com.grgbanking.wangdao.domain.model.ChatAssistant;
import com.grgbanking.wangdao.domain.model.SysUser;
import com.grgbanking.wangdao.domain.param.library.GetChatLibraryDictResponse;
import com.grgbanking.wangdao.domain.param.model.*;
import com.grgbanking.wangdao.mapper.ChatAssistantMapper;
import com.grgbanking.wangdao.mapper.SysUserRoleMapper;
import com.grgbanking.wangdao.service.chat.IChatAssistantService;
import com.grgbanking.wangdao.service.chat.IChatAuthService;
import com.grgbanking.wangdao.service.chat.IChatFAQService;
import com.grgbanking.wangdao.service.chat.IChatLibraryService;
import com.grgbanking.wangdao.service.system.ISysRoleAppService;
import com.grgbanking.wangdao.service.system.ISysUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.constraints.NotNull;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author ryan
 * @version 1.0
 * @time 2023/6/25
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ChatAssistantServiceImpl extends ServiceImpl<ChatAssistantMapper, ChatAssistant>
        implements IChatAssistantService {

    private final ChatModelConverter baseConvert;
    private final ISysUserService sysUserService;
    private final IChatFAQService chatFAQService;
    private final IChatLibraryService chatLibraryService;
    private final SystemUserConfig systemUserConfig;
    private final IChatAuthService chatAuthService;
    private final ISysRoleAppService sysRoleAppService;
    @Override
    public ChatAssistant getNotNullById(@NotNull Long id){
        ChatAssistant entity = super.getById(id);
        Assert.notNull(entity, "记录不存在");
        return entity;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(SaveChatModelRequest request) {
        // 数据校验
        this.saveValidate(null, request);
        ChatAssistant entity = baseConvert.saveRequestToEntity(request);
        boolean save = this.save(entity);

        Assert.isTrue(save,"保存失败");
    }

    /**
     * 修改系统用户信息
     * @param request 入参
     * @param id 主键
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateById(Long id, SaveChatModelRequest request) {
        ChatAssistant entity = this.getNotNullById(id);
        // 数据校验
        this.saveValidate(id, request);
        this.baseConvert.updateRequestToEntity(request, entity);
        boolean update = this.updateById(entity);

        Assert.isTrue(update,"修改失败");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteById(Long id) {
        ChatAssistant entity = this.getNotNullById(id);

        Assert.isFalse(entity.getDefaultKey(), "默认项不可删除");

        boolean remove = this.removeById(id);
        if (remove) {
            // 删除角色-助手权限
            sysRoleAppService.deleteByAppId(id, AppTypeConstants.ASSISTANT.getValue());
            // 删除用户-助手权限
            chatAuthService.deleteByAssistantId(id);
            // 删除常见问题
            chatFAQService.deleteByModelId(id);
        }
        Assert.isTrue(remove,"删除失败");
    }

    @Override
    public List<ChatAssistant> viewList() {
        List<ChatAssistant> resultList = Lists.newArrayList();
        LoginUser loginUser = AuthenticationContextHolder.getLoginUser();
        if (Objects.isNull(loginUser)) {
            return resultList;
        }
        SysUser user = loginUser.getUser();
        String username = user.getUsername();
        LambdaQueryWrapper<ChatAssistant> queryWrapper = Wrappers.<ChatAssistant>lambdaQuery().orderByAsc(ChatAssistant::getOrderNum).ne(ChatAssistant::getAssistantType, AssistantTypeConstants.SUBSET.getValue());
        if (! systemUserConfig.getAdminUser().equals(username)) {

            // 获取用户可使用的模型id列表
            Set<Long> modelIds = sysRoleAppService.getUserAuth(user.getId(), AppTypeConstants.ASSISTANT.getValue());
            Set<Long> userAuth = chatAuthService.getUserAuth(user.getId());
            if (CollectionUtils.isNotEmpty(userAuth)) {
                modelIds.addAll(userAuth);
            }
            if (CollectionUtils.isEmpty(modelIds)) {
                return resultList;
            }
            queryWrapper.in(ChatAssistant::getId, modelIds);
        }
        resultList = this.list(queryWrapper);

        for (ChatAssistant entity : resultList) {
            this.allDetail(entity);
        }
        return resultList;
    }

    @Override
    public List<GetChatModelViewResponse> getViewListByUserId(Long userId, boolean unselectKey) {
        List<GetChatModelViewResponse> resultList = Lists.newArrayList();

        // 获取用户可使用的模型id列表
        Set<Long> modelIdSet = chatAuthService.getUserAuth(userId);

        List<ChatAssistant> list = this.list(Wrappers.<ChatAssistant>lambdaQuery().orderByAsc(ChatAssistant::getOrderNum).ne(ChatAssistant::getAssistantType, AssistantTypeConstants.SUBSET.getValue()));

        for (ChatAssistant entity : list) {

            GetChatModelViewResponse response = baseConvert.entityToViewResponse(entity);

            if (entity.getDefaultKey() || modelIdSet.contains(entity.getId())) {
                response.setSelectKey(Boolean.TRUE);
            }

            if (unselectKey || response.isSelectKey()) {
                resultList.add(response);
            }
        }
        return resultList;
    }

    @Override
    public List<GetChatModelViewResponse> modelApplyList(String openid) {

        SysUser user = sysUserService.selectUserByOpenid(openid);
        Long userId = Optional.ofNullable(user).orElse(new SysUser()).getId();
        return this.getViewListByUserId(userId, Boolean.TRUE);
    }

    @Override
    public IPage<ChatAssistant> pageQuery(PageQueryChatModel request) {

        //构建分页参数
        Page<ChatAssistant> page = new Page<>(request.getPageNo(), request.getPageSize());
        String roleIdInSql = null;
        if (CollectionUtils.isNotEmpty(request.getRoleIdList())) {
            roleIdInSql = " SELECT model_id FROM chat_auth WHERE role_id IN ("+Joiner.on(",").join(request.getRoleIdList())+")";
        }

        IPage<ChatAssistant> result = this.baseMapper.selectPage(page, Wrappers.<ChatAssistant>lambdaQuery()
                .like(StringUtils.isNotBlank(request.getModelName()), ChatAssistant::getModelName, request.getModelName())
                .inSql(StringUtils.isNotBlank(roleIdInSql), ChatAssistant::getId, roleIdInSql)
                .orderByAsc(ChatAssistant::getOrderNum)
        );
        List<ChatAssistant> records = result.getRecords();
        for (ChatAssistant record : records) {
            this.allDetail(record);
        }
        return result;
    }

    @Override
    public ChatAssistant detail(@NotNull Long id){
        ChatAssistant entity = this.getNotNullById(id);
        this.allDetail(entity);
        return entity;
    }

    @Override
    public ChatAssistant defaultModel(){
        ChatAssistant entity = this.getOne(Wrappers.<ChatAssistant>lambdaQuery().eq(ChatAssistant::getDefaultKey, Boolean.TRUE).last("limit 1"));

        this.allDetail(entity);

        return entity;
    }

    private void allDetail(ChatAssistant entity){
        if (Objects.isNull(entity) || Objects.isNull(entity.getId())) {
            return;
        }
        List<ChatFaqVO> voList = chatFAQService.getListByModelId(entity.getId(), null);

        List<String> faqList = Lists.newArrayList();
        Map<String, String> faqMap = Maps.newLinkedHashMap();

        for (ChatFaqVO vo : voList) {
            String faq = vo.getFaq();
            String libraries = vo.getLibraries();

            faqList.add(faq);
            faqMap.put(faq, libraries);
        }
        entity.setFaqList(faqList);
        entity.setFaqMap(faqMap);
    }


    @Override
    public List<GetChatModelListResponse> listAll() {
        LambdaQueryWrapper<ChatAssistant> queryWrapper = Wrappers.<ChatAssistant>lambdaQuery().orderByAsc(ChatAssistant::getOrderNum);
        return baseConvert.entitiesToListResponses(this.list(queryWrapper));
    }

    @Override
    public List<ChatAssistant> getByModelType(Integer modelType) {
        return this.list(Wrappers.<ChatAssistant>lambdaQuery().eq(ChatAssistant::getModelType, modelType));
    }

    /**
     * 数据保存检查
     * @param id 主键
     * @param request 入参
     */
    public void saveValidate(Long id, SaveChatModelRequest request){
        // 默认项设置

        long sameNameCount = this.count(Wrappers.<ChatAssistant>lambdaQuery()
                .ne(Objects.nonNull(id), ChatAssistant::getId, id)
                .eq(ChatAssistant::getModelName, request.getModelName()));
        Assert.isTrue(sameNameCount == 0, "存在相同大模型名称");

        if (StringUtils.isNotBlank(request.getModelCode())) {
            long sameCodeCount = this.count(Wrappers.<ChatAssistant>lambdaQuery()
                    .ne(Objects.nonNull(id), ChatAssistant::getId, id)
                    .eq(ChatAssistant::getModelCode, request.getModelCode()));
            Assert.isTrue(sameCodeCount == 0, "存在相同模型编码");
        }

        if (request.isDefaultKey()) {
            long sameDefaultCount = this.count(Wrappers.<ChatAssistant>lambdaQuery()
                    .ne(Objects.nonNull(id), ChatAssistant::getId, id)
                    .eq(ChatAssistant::getDefaultKey, request.isDefaultKey()));
            Assert.isTrue(sameDefaultCount == 0, "同时只能存在1个默认大模型");
        }

        Integer useType = request.getUseType();
        if (ModelUseConstant.QUESTION.equalsValue(useType)) {
            if (ModelTypeConstant.WRITE.equalsValue(request.getModelType())) {
                Assert.notBlank(request.getQuestionUrl(), "写作接口地址不能为空");
                Assert.notBlank(request.getKeywordUrl(), "大纲接口地址不能为空");
            } else {
                Assert.notBlank(request.getQuestionUrl(), "问题请求地址不能为空");

                String keywordUrl = request.getKeywordUrl();
                if (StringUtils.isNotBlank(keywordUrl)) {
                    Assert.notBlank(request.getKeywordDomain(), "关键词查找领域不能为空");
                }
            }

        } else if (ModelUseConstant.JUMP_PAGE.equalsValue(useType)) {
            Assert.notBlank(request.getModelUrl(), "模型跳转地址不能为空");
        }

        if (Objects.nonNull(request.getAssistantType())
                && AssistantTypeConstants.SUBSET.equalsValue(request.getAssistantType())
        ) {
            Assert.notNull(request.getParentId(),"未选择归属集合");
            ChatAssistant parent = this.getById(request.getParentId());
            Assert.notNull(parent,"归属集合不存在");
            Assert.isTrue(AssistantTypeConstants.AGGREGATE.equalsValue(parent.getAssistantType()), "父级助手类型不是集合");
        }
    }

    @Override
    public List<ModelLibraryData> getDefaultLibrary(Long id) {
        ChatAssistant entity = this.getNotNullById(id);
        List<String> selectList = Lists.newArrayList();
        String defaultLibrary = entity.getDefaultLibrary();
        if (StringUtils.isNotBlank(defaultLibrary)) {
            selectList = StrUtil.splitTrim(defaultLibrary, ",");
        }

        List<ModelLibraryData> list = Lists.newArrayList();
        GetChatLibraryDictResponse dict = chatLibraryService.dict(id);
        List<String> dataFromDict = dict.getDataFromDict();
        for (String dataFrom : dataFromDict) {
            list.add(new ModelLibraryData(dataFrom, selectList.contains(dataFrom)));
        }
        
        return list;
    }

    @Override
    public List<ChatAssistant> viewListByRole() {
        Long userId = AuthenticationContextHolder.getUserId();

        Set<Long> userAuth = sysRoleAppService.getUserAuth(userId, AppTypeConstants.ASSISTANT.getValue());

        // 根据助手ID列表查询 助手列表
        return this.baseMapper.selectList(
                Wrappers.<ChatAssistant>lambdaQuery()
                        .in(ChatAssistant::getId, userAuth)
                        .ne(ChatAssistant::getAssistantType, AssistantTypeConstants.SUBSET.getValue())
        );
    }

    @Override
    public List<ChatFaqDepartmentVO> getDepartment(Long id) {
        return chatFAQService.getDepartment(id);
    }

    @Override
    public List<ChatAssistant> aggregateList(Integer modelType) {
        return this.baseMapper.selectList(
                Wrappers.<ChatAssistant>lambdaQuery()
                        .eq(ChatAssistant::getAssistantType, AssistantTypeConstants.AGGREGATE.getValue())
                        .eq(Objects.nonNull(modelType), ChatAssistant::getModelType, modelType)
                        .orderByAsc(ChatAssistant::getOrderNum)
        );
    }

    @Override
    public List<ChatAssistant> getSub(Long id) {
        ChatAssistant chatAssistant = this.getNotNullById(id);
        Assert.isTrue(chatAssistant.getAssistantType().equals(AssistantTypeConstants.AGGREGATE.getValue()), "非助手集合");
        List<ChatAssistant> list = this.baseMapper.selectList(
                Wrappers.<ChatAssistant>lambdaQuery()
                        .eq(ChatAssistant::getAssistantType, AssistantTypeConstants.SUBSET.getValue())
                        .eq(ChatAssistant::getParentId, id)
                        .orderByAsc(ChatAssistant::getOrderNum)
        );
        for (ChatAssistant record : list) {
            this.allDetail(record);
        }
        return list;
    }

    @Override
    public void saveDefaultLibrary(Long id, List<ModelLibraryData> libraries) {

        if (CollectionUtils.isEmpty(libraries)) {
            return;
        }

        List<String> list = libraries.stream()
                .filter(ModelLibraryData::isSelected)
                .map(ModelLibraryData::getLibrary)
                .collect(Collectors.toList());

        String defaultLibray = Joiner.on(",").join(list);
        this.update(Wrappers.<ChatAssistant>lambdaUpdate()
                .set(ChatAssistant::getDefaultLibrary, defaultLibray)
                .eq(ChatAssistant::getId, id)
        );
    }
}
