package com.grgbanking.wangdao.mapper;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.github.yulichang.base.MPJBaseMapper;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.grgbanking.wangdao.domain.model.SysRole;
import com.grgbanking.wangdao.domain.model.SysUserRole;
import lombok.NonNull;

import java.util.List;

/**
 * @author MrBird
 */
public interface SysRoleMapper extends MPJBaseMapper<SysRole> {

    default List<SysRole> selectByCode(@NonNull List<String> codeList) {
        return this.selectList(Wrappers.<SysRole>lambdaQuery().in(SysRole::getCode, codeList));
    }

    default List<SysRole> selectByUserId(@NonNull Long userId) {
        return selectJoinList(SysRole.class, new MPJLambdaWrapper<SysRole>()
                .leftJoin(SysUserRole.class, SysUserRole::getRoleId, SysRole::getId)
                .selectAll(SysRole.class)
                .eq(SysUserRole::getUserId, userId)
        );
    }

    /**
     * 查询只拥有某一个助手权限的角色
     * @param assistantId 助手ID
     */
    default List<SysRole> selectListWithOnlyOneAssistant(Long assistantId) {
        return selectList(Wrappers.<SysRole>lambdaQuery()
                .inSql(SysRole::getId,
                        "SELECT role_id FROM sys_role_model WHERE model_id = " + assistantId
                                + " GROUP BY role_id HAVING COUNT(model_id) = 1"
                )
        );
    }
}