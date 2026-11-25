package com.grgbanking.wangdao.controller.sys;

import cn.hutool.core.lang.Assert;
import com.grgbanking.wangdao.base.annotation.LogOperation;
import com.grgbanking.wangdao.base.entity.R;
import com.grgbanking.wangdao.base.entity.RPage;
import com.grgbanking.wangdao.domain.param.model.GetChatModelViewResponse;
import com.grgbanking.wangdao.domain.param.role.GetRoleListResponse;
import com.grgbanking.wangdao.domain.param.user.*;
import com.grgbanking.wangdao.service.chat.IChatAssistantService;
import com.grgbanking.wangdao.service.chat.IChatAuthService;
import com.grgbanking.wangdao.service.system.ISysUserRoleService;
import com.grgbanking.wangdao.service.system.ISysUserService;
import com.wuwenze.poi.ExcelKit;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.util.List;

/**
 *
 * @author ryan
 * @version 1.0
 * @time 2023/6/25
 */
@Slf4j
@RestController
@RequestMapping("/manage/sys/user")
@Api(tags = "管理 - 用户")
public class SysUserController {

    @Resource
    private ISysUserService sysUserService;
    @Resource
    private IChatAssistantService chatModelService;
    @Resource
    private IChatAuthService chatAuthService;
    @Resource
    private ISysUserRoleService sysUserRoleService;

    @ApiOperation("添加系统用户")
    @LogOperation("添加系统用户操作")
    @PostMapping("/insertSysUser")
    public R<String> insertSysUser(@RequestBody @Valid SaveSysUserModel saveSysUserModel){
        sysUserService.saveSysUser(saveSysUserModel);
        return R.ok();
    }

    @ApiOperation("软删除系统用户")
    @LogOperation("软删除系统用户")
    @DeleteMapping("/deleteSysUser")
    public R<String> deleteSysUser(@RequestBody @Valid OperateModelById operaModelById){
        sysUserService.deleteSysUser(operaModelById.getId());
        return R.ok();
    }

    @ApiOperation("修改系统用户信息")
    @LogOperation("修改系统用户信息")
    @PutMapping("/{id}/updateSysUser")
    public R<String> updateSysUser(@ApiParam(name = "id", value = "主键", required = true)
                                   @PathVariable Long id,
            @RequestBody @Valid SaveSysUserModel saveSysUserModel) {
        sysUserService.updateSysUser(id, saveSysUserModel);
        return R.ok();
    }

    @ApiOperation(value = "当前用户修改密码", consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE, notes = "开发完成")
    @PutMapping("/updatePassword")
    public R<Integer> updatePassword(@ApiParam(name = "oldPassword", value = "旧密码", required = true)
                                     @RequestParam String oldPassword,
                                     @ApiParam(name = "newPassword", value = "新密码", required = true)
                                     @RequestParam String newPassword) {
        return R.ok(sysUserService.updatePassword(oldPassword, newPassword));
    }

    @ApiOperation(value = "重置用户密码(admin专用，直接覆盖原密码)", consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE, notes = "开发完成")
    @PutMapping("/{id}/resetPassword")
    public R<Integer> resetUserPassword(@ApiParam(name = "id", value = "用户主键", required = true)
                                         @PathVariable Long id,
                                         @ApiParam(name = "password", value = "新密码", required = true)
                                         @RequestParam String password) {
        return R.ok(sysUserService.resetUserPassword(id, password));
    }

    @ApiOperation(value = "查看用户密码(admin账号专用)")
    @GetMapping("/{id}/viewPassword")
    public R<String> viewUserPassword(@ApiParam(name = "id", value = "用户主键", required = true)
                                        @PathVariable Long id) {
        return R.ok(sysUserService.viewUserPassword(id));
    }

    @ApiOperation("查询所有系统用户")
    @GetMapping("/listAll")
    public R<List<SysUserModel>> listAll() {
        return R.ok(sysUserService.listAll());
    }

    @ApiOperation("根据id查询系统用户")
    @PostMapping("/queryById")
    public R<SysUserModel> queryById(@RequestBody @Valid OperateModelById operateModelById) {
        return R.ok(sysUserService.queryById(operateModelById.getId()));
    }

    @ApiOperation("分页查询系统用户")
    @PostMapping("/pageQuery")
    public RPage<SysUserModel> pageQuery(@RequestBody @Valid PageQuerySysUser pageQuerySysUser) {
        return RPage.build(sysUserService.pageQuery(pageQuerySysUser));
    }

    @ApiOperation("导出用户")
    @PostMapping("/exportData")
    public void export(@RequestBody @Valid PageQuerySysUser query, HttpServletResponse response) {
        List<ExportUserModel> dataList = sysUserService.exportData(query);
        Assert.notEmpty(dataList, "无数据，导出终止");

        ExcelKit.$Export(ExportUserModel.class, response).downXlsx(dataList, false);
    }

    @ApiOperation("导入用户模板下载")
    @GetMapping("/importDataTemplate")
    public void importDataTemplate(HttpServletResponse response) {
        sysUserService.templateDownload(response);
    }



    @ApiOperation(value = "查询当前用户", produces = MediaType.APPLICATION_JSON_VALUE, notes = "开发完成")
    @GetMapping("/current")
    public R<SysUserModel> getCurrentUser() {
        return R.ok(sysUserService.getCurrentUser());
    }

    @ApiOperation(value = "获取指定用户的角色列表")
    @GetMapping("/roleList/{userId}")
    public R<List<GetRoleListResponse>> getRoleListOfSpecifiedUser(@ApiParam(name = "userId", value="用户主键", required = true)
                                                                       @PathVariable Long userId){
        return R.ok(sysUserRoleService.getRoleListByUserId(userId));
    }

    @ApiOperation(value = "查询用户模型权限", produces = MediaType.APPLICATION_JSON_VALUE, notes = "开发完成")
    @GetMapping("/{userId}/models")
    public R<List<GetChatModelViewResponse>> getUserModels(@ApiParam(name = "userId", value = "用户主键", required = true) @PathVariable Long userId) {
        return R.ok(chatModelService.getViewListByUserId(userId, Boolean.TRUE));
    }

    @ApiOperation(value = "更新用户模型权限", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE, notes = "开发完成")
    @PostMapping("/{userId}/models")
    public R<Boolean> saveUserAuth(@ApiParam(name = "userId", value = "用户主键", required = true)
                                   @PathVariable Long userId,
                                   @ApiParam(name = "modelIds", value = "模型主键列表", required = true)
                                   @RequestBody SaveUserModelRequest request) {
        boolean result = chatAuthService.save(request.getModelIds(), userId);
        return R.ok(result);
    }

    @ApiOperation(value = "修改指定用户的角色列表")
    @PostMapping("/roleList")
    public R<Boolean> saveRoleListOfSpecifiedUser(@RequestBody @Valid SaveUserRoleRequest request){
        return R.ok(sysUserRoleService.saveRoleListByUserId(request));
    }

    @ApiOperation(value = "批量导入用户")
    @PostMapping("/importData")
    public R<List<String> > importData(@Validated MultipartFile file) throws IOException {
        return R.ok(sysUserService.importData(file));
    }
}
