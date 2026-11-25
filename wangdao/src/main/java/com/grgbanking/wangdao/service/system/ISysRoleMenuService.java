package com.grgbanking.wangdao.service.system;

import com.baomidou.mybatisplus.extension.service.IService;
import com.grgbanking.wangdao.domain.model.SysRoleMenu;
import com.grgbanking.wangdao.domain.param.role.UpdateRoleMenuRequest;

import java.util.List;

/**
 * author tlm
 * date 2024/11/07
 */
public interface ISysRoleMenuService extends IService<SysRoleMenu> {

    List<SysRoleMenu> getRoleMenuListByRoleId(Long roleId);

    List<SysRoleMenu> getRoleMenuListByRoleIdList(List<Long> roleIdList);

    boolean updateRoleMenuByRoleId(UpdateRoleMenuRequest request);

}
