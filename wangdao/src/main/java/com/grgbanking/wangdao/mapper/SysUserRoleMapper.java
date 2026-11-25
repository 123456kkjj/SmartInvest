package com.grgbanking.wangdao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.grgbanking.wangdao.domain.model.SysUserRole;
import lombok.NonNull;

/**
 * @author MrBird
 */
public interface SysUserRoleMapper extends BaseMapper<SysUserRole> {

    /**
     * 根据角色id删除关联
     * @param roleId 角色Id
     * @return
     */
    default int deleteByRoleId(Long roleId) {
        return this.delete(Wrappers.<SysUserRole>lambdaQuery().eq(SysUserRole::getRoleId, roleId));
    }
    /**
     * 根据用户id删除关联
     * @param userId 用户Id
     * @return
     */
    default int deleteByUserId(@NonNull Long userId) {
        return this.delete(Wrappers.<SysUserRole>lambdaQuery().eq(SysUserRole::getUserId, userId));
    }
}