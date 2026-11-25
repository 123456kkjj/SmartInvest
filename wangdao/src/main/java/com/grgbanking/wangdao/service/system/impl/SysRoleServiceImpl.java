package com.grgbanking.wangdao.service.system.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Assert;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.grgbanking.wangdao.base.config.SystemUserConfig;
import com.grgbanking.wangdao.base.constant.AppTypeConstants;
import com.grgbanking.wangdao.base.constant.RoleTypeEnum;
import com.grgbanking.wangdao.base.security.AuthenticationContextHolder;
import com.grgbanking.wangdao.converter.SysRoleConverter;
import com.grgbanking.wangdao.domain.model.SysRole;
import com.grgbanking.wangdao.domain.model.SysRoleApp;
import com.grgbanking.wangdao.domain.model.SysUser;
import com.grgbanking.wangdao.domain.model.SysUserRole;
import com.grgbanking.wangdao.domain.param.role.*;
import com.grgbanking.wangdao.mapper.SysRoleMapper;
import com.grgbanking.wangdao.mapper.SysRoleMenuMapper;
import com.grgbanking.wangdao.mapper.SysUserMapper;
import com.grgbanking.wangdao.mapper.SysUserRoleMapper;
import com.grgbanking.wangdao.service.system.ISysRoleAppService;
import com.grgbanking.wangdao.service.system.ISysRoleService;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author lijiheng
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysRoleServiceImpl
        extends ServiceImpl<SysRoleMapper, SysRole>
        implements ISysRoleService {

    private final SysRoleConverter roleConverter;
    private final SysUserRoleMapper userRoleMapper;
    private final SysRoleMapper sysRoleMapper;
    private final SysRoleMenuMapper roleMenuMapper;
    private final SysUserMapper sysUserMapper;
    private final SystemUserConfig systemUserConfig;
    private final ISysRoleAppService roleAppService;


    @Override
    public List<GetRoleListResponse> getRoleList() {
        List<SysRole> roles = this.baseMapper.selectList(Wrappers.<SysRole>lambdaQuery().orderByAsc(SysRole::getCreateTime));
        return roleConverter.entitiesToListResponses(roles);
    }

    @Override
    public GetRoleDetailResponse getRoleById(@NonNull Long id) {
        return roleConverter.entityToDetailResponse(getRoleByIdThrowExceptionIfNotFound(id));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int createRole(SaveRoleRequest request) {

        this.validateData(null, request);

        SysRole role = roleConverter.createRequestToEntity(request);

        role.setRoleType(RoleTypeEnum.CUSTOM.getValue());

        int insert = this.baseMapper.insert(role);

        if (request.isDefaultFlag()) {
            this.applyAllUser(role.getId());
        }

        return insert;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateRole(@NonNull Long id, @NonNull SaveRoleRequest request) {
        SysRole role = getRoleByIdThrowExceptionIfNotFound(id);

        this.validateData(id, request);

        roleConverter.updateRequestToEntity(request, role);

        int update = this.baseMapper.updateById(role);

        if (request.isDefaultFlag()) {
            this.applyAllUser(role.getId());
        }

        return update;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public int deleteRoleById(@NonNull Long id) {
        getRoleByIdThrowExceptionIfNotFound(id);

        int i = this.baseMapper.deleteById(id);

        // 删除对应用户-角色的关联关系
        userRoleMapper.deleteByRoleId(id);

        // 删除对应角色-菜单的关联关系
        roleMenuMapper.deleteByRoleId(id);

        // 删除角色-应用权限
        roleAppService.deleteByRoleId(id);

        return i;
    }

    @Override
    public int updateStatus(Long id, Integer status) {
        SysRole role = new SysRole();
        role.setId(id);
        role.setStatus(status);
        return this.baseMapper.update(role, Wrappers.<SysRole>lambdaUpdate().set(SysRole::getStatus, status).eq(SysRole::getId, id));
    }

    @Override
    public IPage<SysRole> pageQuery(PageQueryRole pageQueryRole) {
        Page<SysRole> iPage = new Page<>(pageQueryRole.getPageNo(), pageQueryRole.getPageSize());
        Page<SysRole> page = sysRoleMapper.selectPage(iPage, Wrappers.<SysRole>lambdaQuery()
                .like(Objects.nonNull(pageQueryRole.getName()), SysRole::getName, pageQueryRole.getName())
                .like(Objects.nonNull(pageQueryRole.getCode()), SysRole::getCode, pageQueryRole.getCode())
                .ge(Objects.nonNull(pageQueryRole.getStartTime()), SysRole::getCreateTime, pageQueryRole.getStartTime())
                .le(Objects.nonNull(pageQueryRole.getEndTime()), SysRole::getCreateTime, pageQueryRole.getEndTime())
                .eq(Objects.nonNull(pageQueryRole.getStatus()), SysRole::getStatus, pageQueryRole.getStatus())
                .isNotNull(SysRole::getId)
                .orderByAsc(SysRole::getRoleOrder)
                .orderByDesc(SysRole::getCreateTime)
        );
        return page;
    }

    private void validateData(Long id, SaveRoleRequest request){
        //校验角色名称或者编码是否已存在
        SysRole sameNameRole = this.baseMapper.selectOne(Wrappers.<SysRole>lambdaQuery()
                .ne(Objects.nonNull(id), SysRole::getId, id)
                .eq(SysRole::getName, request.getName())
        );
        Assert.isNull(sameNameRole, "角色名称已存在");

        SysRole sameCodeRole = this.baseMapper.selectOne(Wrappers.<SysRole>lambdaQuery()
                .ne(Objects.nonNull(id), SysRole::getId, id)
                .eq(SysRole::getCode, request.getCode())
        );
        Assert.isNull(sameCodeRole, "角色编码已存在");
    }

    private SysRole getRoleByIdThrowExceptionIfNotFound(@NonNull Long id) {
        SysRole role = this.baseMapper.selectById(id);
        Assert.notNull(role, "找不到角色");
        return role;
    }

    /**
     * 检索现有用户是否关联默认角色，未关联则关联默认角色
     */
    private void applyAllUser(Long roleId) {
        String adminRole = systemUserConfig.getAdminRole();
        Long userId = AuthenticationContextHolder.getUserId();

        List<SysRole> roleList = baseMapper.selectByUserId(userId);
        Set<String> roleCodeSet = roleList.stream().map(SysRole::getCode).collect(Collectors.toSet());
        Assert.isTrue(roleCodeSet.contains(adminRole), "只有{}角色才能进行[同步至所有用户]的操作", adminRole);

        // 修改角色默认选项
        SysRole sysRole = new SysRole();
        sysRole.setId(roleId);
        sysRole.setDefaultFlag(true);
        baseMapper.updateById(sysRole);

        List<SysUser> userList = sysUserMapper.selectListWithoutRole(roleId);

        for (SysUser user : userList) {
            SysUserRole sysUserRole = new SysUserRole();
            sysUserRole.setRoleId(roleId);
            sysUserRole.setUserId(user.getId());
            userRoleMapper.insert(sysUserRole);
        }
    }

    /**********************************************助手&模型相关***************************************************/

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean saveAppAuth(SaveRoleAuthRequest request) {
        Long roleId = request.getRoleId();
        this.getRoleByIdThrowExceptionIfNotFound(roleId);

        //删除原有关系列表
        roleAppService.deleteByRoleId(roleId);

        //助手 - 新增关系
        Set<Long> assistantIds = request.getAssistantIds();
        if (CollectionUtil.isNotEmpty(assistantIds)) {
            roleAppService.saveAuth(roleId, assistantIds, AppTypeConstants.ASSISTANT.getValue());
        }

        //模型 - 新增关系
        Set<Long> botIds = request.getBotIds();
        if (CollectionUtil.isNotEmpty(botIds)) {
            roleAppService.saveAuth(roleId, botIds, AppTypeConstants.BOT.getValue());
        }

        //悟道 - 新增关系
        Set<Long> wdIds = request.getWdIds();
        if (CollectionUtil.isNotEmpty(wdIds)) {
            roleAppService.saveAuth(roleId, wdIds, AppTypeConstants.WUDAO.getValue());
        }

        return true;
    }

    @Override
    public GetRoleAuthResponse getAppAuth(Long roleId) {
        // 根据角色ID进行查询
        List<SysRoleApp> list = roleAppService.selectByRoleId(roleId);

        Set<Long> assistantIds = list.stream()
                .filter(a -> AppTypeConstants.ASSISTANT.equalsValue(a.getAppType()))
                .map(SysRoleApp::getAppId).collect(Collectors.toSet());

        Set<Long> botIds = list.stream()
                .filter(a -> AppTypeConstants.BOT.equalsValue(a.getAppType()))
                .map(SysRoleApp::getAppId).collect(Collectors.toSet());

        Set<Long> wdIds = list.stream()
                .filter(a -> AppTypeConstants.WUDAO.equalsValue(a.getAppType()))
                .map(SysRoleApp::getAppId).collect(Collectors.toSet());

        return new GetRoleAuthResponse(roleId, assistantIds, botIds, wdIds);
    }
}
