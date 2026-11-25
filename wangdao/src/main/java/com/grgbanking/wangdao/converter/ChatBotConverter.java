package com.grgbanking.wangdao.converter;

import com.grgbanking.wangdao.domain.model.ChatBot;
import com.grgbanking.wangdao.domain.param.model.GetChatBotListResponse;
import com.grgbanking.wangdao.domain.param.model.GetChatBotViewResponse;
import com.grgbanking.wangdao.domain.param.model.SaveChatBotRequest;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ChatBotConverter {

    /**
     * 新增模型入参 转 数据库对象
     * @param request 新增文档入参
     * @return 数据库对象
     */
    ChatBot saveRequestToEntity(SaveChatBotRequest request);

    /**
     * 更新模型入参 转 数据库对象
     * @param request 新增文档入参
     */
    void updateRequestToEntity(SaveChatBotRequest request, @MappingTarget ChatBot entity);

    /**
     * 数据库记录 转 查询详情接口结果
     * @param entity 数据库记录
     * @return 查询详情接口结果
     */
    GetChatBotViewResponse entityToViewResponse(ChatBot entity);

    /**
     * 数据库记录列表 转 查询列表接口结果
     * @param entities 数据库记录列表
     * @return 查询列表接口结果
     */
    List<GetChatBotListResponse> entitiesToListResponses(List<ChatBot> entities);

}
