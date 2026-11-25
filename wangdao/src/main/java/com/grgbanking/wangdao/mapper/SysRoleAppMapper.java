package com.grgbanking.wangdao.mapper;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.github.yulichang.base.MPJBaseMapper;
import com.grgbanking.wangdao.domain.model.SysRoleApp;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SysRoleAppMapper extends MPJBaseMapper<SysRoleApp> {

    default int deleteByRoleId(Long roleId) {
        return delete(Wrappers.<SysRoleApp>lambdaQuery().eq(SysRoleApp::getRoleId, roleId));
    }

    default int deleteByAppId(Long appId, Integer appType) {
        return delete(Wrappers.<SysRoleApp>lambdaQuery()
                .eq(SysRoleApp::getAppId, appId)
                .eq(SysRoleApp::getAppType, appType)
        );
    }
}
