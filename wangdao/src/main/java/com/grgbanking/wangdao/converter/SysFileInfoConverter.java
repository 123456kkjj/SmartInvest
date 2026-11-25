package com.grgbanking.wangdao.converter;

import com.grgbanking.wangdao.domain.model.SysFileInfo;
import com.grgbanking.wangdao.domain.param.file.GetFileInfoDetailResponse;
import org.mapstruct.Mapper;

import java.util.List;


@Mapper(componentModel = "spring")
public interface SysFileInfoConverter {

    GetFileInfoDetailResponse entityToGetDetailResponse(SysFileInfo entity);

    List<GetFileInfoDetailResponse> entitiesToGetDetailResponses(List<SysFileInfo> entities);
}
