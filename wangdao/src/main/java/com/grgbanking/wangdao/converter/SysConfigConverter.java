package com.grgbanking.wangdao.converter;

import com.grgbanking.wangdao.domain.model.SysConfig;
import com.grgbanking.wangdao.domain.param.config.SysConfigSaveRequest;
import com.grgbanking.wangdao.domain.param.config.SysConfigViewResp;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public interface SysConfigConverter {

    SysConfig saveRequestToEntity(SysConfigSaveRequest sysConfigRequest);

    void updateRequestToEntity(SysConfigSaveRequest request, @MappingTarget SysConfig entity);

    List<SysConfigViewResp> entitiesToDetailResponses(List<SysConfig> entities);
}
