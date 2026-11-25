package com.grgbanking.wangdao.controller.sys;

import com.grgbanking.wangdao.base.annotation.RepeatSubmit;
import com.grgbanking.wangdao.base.entity.R;
import com.grgbanking.wangdao.base.entity.RPage;
import com.grgbanking.wangdao.domain.param.apply.AuditApplyUserRequest;
import com.grgbanking.wangdao.domain.param.apply.BatchAuditRequest;
import com.grgbanking.wangdao.domain.param.apply.GetApplyUserDetailResponse;
import com.grgbanking.wangdao.domain.param.apply.GetApplyUserListRequest;
import com.grgbanking.wangdao.service.system.IApplyUserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * @author zting5
 * @description
 * @date 2023/8/29 11:44
 * @since
 */
@Slf4j
@RestController
@Api(tags = "管理 - 用户申请")
@RequestMapping("/manage/sys/apply")
@RequiredArgsConstructor
public class ApplyUserController {

    private final IApplyUserService applyUserService;

    @ApiOperation(value = "查询申请用户列表", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE, notes = "")
    @PostMapping("/page")
    public RPage<GetApplyUserDetailResponse> getApplyUserList(@ApiParam(name = "request", value = "查询参数")
                                                              @RequestBody GetApplyUserListRequest request) {
        return RPage.build(applyUserService.getApplyUserList(request));
    }

    @ApiOperation(value = "查询用户详情", produces = MediaType.APPLICATION_JSON_VALUE, notes = "")
    @GetMapping("/{id}")
    public R<GetApplyUserDetailResponse> getUserInfoById(@ApiParam(name = "id", value = "用户主键", required = true)
                                                         @PathVariable Long id) {
        return R.ok(applyUserService.getUserInfoById(id));
    }

    @ApiOperation(value = "审核用户", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE, notes = "")
    @PostMapping(value = "/audit")
    @RepeatSubmit(expireSeconds = 2)
    public R<Integer> auditApplyUser(@ApiParam(name = "request", value = "审核参数", required = true)
                                     @Valid @RequestBody AuditApplyUserRequest request) {
        return R.ok(applyUserService.auditApplyUser(request));
    }

    @ApiOperation(value = "批量审核", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE, notes = "")
    @PostMapping(value = "/batchAudit")
    @RepeatSubmit(expireSeconds = 2)
    public R<Integer> batchAudit(@ApiParam(name = "request", value = "审核参数", required = true)
                                     @Valid @RequestBody BatchAuditRequest request) {
        return R.ok(applyUserService.batchAudit(request));
    }

    @ApiOperation(value = "删除用户", produces = MediaType.APPLICATION_JSON_VALUE, notes = "")
    @DeleteMapping(value = "/{id}")
    @RepeatSubmit(expireSeconds = 2)
    public R<Boolean> removeById(@ApiParam(name = "id", value = "删除用户", required = true)
                                 @PathVariable Long id) {
        return R.ok(applyUserService.removeById(id));
    }

    @ApiOperation(value = "获取当前申请", produces = MediaType.APPLICATION_JSON_VALUE, notes = "")
    @GetMapping(value = "/currentApply")
    public R<GetApplyUserDetailResponse> getCurrentApply() {
        return R.ok(applyUserService.getCurrentApply());
    }
}