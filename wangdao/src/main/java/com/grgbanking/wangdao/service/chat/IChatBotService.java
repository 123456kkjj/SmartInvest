package com.grgbanking.wangdao.service.chat;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.grgbanking.wangdao.domain.model.ChatBot;
import com.grgbanking.wangdao.domain.param.model.*;

import javax.validation.constraints.NotNull;
import java.util.List;

public interface IChatBotService  extends IService<ChatBot> {
    /**
     * 创建大模型信息
     * @param request
     */
    void create(SaveChatBotRequest request);

    /**
     * 根据id删除大模型信息
     * @param id 大模型id
     */
    void deleteById(@NotNull Long id);

    /**
     * 修改大模型信息
     * @param request
     */
    void updateById(@NotNull Long id, SaveChatBotRequest request);

    /**
     * 获取当前用户可使用的大模型列表
     * @return
     */
    List<GetChatBotListResponse> listAll();

    /**
     * 获取展示的大模型列表
     */
    List<GetChatBotListResponse> listByShowKey(ChatBotListRequest chatBotListRequest);

    /**
     * 获取当前用户可使用的大模型列表
     * @return
     */
    List<ChatBot> viewList();

    /**
     * 根据id查询大模型信息
     * @param id
     * @return
     */
    ChatBot getNotNullById(@NotNull Long id);

    /**
     * 分页查询大模型信息
     * @param request
     * @return
     */
    IPage<ChatBot> pageQuery(PageQueryChatBot request);

    /**
     * 详情
     * @param id
     * @return
     */
    ChatBot detail(@NotNull Long id);

    /**
     * 获取默认模型
     * @return
     */
    ChatBot defaultModel();
}
