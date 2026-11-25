package com.grgbanking.wangdao.converter;

import com.grgbanking.wangdao.domain.model.SysUser;
import com.grgbanking.wangdao.domain.param.user.SaveSysUserModel;
import com.grgbanking.wangdao.domain.param.user.SysUserModel;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

/**
 * @author lijiheng
 */
@Mapper(componentModel = "spring")
public interface SysUserConverter {
    /**
     * 数据库记录 转 查询接口出参
     * @param entity 数据库记录
     * @return 查询接口出参
     */
    SysUserModel entityToResponse(SysUser entity);
    /**
     * 数据库记录 转 查询接口出参 列表
     * @param entities 数据库记录
     * @return 查询接口出参
     */
    List<SysUserModel> entitiesToResponses(List<SysUser> entities);
    /**
     * 新增用户入参 转 数据库对象
     * @param saveSysUserModel 更新用户入参
     * @return 数据库对象
     */
    SysUser saveRequestToEntity(SaveSysUserModel saveSysUserModel);
    /**
     * 更新用户入参 转 数据库对象
     * @param saveSysUserModel 更新用户入参
     * @param entity 数据库对象
     */
    @Mapping(target = "password", ignore = true)
    void updateRequestToEntity(SaveSysUserModel saveSysUserModel, @MappingTarget SysUser entity);
}
