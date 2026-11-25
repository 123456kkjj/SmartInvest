package com.grgbanking.wangdao.converter;

import com.grgbanking.wangdao.domain.model.SysLoginLog;
import com.grgbanking.wangdao.domain.param.login.SysLoginLogModel;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * @author ryan
 * @description
 * @date 2023/9/12 13:53
 * @since
 */
@Mapper(componentModel = "spring")
public interface SysLoginLogConverter {

    List<SysLoginLogModel> entitiesToResponses(List<SysLoginLog> entities);
}