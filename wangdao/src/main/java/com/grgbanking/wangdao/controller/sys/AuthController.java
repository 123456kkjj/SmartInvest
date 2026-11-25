package com.grgbanking.wangdao.controller.sys;

import cn.hutool.core.collection.CollUtil;
import com.grgbanking.wangdao.base.config.SystemUserConfig;
import com.grgbanking.wangdao.base.entity.R;
import com.grgbanking.wangdao.domain.model.ChatAssistant;
import com.grgbanking.wangdao.domain.model.ChatBot;
import com.grgbanking.wangdao.domain.model.MenuDO;
import com.grgbanking.wangdao.domain.model.SysRoleMenu;
import com.grgbanking.wangdao.domain.param.auth.AuthPermissionInfoRespVO;
import com.grgbanking.wangdao.domain.param.role.GetRoleListResponse;
import com.grgbanking.wangdao.domain.param.user.SysUserModel;
import com.grgbanking.wangdao.service.chat.IChatAssistantService;
import com.grgbanking.wangdao.service.chat.IChatBotService;
import com.grgbanking.wangdao.service.system.IMenuService;
import com.grgbanking.wangdao.service.system.ISysRoleMenuService;
import com.grgbanking.wangdao.service.system.ISysUserRoleService;
import com.grgbanking.wangdao.service.system.ISysUserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @Description TODO
 * @Author ranyao
 * @Date 2024-11-18 15:56
 */
@Slf4j
@RestController
@RequestMapping("/auth")
@Api(tags = "管理 - 权限")
public class AuthController {

    @Resource
    private ISysUserService userService;
    @Resource
    private ISysUserRoleService userRoleService;
    @Resource
    private ISysRoleMenuService roleMenuService;
    @Resource
    private IMenuService menuService;
    @Resource
    private IChatAssistantService chatModelService;
    @Resource
    private IChatBotService chatBotService;
    @Resource
    private SystemUserConfig systemUserConfig;

    @GetMapping("/get-permission-info")
    @Operation(summary = "获取登录用户的权限信息")
    @ApiOperation("获取登录用户的权限信息")
    public R<AuthPermissionInfoRespVO> getPermissionInfo() {
        AuthPermissionInfoRespVO resp = new AuthPermissionInfoRespVO();

        // 获得用户信息
        SysUserModel user = userService.getCurrentUser();
        if (user == null) {
            return R.fail("用户错误");
        }
        resp.setUser(user);

        Long userId = user.getId();
        String username = user.getUsername();

        // 获得模型列表
        List<ChatAssistant> modelList = chatModelService.viewList();
        resp.setModelList(modelList);

        // 获得模型列表
        List<ChatBot> botList = chatBotService.viewList();
        resp.setBotList(botList);

        // 获得角色列表
        List<GetRoleListResponse> roleList = userRoleService.getRoleListByUserId(userId);
        List<Long> roleIdList = roleList.stream().map(GetRoleListResponse::getId).collect(Collectors.toList());
        Set<String> roleCodeSet = roleList.stream().map(GetRoleListResponse::getCode).collect(Collectors.toSet());
        resp.setRoles(roleCodeSet);

        // 获得菜单列表
        List<MenuDO> menuList;
        if (systemUserConfig.getAdminUser().equals(username)) {
            // admin账户无视权限管控，获取所有菜单
            menuList = menuService.getMenuList(new MenuDO());
            roleCodeSet.add(systemUserConfig.getAdminUser());
        } else {
            if (CollUtil.isEmpty(roleIdList)) {
                return R.ok(resp);
            }

            List<SysRoleMenu> roleMenuList = roleMenuService.getRoleMenuListByRoleIdList(roleIdList);
            if (CollUtil.isEmpty(roleMenuList)) {
                return R.ok(resp);
            }

            Set<Long> menuIdSet = roleMenuList.stream().map(SysRoleMenu::getMenuId).collect(Collectors.toSet());
            menuList = menuService.getMenuByIds(menuIdSet);
            if (CollUtil.isEmpty(menuList)) {
                return R.ok(resp);
            }
        }

        Set<String> permissions = menuList.stream().map(MenuDO::getPermissions).collect(Collectors.toSet());
        resp.setPermissions(permissions);

        menuList = menuService.filterDisableMenus(menuList);
        resp.setMenus(menuList);

        return R.ok(resp);
    }

}
