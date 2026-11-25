package com.grgbanking.wangdao.converter;

import com.grgbanking.wangdao.domain.model.ApplyUser;
import com.grgbanking.wangdao.domain.model.SysUser;
import com.grgbanking.wangdao.domain.param.apply.CreateApplyUserRequest;
import com.grgbanking.wangdao.domain.param.apply.GetApplyUserDetailResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

/**
 * @author zting5
 * @description
 * @date 2023/8/29 13:53
 * @since
 */
@Mapper(componentModel = "spring")
public interface ApplyUserConverter {

    ApplyUser createRequestToEntity(CreateApplyUserRequest request);

    List<GetApplyUserDetailResponse> entitiesToDetailResponses(List<ApplyUser> entities);

    GetApplyUserDetailResponse entityToDetailResponse(ApplyUser entity);

    @Mapping(ignore = true , target = "id")
    @Mapping(source = "account", target = "username")
    @Mapping(source = "username", target = "nickName")
    @Mapping(source = "company", target = "dept")
    @Mapping(source = "openId", target = "dataIdentify")
    void entityToSystemUser(ApplyUser entity, @MappingTarget SysUser sysUser);
}