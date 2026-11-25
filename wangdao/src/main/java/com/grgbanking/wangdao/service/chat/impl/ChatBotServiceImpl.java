package com.grgbanking.wangdao.service.chat.impl;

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
import com.grgbanking.wangdao.base.security.AuthenticationContextHolder;
import com.grgbanking.wangdao.base.security.pojo.LoginUser;
import com.grgbanking.wangdao.converter.ChatBotConverter;
import com.grgbanking.wangdao.domain.model.ChatBot;
import com.grgbanking.wangdao.domain.model.SysUser;
import com.grgbanking.wangdao.domain.param.model.ChatBotListRequest;
import com.grgbanking.wangdao.domain.param.model.GetChatBotListResponse;
import com.grgbanking.wangdao.domain.param.model.PageQueryChatBot;
import com.grgbanking.wangdao.domain.param.model.SaveChatBotRequest;
import com.grgbanking.wangdao.mapper.ChatBotMapper;
import com.grgbanking.wangdao.service.chat.IChatBotService;
import com.grgbanking.wangdao.service.system.ISysRoleAppService;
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
public class ChatBotServiceImpl extends ServiceImpl<ChatBotMapper, ChatBot>
        implements IChatBotService {

    private final ChatBotConverter baseConvert;
    private final SystemUserConfig systemUserConfig;
    private final ISysRoleAppService sysRoleAppService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(SaveChatBotRequest request) {
        // 数据校验
        this.saveValidate(null, request);
        ChatBot entity = baseConvert.saveRequestToEntity(request);
        boolean save = this.save(entity);

        Assert.isTrue(save, "保存模型失败");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateById(Long id, SaveChatBotRequest request) {
        // 检查数据记录是否存在
        ChatBot entity = this.getNotNullById(id);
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
        ChatBot entity = this.getNotNullById(id);
        Assert.isFalse(entity.isDefaultKey(), "默认项不可删除");

        this.removeById(id);

        // 删除模型-角色权限关联
        sysRoleAppService.deleteByAppId(id, AppTypeConstants.BOT.getValue());
    }


    @Override
    public List<GetChatBotListResponse> listAll() {
        LambdaQueryWrapper<ChatBot> queryWrapper = Wrappers.<ChatBot>lambdaQuery().orderByAsc(ChatBot::getOrderNum);
        return baseConvert.entitiesToListResponses(this.list(queryWrapper));
    }

    @Override
    public List<GetChatBotListResponse> listByShowKey(ChatBotListRequest chatBotListRequest) {
        LambdaQueryWrapper<ChatBot> queryWrapper = Wrappers.<ChatBot>lambdaQuery()
                .eq(ChatBot::isShowKey, chatBotListRequest.getShowKey())
                .orderByAsc(ChatBot::getOrderNum);
        return baseConvert.entitiesToListResponses(this.list(queryWrapper));
    }

    @Override
    public List<ChatBot> viewList() {
        List<ChatBot> resultList = Lists.newArrayList();
        LoginUser loginUser = AuthenticationContextHolder.getLoginUser();
        if (Objects.isNull(loginUser)) {
            return resultList;
        }

        SysUser user = loginUser.getUser();
        String username = user.getUsername();
        LambdaQueryWrapper<ChatBot> queryWrapper = Wrappers.<ChatBot>lambdaQuery().orderByAsc(ChatBot::getOrderNum);
        if (! systemUserConfig.getAdminUser().equals(username)) {

            // 获取用户可使用的模型id列表
            Set<Long> botIds = sysRoleAppService.getUserAuth(user.getId(), AppTypeConstants.BOT.getValue());
            if (CollectionUtils.isEmpty(botIds)) {
                return resultList;
            }
            queryWrapper.in(ChatBot::getId, botIds);
        }

        resultList = this.list(queryWrapper);

        return resultList;
    }

    @Override
    public IPage<ChatBot> pageQuery(PageQueryChatBot request) {
        Page<ChatBot> page = new Page<>(request.getPageNo(), request.getPageSize());

        IPage<ChatBot> result = this.baseMapper.selectPage(page, Wrappers.<ChatBot>lambdaQuery()
                .like(StringUtils.isNotBlank(request.getModelName()), ChatBot::getModelName, request.getModelName())
                .orderByAsc(ChatBot::getOrderNum)
        );

        return result;
    }

    @Override
    public ChatBot detail(Long id) {
        return this.getNotNullById(id);
    }

    @Override
    public ChatBot defaultModel() {
        return this.getOne(Wrappers.<ChatBot>lambdaQuery().eq(ChatBot::isDefaultKey, Boolean.TRUE).last("limit 1"));
    }

    @Override
    public ChatBot getNotNullById(@NotNull Long id) {
        ChatBot entity = super.getById(id);
        Assert.notNull(entity, "模型记录不存在");
        return entity;
    }

    /**
     * 数据保存检查
     * @param id 主键
     * @param request
     */
    public void saveValidate(Long id, SaveChatBotRequest request){
        // 检查是否存在相同模型名
        long sameNameCount = this.count(Wrappers.<ChatBot>lambdaQuery()
                .ne(Objects.nonNull(id), ChatBot::getId, id)
                .eq(ChatBot::getModelName, request.getModelName()));
        Assert.isTrue(sameNameCount == 0,"存在相同大模型名称");

        // 检查是否存在相同模型编码
        if (StringUtils.isNotBlank(request.getModelCode())) {
            long sameCodeCount = this.count(Wrappers.<ChatBot>lambdaQuery()
                    .ne(Objects.nonNull(id), ChatBot::getId, id)
                    .eq(ChatBot::getModelCode, request.getModelCode()));
            Assert.isTrue(sameCodeCount == 0, "存在相同模型编码");
        }

        // 检查是否已经存在默认模型
        if (request.isDefaultKey()) {
            long sameDefaultCount = this.count(Wrappers.<ChatBot>lambdaQuery()
                    .ne(Objects.nonNull(id), ChatBot::getId, id)
                    .eq(ChatBot::isDefaultKey, request.isDefaultKey()));
            Assert.isTrue(sameDefaultCount == 0, "同时只能存在1个默认大模型");
        }

        // 检查深度搜索地址
        if (request.isDeepThinkFlag()) {
            Assert.notBlank(request.getDeepThinkUrl(), "深度搜索地址不能为空");
        }

        // 检查联网搜索地址
        if (request.isWebSearchFlag()) {
            Assert.notBlank(request.getWebSearchUrl(), "联网搜索地址不能为空");
        }

        // 检查文件解析地址
        if (request.isFileTransferFlag()) {
            Assert.notBlank(request.getFileTransferUrl(), "文件解析地址不能为空");
        }

        // 检查tokenize选项
        if (request.isTokenizeCheckFlag()) {
            Assert.notBlank(request.getTokenizeCheckUrl(), "tokenize检查地址不能为空");
            Assert.notNull(request.getTokenizeCheckLimit(), "tokenize上限不能为空");
        }
    }
}
