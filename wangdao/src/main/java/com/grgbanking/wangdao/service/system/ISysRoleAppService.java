package com.grgbanking.wangdao.service.system;

import com.baomidou.mybatisplus.extension.service.IService;
import com.grgbanking.wangdao.domain.model.SysRoleApp;

import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Set;

/**
 * @author Ryan
 */
public interface ISysRoleAppService extends IService<SysRoleApp> {

    boolean deleteByRoleId(Long roleId);

    boolean deleteByAppId(Long appId, Integer appType);

    List<SysRoleApp> selectByRoleId(Long roleId);

    List<SysRoleApp> selectByRoleId(Long roleId, Integer appType);

    boolean saveAuth(Long roleId, Set<Long> appIds, Integer appType);

    Set<Long> getUserAuth(@NotNull Long userId, Integer appType);

}
