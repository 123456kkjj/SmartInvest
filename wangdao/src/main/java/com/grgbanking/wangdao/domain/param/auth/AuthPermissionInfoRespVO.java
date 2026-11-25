package com.grgbanking.wangdao.domain.param.auth;

import com.grgbanking.wangdao.domain.model.ChatBot;
import com.grgbanking.wangdao.domain.model.ChatAssistant;
import com.grgbanking.wangdao.domain.model.MenuDO;
import com.grgbanking.wangdao.domain.param.user.SysUserModel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Set;

@ApiModel(description = "管理后台 - 登录用户的权限信息 Response VO，额外包括用户信息和角色列表")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthPermissionInfoRespVO {

    @ApiModelProperty(value = "用户信息", required = true)
    private SysUserModel user;

    @ApiModelProperty(value = "角色标识数组", required = true)
    private Set<String> roles;

    @ApiModelProperty(value = "操作权限数组", required = true)
    private Set<String> permissions;

    @ApiModelProperty(value = "菜单树", required = true)
    private List<MenuDO> menus;

    @ApiModelProperty(value = "助手权限", required = true)
    List<ChatAssistant> modelList;

    @ApiModelProperty(value = "模型权限", required = true)
    List<ChatBot> botList;
}
