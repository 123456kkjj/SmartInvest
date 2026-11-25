package com.grgbanking.wangdao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.grgbanking.wangdao.domain.model.SysRoleMenu;
import com.grgbanking.wangdao.domain.model.SysUserRole;
import lombok.NonNull;

import java.util.List;

/**
 * @author MrBird
 */
public interface SysRoleMenuMapper extends BaseMapper<SysRoleMenu> {

    default int deleteByRoleId(Long roleId) {
        return delete(Wrappers.<SysRoleMenu>lambdaQuery().eq(SysRoleMenu::getRoleId, roleId));
    }

    default int deleteByMenuId(Long menuId) {
        return delete(Wrappers.<SysRoleMenu>lambdaQuery().eq(SysRoleMenu::getMenuId, menuId));
    }
}