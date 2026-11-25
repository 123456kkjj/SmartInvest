package com.grgbanking.wangdao.controller.app;

import com.grgbanking.wangdao.base.entity.R;
import com.grgbanking.wangdao.base.entity.RPage;
import com.grgbanking.wangdao.domain.model.AppWDChatComment;
import com.grgbanking.wangdao.domain.param.app.WDChatCommentPageReq;
import com.grgbanking.wangdao.domain.param.app.WDChatCommentReq;
import com.grgbanking.wangdao.service.app.IWDCommentService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * @author futikang
 */
@Api(tags = "应用 - 悟道问答评价管理")
@RestController
@RequestMapping("/app/wd/chat/comment")
@Slf4j
public class WDCommentController {

    @Resource
    private IWDCommentService baseService;

    @ApiOperation(value = "新增评价")
    @PostMapping("add")
    public R<Void> addComment(@RequestBody @Valid WDChatCommentReq req) {
        baseService.addComment(req);
        return R.ok();
    }

    @ApiOperation(value = "分页查询")
    @PostMapping("/pageQuery")
    public RPage<AppWDChatComment> pageQuery(@RequestBody @Valid WDChatCommentPageReq request){
        return RPage.build(baseService.pageQuery(request));
    }
}
