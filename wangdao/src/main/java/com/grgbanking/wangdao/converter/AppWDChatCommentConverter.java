package com.grgbanking.wangdao.converter;

import com.grgbanking.wangdao.domain.model.AppWDChatComment;
import com.grgbanking.wangdao.domain.param.app.WDChatCommentReq;
import org.mapstruct.Mapper;


@Mapper(componentModel = "spring")
public interface AppWDChatCommentConverter {

    AppWDChatComment saveRequestToEntity(WDChatCommentReq request);

}
