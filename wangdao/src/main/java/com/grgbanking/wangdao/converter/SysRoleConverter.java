package com.grgbanking.wangdao.converter;

import com.grgbanking.wangdao.domain.model.SysRole;
import com.grgbanking.wangdao.domain.param.role.SaveRoleRequest;
import com.grgbanking.wangdao.domain.param.role.GetRoleDetailResponse;
import com.grgbanking.wangdao.domain.param.role.GetRoleListResponse;
import com.grgbanking.wangdao.domain.param.role.UpdateRoleRequest;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

/**
 * @author lijiheng
 */
@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface SysRoleConverter {

    GetRoleListResponse entityToListResponse(SysRole entity);

    List<GetRoleListResponse> entitiesToListResponses(List<SysRole> entities);
    /**
     * 数据库记录 转 查询详情接口结果
     * @param entity 数据库记录
     * @return 查询详情接口结果
     */
    GetRoleDetailResponse entityToDetailResponse(SysRole entity);
    /**
     * 新增记录请求参数 转 数据库记录
     * @param request 新增记录请求参数
     * @return 数据库记录
     */
    SysRole createRequestToEntity(SaveRoleRequest request);
    /**
     * 更新记录请求参数 映射到 数据库已有记录
     * @param request 更新记录请求参数
     * @param entity 数据库已有记录
     */
    void updateRequestToEntity(SaveRoleRequest request, @MappingTarget SysRole entity);

}
