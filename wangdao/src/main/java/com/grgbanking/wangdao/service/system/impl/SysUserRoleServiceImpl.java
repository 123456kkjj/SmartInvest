package com.grgbanking.wangdao.service.system.impl;

import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import com.grgbanking.wangdao.converter.SysRoleConverter;
import com.grgbanking.wangdao.domain.model.SysRole;
import com.grgbanking.wangdao.domain.model.SysUserRole;
import com.grgbanking.wangdao.domain.param.role.GetRoleListResponse;
import com.grgbanking.wangdao.domain.param.user.SaveUserRoleRequest;
import com.grgbanking.wangdao.mapper.SysRoleMapper;
import com.grgbanking.wangdao.mapper.SysUserRoleMapper;
import com.grgbanking.wangdao.service.system.ISysUserRoleService;
import lombok.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author lijiheng
 */
@Service
public class SysUserRoleServiceImpl
        extends ServiceImpl<SysUserRoleMapper, SysUserRole>
        implements ISysUserRoleService {

    @Resource
    private SysRoleMapper roleMapper;

    @Resource
    private SysRoleConverter sysRoleConverter;

    @Resource
    private SysUserRoleMapper userRoleMapper;

    @Override
    public int deleteByRoleId(@NonNull Long roleId) {
        return this.baseMapper.deleteByRoleId(roleId);
    }

    @Override
    public int deleteByUserId(@NonNull Long userId) {
        return this.baseMapper.deleteByUserId(userId);
    }

    @Override
    public List<GetRoleListResponse> getRoleListByUserId(Long userId) {

        List<Long> roleIds = this.baseMapper.selectList(
                Wrappers.<SysUserRole>lambdaQuery().eq(SysUserRole::getUserId, userId)
        ).stream()
                .map(SysUserRole::getRoleId)
                .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(roleIds)) {
            return Lists.newArrayList();
        }

        List<SysRole> roleList = roleMapper.selectList(Wrappers.<SysRole>lambdaQuery().in(SysRole::getId, roleIds));

        if (CollectionUtils.isEmpty(roleList)) {
            return Lists.newArrayList();
        }

        return sysRoleConverter.entitiesToListResponses(roleList);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean addDefaultRole(@NonNull Long userId) {

        List<SysRole> roleList = roleMapper.selectList(Wrappers.<SysRole>lambdaQuery().eq(SysRole::isDefaultFlag, true));
        if (CollectionUtils.isEmpty(roleList)) {
            return false;
        }

        List<Long> roleIdList = roleList.stream().map(SysRole::getId).collect(Collectors.toList());
        SaveUserRoleRequest saveRequest = new SaveUserRoleRequest(userId, roleIdList);

        return this.saveRoleListByUserId(saveRequest);
    }


    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean saveRoleListByUserId(SaveUserRoleRequest request) {

        userRoleMapper.deleteByUserId(request.getUserId());

        List<SysUserRole> collect = request.getRoleIds().stream()
                .map(item -> new SysUserRole().setUserId(request.getUserId()).setRoleId(item))
                .collect(Collectors.toList());

        for (SysUserRole entity : collect) {
            userRoleMapper.insert(entity);
        }
        return true;
    }

}
