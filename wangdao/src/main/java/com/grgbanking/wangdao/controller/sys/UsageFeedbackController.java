package com.grgbanking.wangdao.controller.sys;

import com.grgbanking.wangdao.base.entity.R;
import com.grgbanking.wangdao.base.entity.RPage;
import com.grgbanking.wangdao.domain.param.usage.GetUsageFeedbackListResponse;
import com.grgbanking.wangdao.domain.param.usage.PageQueryUsageFeedback;
import com.grgbanking.wangdao.domain.param.usage.SaveUsageFeedbackRequest;
import com.grgbanking.wangdao.service.system.IUsageFeedbackService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * @author ryan
 */
@RestController
@Api(tags = "管理 - 意见反馈")
@RequestMapping("usage/feedback")
public class UsageFeedbackController {

    @Resource
    private IUsageFeedbackService baseService;

    @ApiOperation(value = "新增")
    @PostMapping(value = "")
    public R<String> create(@RequestBody @Validated SaveUsageFeedbackRequest request){
        baseService.create(request);
        return R.ok();
    }

    @ApiOperation(value = "处理")
    @PutMapping(value = "/{id}")
    public R<String> handle(@ApiParam(name = "id", value = "主键", required = true) @PathVariable Long id){
        baseService.handleById(id);
        return R.ok();
    }

    @ApiOperation("删除")
    @DeleteMapping("/{id}")
    public R<String> delete(@ApiParam(name = "id", value = "主键", required = true) @PathVariable Long id){
        baseService.deleteById(id);
        return R.ok();
    }

    @ApiOperation("分页")
    @PostMapping("/pageQuery")
    public RPage<GetUsageFeedbackListResponse> pageQuery(@RequestBody @Valid PageQueryUsageFeedback request){
        return RPage.build(baseService.pageQuery(request));
    }

}