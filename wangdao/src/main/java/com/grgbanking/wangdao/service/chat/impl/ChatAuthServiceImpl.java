package com.grgbanking.wangdao.service.chat.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.grgbanking.wangdao.domain.model.ChatAuth;
import com.grgbanking.wangdao.mapper.ChatAuthMapper;
import com.grgbanking.wangdao.service.chat.IChatAuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author ryan
 * @version 1.0
 * @time 2023/6/25
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ChatAuthServiceImpl extends ServiceImpl<ChatAuthMapper, ChatAuth>
        implements IChatAuthService {

    @Override
    public boolean deleteByAssistantId(Long assistantId) {
        return this.remove(Wrappers.<ChatAuth>lambdaQuery().eq(ChatAuth::getModelId, assistantId));
    }

    @Override
    public boolean deleteByUserId(Long userId) {
        return this.remove(Wrappers.<ChatAuth>lambdaQuery().eq(ChatAuth::getUserId, userId));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean save(List<Long> assistantIdList, Long userId){
        boolean result = this.remove(Wrappers.<ChatAuth>lambdaQuery()
                .eq(ChatAuth::getUserId, userId)
                .notIn(CollectionUtil.isNotEmpty(assistantIdList), ChatAuth::getModelId, assistantIdList)
        );

        Optional.ofNullable(assistantIdList)
                // 如果 list 为 null，则创建一个空的 List
                .orElse(Lists.newArrayList())
                .forEach(assistantId -> {
                    ChatAuth entity = new ChatAuth(assistantId, userId);
                    this.saveOrUpdate(entity, Wrappers.<ChatAuth>lambdaQuery()
                            .eq(ChatAuth::getModelId, assistantId)
                            .eq(ChatAuth::getUserId, userId)
                    );
                });

        return result;
    }

    @Override
    public Set<Long> getUserAuth(@NotNull Long userId){
        if (Objects.isNull(userId)) {
            return Sets.newHashSet();
        }
        List<ChatAuth> list = this.list(Wrappers.<ChatAuth>lambdaQuery().eq(ChatAuth::getUserId, userId));
        return Optional.ofNullable(list).orElse(Lists.newArrayList())
                .stream().map(ChatAuth::getModelId)
                .collect(Collectors.toSet());
    }

    @Override
    public void saveUserAuth(@NotNull Long userId, @NotNull Long assistantId) {
        if (Objects.isNull(userId) || Objects.isNull(assistantId)) {
            return;
        }
        Set<Long> assistantIdList = this.getAssistantAuth(userId);
        if (assistantIdList.contains(assistantId)) {
            return;
        }

        ChatAuth entity = new ChatAuth(assistantId, userId);
        this.save(entity);
    }

    @Override
    public Set<Long> getAssistantAuth(@NotNull Long assistantId){
        List<ChatAuth> list = this.list(Wrappers.<ChatAuth>lambdaQuery().eq(ChatAuth::getModelId, assistantId));
        return list.stream().map(ChatAuth::getUserId).collect(Collectors.toSet());
    }
}
