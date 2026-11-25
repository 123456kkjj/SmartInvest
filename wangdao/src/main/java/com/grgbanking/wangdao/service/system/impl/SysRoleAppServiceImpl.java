package com.grgbanking.wangdao.service.system.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.grgbanking.wangdao.domain.model.SysRoleApp;
import com.grgbanking.wangdao.domain.model.SysUserRole;
import com.grgbanking.wangdao.mapper.SysRoleAppMapper;
import com.grgbanking.wangdao.service.system.ISysRoleAppService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
public class SysRoleAppServiceImpl
        extends ServiceImpl<SysRoleAppMapper, SysRoleApp>
        implements ISysRoleAppService {

    @Override
    public boolean deleteByRoleId(Long roleId) {
        return baseMapper.deleteByRoleId(roleId) > 0;
    }

    @Override
    public boolean deleteByAppId(Long appId, Integer appType) {
        return baseMapper.deleteByAppId(appId, appType) > 0;
    }

    @Override
    public List<SysRoleApp> selectByRoleId(Long roleId) {
        return list(Wrappers.<SysRoleApp>lambdaQuery().eq(SysRoleApp::getRoleId, roleId));
    }

    @Override
    public List<SysRoleApp> selectByRoleId(Long roleId, Integer appType) {
        return list(Wrappers.<SysRoleApp>lambdaQuery().eq(SysRoleApp::getRoleId, roleId).eq(SysRoleApp::getAppType, appType));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean saveAuth(Long roleId, Set<Long> appIds, Integer appType) {
        List<SysRoleApp> list = appIds.stream()
                .map(appId -> new SysRoleApp(roleId, appId, appType)).collect(Collectors.toList());
        return this.saveBatch(list);
    }

    @Override
    public Set<Long> getUserAuth(@NotNull Long userId, Integer appType) {
        if (Objects.isNull(userId)) {
            return Sets.newHashSet();
        }

        List<SysRoleApp> list = baseMapper.selectJoinList(SysRoleApp.class, new MPJLambdaWrapper<SysRoleApp>()
                .leftJoin(SysUserRole.class, SysUserRole::getRoleId, SysRoleApp::getRoleId)
                .selectAll(SysRoleApp.class)
                .eq(SysUserRole::getUserId, userId)
                .eq(SysRoleApp::getAppType, appType)
        );

        return Optional.ofNullable(list).orElse(Lists.newArrayList())
                .stream().map(SysRoleApp::getAppId)
                .collect(Collectors.toSet());
    }
}
