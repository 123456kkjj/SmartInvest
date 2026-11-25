package com.grgbanking.wangdao.service.system;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.grgbanking.wangdao.domain.model.SysRole;
import com.grgbanking.wangdao.domain.param.role.*;
import lombok.NonNull;

import javax.validation.Valid;
import java.util.List;

/**
 * @author MrBird
 */
public interface ISysRoleService extends IService<SysRole> {

    /**
     * 查询角色列表
     *
     * @return 角色列表
     */
    List<GetRoleListResponse> getRoleList();


    /**
     * 查询角色详情
     *
     * @param id 角色主键
     * @return 角色详情
     */
    GetRoleDetailResponse getRoleById(@NonNull Long id);

    /**
     * 创建角色
     *
     * @param request 请求参数
     * @return 影响行数
     */
    int createRole(SaveRoleRequest request);

    /**
     * 更新角色
     *
     * @param id      角色主键
     * @param request 请求参数
     * @return 影响行数
     */
    int updateRole(@NonNull Long id, @NonNull SaveRoleRequest request);

    /**
     * 删除角色
     *
     * @param id 角色主键
     * @return 影响行数
     */
    int deleteRoleById(@NonNull Long id);

    /**
     * 更新角色状态
     *
     * @param id     角色主键
     * @param status 状态
     * @return 影响行数
     */
    int updateStatus(Long id, Integer status);
    /**
     * 分页查询角色列表
     *
     * @param pageQueryRole 分页查询参数
     * @return 角色分页列表
     */
    IPage<SysRole> pageQuery(@Valid PageQueryRole pageQueryRole);

    /**
     * 修改角色可用助手列表
     * @return Boolean 是否更新成功
     */
    Boolean saveAppAuth(@Valid SaveRoleAuthRequest request);

    /**
     * 获取角色可使用的助手id列表和模型id列表
     */
    GetRoleAuthResponse getAppAuth(Long roleId);
}
