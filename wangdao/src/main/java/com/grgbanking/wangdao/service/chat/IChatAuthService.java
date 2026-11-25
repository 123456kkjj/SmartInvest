package com.grgbanking.wangdao.service.chat;

import com.baomidou.mybatisplus.extension.service.IService;
import com.grgbanking.wangdao.domain.model.ChatAuth;

import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Set;

/**
 * 问答助手权限服务
 * @author ryan
 * @version 1.0
 * @time 2023/6/25
 */
public interface IChatAuthService extends IService<ChatAuth> {
    /**
     * 根据助手id删除权限
     * @param assistantId 助手ID
     * @return
     */
    boolean deleteByAssistantId(@NotNull Long assistantId);

    /**
     * 根据用户id删除权限
     * @param userId
     * @return
     */
    boolean deleteByUserId(@NotNull Long userId);

    /**
     * 保存助手权限
     * @param assistantIdList 助手id列表
     * @param userId 角色id
     * @return
     */
    boolean save(List<Long> assistantIdList, Long userId);

    /**
     * 根据用户Id获取模型id
     * @param userId
     * @return
     */
    Set<Long> getUserAuth(@NotNull Long userId);

    /**
     * 判断用户是否有该助手的权限，无则新增
     * @param userId
     * @param assistantId
     */
    void saveUserAuth(@NotNull Long userId, @NotNull Long assistantId);

    /**
     * 根据助手Id获取用户id列表
     * @param assistantId 助手ID
     */
    Set<Long> getAssistantAuth(@NotNull Long assistantId);

}
