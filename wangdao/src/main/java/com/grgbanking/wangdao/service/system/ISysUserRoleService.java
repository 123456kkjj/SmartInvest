package com.grgbanking.wangdao.service.system;

import com.baomidou.mybatisplus.extension.service.IService;
import com.grgbanking.wangdao.domain.model.SysUserRole;
import com.grgbanking.wangdao.domain.param.role.GetRoleListResponse;
import com.grgbanking.wangdao.domain.param.user.SaveUserRoleRequest;
import lombok.NonNull;

import java.util.List;

/**
 * @author MrBird
 */
public interface ISysUserRoleService extends IService<SysUserRole> {

    /**
     * 根据角色id删除关联
     * @param roleId
     * @return
     */
    int deleteByRoleId(@NonNull Long roleId);

    /**
     * 根据用户id删除关联
     * @param userId
     * @return
     */
    int deleteByUserId(@NonNull Long userId);

    /**
     * 为新用户设置默认角色
     * @param userId 用户Id
     */
    Boolean addDefaultRole(@NonNull Long userId);

    /**
     * 根据用户id查询关联
     * @param userId
     * @return
     */
    List<GetRoleListResponse> getRoleListByUserId(Long userId);

    Boolean saveRoleListByUserId(SaveUserRoleRequest request);
}
