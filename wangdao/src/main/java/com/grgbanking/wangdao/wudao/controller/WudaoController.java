package com.grgbanking.wangdao.wudao.controller;

import com.grgbanking.wangdao.base.entity.R;
import com.grgbanking.wangdao.base.entity.RPage;
import com.grgbanking.wangdao.wudao.entity.vo.req.*;
import com.grgbanking.wangdao.wudao.entity.vo.resp.ChatDetailResp;
import com.grgbanking.wangdao.wudao.entity.vo.resp.ChatListResp;
import com.grgbanking.wangdao.wudao.entity.vo.resp.FileUploadResp;
import com.grgbanking.wangdao.wudao.service.WudaoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import javax.annotation.Resource;
import java.util.List;

/**
 * @company 广州广电运通智能科技有限公司
 * @ClassName TestController
 * @Description
 * @Author xiaoma
 * @Date 2025/4/30 8:36
 * @Version 1.0
 */

@RestController
@RequestMapping("wudao")
@Api(tags = "悟道会话模块")
@Slf4j
public class WudaoController {


    @Resource
    private WudaoService wudaoService;



//    @ApiOperation(value = "创建会话")
//    @PostMapping("/createChat")
//    public R<CreateChatResp> createChat(@RequestBody @Validated CreateChatReq req) {
//        return R.ok(wudaoService.createChat(req));
//    }


    @ApiOperation(value = "发送信息", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @PostMapping("/sendMsg")
    public Flux<ServerSentEvent<String>> sendMsg(@RequestBody @Validated ChatReq req) {
        return wudaoService.sendMsg(req);
    }


//    @ApiOperation(value = "发送信息V2", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
//    @PostMapping("/sendMsgV2")
//    public Flux<ServerSentEvent<String>> sendMsgV2(@RequestBody ChatReq req) {
//        return wudaoService.sendMsgV2(req);
//    }

    @ApiOperation(value = "会话列表")
    @PostMapping("/chatList")
    public R<RPage<ChatListResp>> chatList(@RequestBody @Validated ChatListReq req) {
        return R.ok(wudaoService.chatList(req));
    }


    @ApiOperation(value = "会话详情")
    @PostMapping("/chatDetail")
    public R<RPage<ChatDetailResp>> chatDetail(@RequestBody @Validated ChatDetailReq req) {
        return R.ok(wudaoService.chatDetail(req));
    }


    @ApiOperation(value = "删除会话")
    @PostMapping("/deleteChat")
    public R<String> deleteChat(@RequestBody @Validated ChatDeleteReq req) {
        wudaoService.deleteChat(req);
        return R.ok();
    }


    @ApiOperation(value = "停止会话")
    @PostMapping("/chatStop")
    public R<String> chatStop(@RequestBody @Validated ChatStopReq req) {
        wudaoService.chatStop(req);
        return R.ok();
    }


    @ApiOperation(value = "获取推荐问")
    @PostMapping("/getRecommendQuestion")
    public R<List<String>> getRecommendQuestion(@RequestBody @Validated RecommendQuestionReq req) {
        return R.ok(wudaoService.recommendQuestion(req));
    }


    @ApiOperation(value = "文件上传")
    @PostMapping(value = "/fileUpload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public R<FileUploadResp> fileUpload(@ModelAttribute FileUploadReq req) {
        return R.ok(wudaoService.fileUpload(req));
    }


}
