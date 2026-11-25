package com.grgbanking.wangdao.wudao.controller;

import com.grgbanking.wangdao.base.entity.R;
import com.grgbanking.wangdao.wudao.entity.vo.req.CommentAddReq;
import com.grgbanking.wangdao.wudao.service.WdCommentInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * @company 广州广电运通智能科技有限公司
 * @ClassName WudaoCommentController
 * @Description 悟道问答评价管理
 * @Author xiaoma
 * @Date 2025/5/19 9:43
 * @Version 1.0
 */

@RestController
@RequestMapping("wudao/comment")
@Api(tags = "悟道问答评价管理")
@Slf4j
public class WudaoCommentController {



    @Resource
    private WdCommentInfoService commentService;


    @ApiOperation(value = "添加评价")
    @PostMapping("addComment")
    public R<Void> addComment(@RequestBody @Valid CommentAddReq req) {
        commentService.addComment(req);
        return R.ok();
    }
}
