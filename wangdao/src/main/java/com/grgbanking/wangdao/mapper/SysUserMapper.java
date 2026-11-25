package com.grgbanking.wangdao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.grgbanking.wangdao.domain.model.SysUser;
import com.grgbanking.wangdao.domain.param.user.PageQuerySysUser;
import com.grgbanking.wangdao.domain.param.user.SysUserModel;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;


/**
 * @author ryan
 * @version 1.0
 * @time 2023/6/25
 */
@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {

    Page<SysUserModel> queryData(IPage<SysUser> page, PageQuerySysUser query);

    /**
     * 查询未拥有某角色的用户列表
     * @param roleId 角色主键
     */
    default List<SysUser> selectListWithoutRole(Long roleId) {
        return selectList(Wrappers.<SysUser>lambdaQuery()
                .notInSql(SysUser::getId, "SELECT user_id FROM sys_role_user WHERE role_id = " + roleId)
        );
    }
}
