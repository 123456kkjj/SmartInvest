package com.grgbanking.wangdao.converter;

import com.grgbanking.wangdao.domain.model.ChatAssistant;
import com.grgbanking.wangdao.domain.param.model.GetChatModelListResponse;
import com.grgbanking.wangdao.domain.param.model.SaveChatModelRequest;
import com.grgbanking.wangdao.domain.param.model.GetChatModelViewResponse;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ChatModelConverter {

    ChatAssistant saveRequestToEntity(SaveChatModelRequest request);

    void updateRequestToEntity(SaveChatModelRequest request, @MappingTarget ChatAssistant entity);

    List<GetChatModelListResponse> entitiesToListResponses(List<ChatAssistant> entity);

    GetChatModelViewResponse entityToViewResponse(ChatAssistant entity);
}
