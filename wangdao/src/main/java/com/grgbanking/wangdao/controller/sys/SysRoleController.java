package com.grgbanking.wangdao.controller.sys;

import com.grgbanking.wangdao.base.entity.R;
import com.grgbanking.wangdao.base.entity.RPage;
import com.grgbanking.wangdao.domain.model.SysRole;
import com.grgbanking.wangdao.domain.model.SysRoleMenu;
import com.grgbanking.wangdao.domain.param.role.*;
import com.grgbanking.wangdao.service.system.ISysRoleMenuService;
import com.grgbanking.wangdao.service.system.ISysRoleService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author lijiheng
 */
@Api(tags = "管理 - 角色")
@RestController
@RequestMapping("/manage/sys/role")
public class SysRoleController {

    @Resource
    private ISysRoleService roleService;

    @Resource
    private ISysRoleMenuService sysRoleMenuService;


    @ApiOperation(value = "查询角色列表", produces = MediaType.APPLICATION_JSON_VALUE, notes = "")
    @GetMapping
    public R<List<GetRoleListResponse>> getRoleList() {
        return R.ok(roleService.getRoleList());
    }

    @ApiOperation("分页查询角色列表")
    @PostMapping("/pageQuery")
    public RPage<SysRole> pageQuery(@RequestBody @Valid PageQueryRole pageQueryRole){
        return RPage.build(roleService.pageQuery(pageQueryRole));
    }

    @ApiOperation(value = "查询角色详情", produces = MediaType.APPLICATION_JSON_VALUE, notes = "")
    @GetMapping("/{id}")
    public R<GetRoleDetailResponse> getRoleById(@ApiParam(name = "id", value = "角色主键", required = true)
                                                    @PathVariable Long id) {
        return R.ok(roleService.getRoleById(id));
    }

    @ApiOperation(value = "新增角色", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE, notes = "")
    @PostMapping
    public R<String> createRole(@ApiParam(name = "request", value = "JSON 参数", required = true)
                                 @Valid @RequestBody SaveRoleRequest request) {
        int result = roleService.createRole(request);
        return R.ok();
    }

    @ApiOperation(value = "编辑角色", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE, notes = "")
    @PutMapping("/{id}")
    public R<String> updateRole(@ApiParam(name = "id", value = "角色主键", required = true)
                                     @PathVariable Long id,
                                @ApiParam(name = "request", value = "JSON 参数", required = true)
                                 @Valid @RequestBody SaveRoleRequest request) {
        int result = roleService.updateRole(id, request);
        return R.ok();
    }

    @ApiOperation(value = "修改状态", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE, notes = "")
    @PutMapping("/updateStatus/{id}/{status}")
    public R<String> updateStatus(@ApiParam(name = "id", value = "角色主键", required = true)
                                @PathVariable Long id,
                                @ApiParam(name = "status", value = "状态（0：启用，1：禁用）", required = true)
                                @PathVariable Integer status) {
        int result = roleService.updateStatus(id, status);
        return R.ok();
    }

    @ApiOperation(value = "删除角色", produces = MediaType.APPLICATION_JSON_VALUE, notes = "")
    @DeleteMapping(value = "/{id}")
    public R<String> deleteRoleById(@ApiParam(name = "id", value = "角色主键", required = true)
                                        @PathVariable Long id) {
        int result = roleService.deleteRoleById(id);
        return R.ok();
    }

    @ApiOperation(value = "获取指定角色的可用菜单id(菜单id以列表形式返回，无层级关系，前端需要先获取整个菜单的树形结构,根据返回的列表id激活对应的item)")
    @GetMapping("/menuTree/{roleId}")
    public R<List<Long>> getMenuTreeOfSpecifiedRole(@ApiParam(name = "roleId", value="角色主键", required = true)
                                                                   @PathVariable Long roleId){
        List<SysRoleMenu> list = sysRoleMenuService.getRoleMenuListByRoleId(roleId);
        List<Long> res = list.stream().map(item -> item.getMenuId()).collect(Collectors.toList());
        return R.ok(res);
    }

    @ApiOperation(value = "修改指定角色的角色-菜单关系")
    @PostMapping("/menuList")
    public R<Boolean> saveRoleListOfSpecifiedUser(@RequestBody @Valid UpdateRoleMenuRequest request){
        return R.ok(sysRoleMenuService.updateRoleMenuByRoleId(request));
    }

    @ApiOperation(value = "保存角色应用权限")
    @PostMapping("/saveAppAuth")
    public R<Boolean> saveAppAuth(@RequestBody @Valid SaveRoleAuthRequest request){
        return R.ok(roleService.saveAppAuth(request));
    }

    @ApiOperation(value = "获取指定角色应用权限")
    @GetMapping("/appAuth/{roleId}")
    public R<GetRoleAuthResponse> getAppAuth(@ApiParam(name = "roleId", value="角色主键", required = true)
                                                    @PathVariable Long roleId){
        return R.ok(roleService.getAppAuth(roleId));
    }

}
