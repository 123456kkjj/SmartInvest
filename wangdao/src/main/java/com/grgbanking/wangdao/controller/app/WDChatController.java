package com.grgbanking.wangdao.controller.app;

import com.grgbanking.wangdao.base.entity.R;
import com.grgbanking.wangdao.domain.param.file.WDFileUploadReq;
import com.grgbanking.wangdao.domain.param.app.*;
import com.grgbanking.wangdao.domain.param.file.WDFileUploadResponse;
import com.grgbanking.wangdao.service.app.IWDChatService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;
import static org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE;

@RestController
@RequestMapping("/app/wd/chat")
@Api(tags = "应用 - 悟道问答")
@Slf4j
public class WDChatController {

    @Resource
    private IWDChatService chatService;


    @ApiOperation(value = "创建会话")
    @PostMapping("/createChat")
    public R<WDConversationCreateResp> createChat(@RequestBody @Validated WDConversationCreateReq req) {
        return R.ok(chatService.createConversation(req));
    }

    @ApiOperation(value = "发送信息", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @PostMapping("/sendMsg")
    public Flux<ServerSentEvent<String>> sendMsg(@RequestBody @Validated WDConversationChatReq req) {
        return chatService.sendMsg(req);
    }

    @ApiOperation(value = "会话列表")
    @PostMapping("/conversationList")
    public R<List<WDConversationListResp>> conversationList(@RequestBody @Validated WDConversationListReq req) {
        return R.ok(chatService.conversationList(req));
    }

    @ApiOperation(value = "会话详情")
    @PostMapping("/chatDetail")
    public R<List<WDConversationDetailResp>> conversationDetail(@RequestBody @Validated WDConversationDetailReq req) {
        return R.ok(chatService.conversationDetail(req));
    }

    @ApiOperation(value = "删除会话")
    @PostMapping("/deleteConversation")
    public R<String> deleteConversation(@RequestBody @Validated WDConversationDeleteReq req) {
        chatService.deleteConversation(req);
        return R.ok();
    }


    @ApiOperation(value = "停止会话")
    @PostMapping("/stopConversation")
    public R<String> stopConversation(@RequestBody @Validated WDConversationStopReq req) {
        chatService.stopConversation(req);
        return R.ok();
    }


    @ApiOperation(value = "文件上传", consumes = MULTIPART_FORM_DATA_VALUE, produces = APPLICATION_JSON_VALUE)
    @PostMapping("/fileUpload")
    public R<WDFileUploadResponse> fileUpload(@Valid WDFileUploadReq request) {
        return R.ok(chatService.fileUpload(request));
    }


    @ApiOperation(value = "获取推荐问题", produces = APPLICATION_JSON_VALUE)
    @PostMapping("/getRecommendQuestion")
    public R<List<String>> recommendQuestion(@RequestBody @Validated WDRecommendQuestionReq req) {
        return R.ok(chatService.recommendQuestion(req));
    }

}
