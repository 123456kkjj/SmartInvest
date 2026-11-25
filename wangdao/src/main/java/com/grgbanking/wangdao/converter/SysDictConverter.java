package com.grgbanking.wangdao.converter;

import com.grgbanking.wangdao.domain.model.SysDict;
import com.grgbanking.wangdao.domain.param.dict.GetDictDetailResponse;
import com.grgbanking.wangdao.domain.param.dict.SaveDictRequest;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

import java.util.List;


/**
 * @author lijiheng
 */
@Mapper(componentModel = "spring")
public interface SysDictConverter {
    /**
     * 数据库记录 转 查询详情接口结果
     * @param entity 数据库记录
     * @return 查询详情接口结果
     */
    GetDictDetailResponse entityToDetailResponse(SysDict entity);
    /**
     * 数据库记录 转 查询详情接口结果 列表
     * @param entities 数据库记录
     * @return 查询详情接口结果
     */
    List<GetDictDetailResponse> entitiesToDetailResponses(List<SysDict> entities);
    /**
     * 新增记录请求参数 转 数据库记录
     * @param request 新增记录请求参数
     * @return 数据库记录
     */
    SysDict createRequestToEntity(SaveDictRequest request);
    /**
     * 更新记录请求参数 映射到 数据库已有记录
     * @param request 更新记录请求参数
     * @param entity 数据库已有记录
     */
    void updateRequestToEntity(SaveDictRequest request, @MappingTarget SysDict entity);

}
