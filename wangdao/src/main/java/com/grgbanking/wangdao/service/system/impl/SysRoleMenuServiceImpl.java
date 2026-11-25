package com.grgbanking.wangdao.service.system.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.grgbanking.wangdao.domain.model.SysRole;
import com.grgbanking.wangdao.domain.model.SysRoleMenu;
import com.grgbanking.wangdao.domain.param.role.UpdateRoleMenuRequest;
import com.grgbanking.wangdao.mapper.SysRoleMapper;
import com.grgbanking.wangdao.mapper.SysRoleMenuMapper;
import com.grgbanking.wangdao.service.system.ISysRoleMenuService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * author tlm
 * date 2024/11/07
 */

@Slf4j
@Service
public class SysRoleMenuServiceImpl
        extends ServiceImpl<SysRoleMenuMapper, SysRoleMenu>
        implements ISysRoleMenuService {

    @Resource
    private SysRoleMenuMapper sysRoleMenuMapper;

    @Resource
    private SysRoleMapper sysRoleMapper;

    @Override
    public List<SysRoleMenu> getRoleMenuListByRoleId(Long roleId) {
        validateRoleExistence(roleId);
        return sysRoleMenuMapper.selectList(Wrappers.<SysRoleMenu>lambdaQuery().eq(SysRoleMenu::getRoleId, roleId));
    }

    @Override
    public List<SysRoleMenu> getRoleMenuListByRoleIdList(List<Long> roleIdList) {
        return sysRoleMenuMapper.selectList(Wrappers.<SysRoleMenu>lambdaQuery().in(SysRoleMenu::getRoleId, roleIdList));
    }

    @Override
    public boolean updateRoleMenuByRoleId(UpdateRoleMenuRequest request){
        Long roleId = request.getRoleId();
        validateRoleExistence(roleId);

        sysRoleMenuMapper.delete(Wrappers.<SysRoleMenu>lambdaQuery().eq(SysRoleMenu::getRoleId, roleId));

        Long[] menuIds = request.getMenuIds();
        if (menuIds != null && menuIds.length != 0){
            for (Long menuId : menuIds) {
                SysRoleMenu sysRoleMenu = new SysRoleMenu();
                sysRoleMenu.setRoleId(roleId);
                sysRoleMenu.setMenuId(menuId);
                sysRoleMenuMapper.insert(sysRoleMenu);
            }
        }

        return true;
    }

    public void validateRoleExistence(Long roleId){
        SysRole sysRole = sysRoleMapper.selectById(roleId);
        if (sysRole == null){
            throw new IllegalArgumentException("角色不存在");
        }
    }
}
