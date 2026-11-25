package com.grgbanking.wangdao.converter;

import com.grgbanking.wangdao.domain.model.ChatLibrary;
import com.grgbanking.wangdao.domain.param.library.GetChatLibraryListResponse;
import com.grgbanking.wangdao.domain.param.library.SaveChatLibraryRequest;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ChatLibraryConverter {

    ChatLibrary saveRequestToEntity(SaveChatLibraryRequest request);

    void updateRequestToEntity(SaveChatLibraryRequest request, @MappingTarget ChatLibrary entity);

    List<GetChatLibraryListResponse> entitiesToListResponses(List<ChatLibrary> entity);
}
