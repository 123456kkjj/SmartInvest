package com.grgbanking.wangdao.converter;

import com.grgbanking.wangdao.domain.model.ChatDoc;
import com.grgbanking.wangdao.domain.param.chat.GetArticleResponse;
import com.grgbanking.wangdao.domain.param.chat.SaveArticleRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

/**
 * @author lijiheng
 */
@Mapper(componentModel = "spring")
public interface WriteDocConverter {
    /**
     * 新增文档入参 转 数据库对象
     * @param request 新增文档入参
     * @return 数据库对象
     */
    ChatDoc saveRequestToEntity(SaveArticleRequest request);
    /**
     * 更新文档入参 转 数据库对象
     * @param request 更新文档入参
     * @param entity 数据库对象
     */
    @Mapping(source = "content", target = "content", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateRequestToEntity(SaveArticleRequest request, @MappingTarget ChatDoc entity);
    /**
     * 数据库记录列表 转 查询列表接口结果
     * @param entities 数据库记录列表
     * @return 查询列表接口结果
     */
    List<GetArticleResponse> entitiesToListResponses(List<ChatDoc> entities);

    /**
     * 数据库记录 转 查询详情接口结果
     * @param entity 数据库记录
     * @return 查询详情接口结果
     */
    GetArticleResponse entityToResponse(ChatDoc entity);
}
