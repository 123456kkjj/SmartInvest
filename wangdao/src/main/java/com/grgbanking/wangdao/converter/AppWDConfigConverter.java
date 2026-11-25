package com.grgbanking.wangdao.converter;

import com.grgbanking.wangdao.domain.model.AppWdConfig;
import com.grgbanking.wangdao.domain.param.app.WDConfigDetailVO;
import com.grgbanking.wangdao.domain.param.app.WDConfigSaveReq;
import com.grgbanking.wangdao.domain.param.app.WDConfigSimpleVO;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AppWDConfigConverter {

    AppWdConfig saveRequestToEntity(WDConfigSaveReq request);

    void updateRequestToEntity(WDConfigSaveReq request, @MappingTarget AppWdConfig entity);

    WDConfigDetailVO entityToDetailVO(AppWdConfig entity);

    List<WDConfigSimpleVO> entitiesToSimpleList(List<AppWdConfig> entities);

}
