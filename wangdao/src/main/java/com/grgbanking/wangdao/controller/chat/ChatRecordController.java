package com.grgbanking.wangdao.controller.chat;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.lang.Assert;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.grgbanking.wangdao.base.entity.R;
import com.grgbanking.wangdao.base.entity.RPage;
import com.grgbanking.wangdao.domain.model.ChatRecord;
import com.grgbanking.wangdao.domain.param.chat.*;
import com.grgbanking.wangdao.domain.param.model.PageQueryChatRecord;
import com.grgbanking.wangdao.service.chat.IChatRecordService;
import com.grgbanking.wangdao.service.chat.IChatSseService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.Date;
import java.util.List;

/**
 * @author ryan
 */
@RestController
@Api(tags = "聊天 - 历史记录")
@RequestMapping("chat/record")
public class ChatRecordController {

    @Resource
    private IChatRecordService baseService;
    @Resource
    private IChatSseService chatSseService;

    @ApiOperation(value = "提问(SSE响应)", notes = "响应answer值可能为null")
    @PostMapping("/question")
    public R<ChatQuestionResponse> create(@RequestBody @Validated AssistantQuestionRequest request){
        ChatQuestionResponse response = chatSseService.question(request);
        return R.ok(response);
    }

    @ApiOperation(value = "关联词", notes = "响应data值可能为null")
    @PostMapping("/keyword")
    public R<JSONObject> keyword(@RequestBody @Validated ChatKeywordRequest request){
        JSONObject response = chatSseService.keyword(request);
        return R.ok(response);
    }

    @ApiOperation("按批次删除")
    @DeleteMapping("/chatNo/{chatNo}")
    public R<String> deleteByChatNo(@ApiParam("流水号") @PathVariable String chatNo){
        baseService.deleteByChatNo(chatNo);
        return R.ok();
    }

    @ApiOperation("按id删除")
    @DeleteMapping("/id/{id}")
    public R<String> deleteById(@ApiParam("记录主键") @PathVariable Long id){
        baseService.deleteById(id);
        return R.ok();
    }

    @GetMapping("/detail/{id}")
    public R<ChatRecord> getById(@ApiParam("主键") @PathVariable Long id){
        return R.ok(baseService.getById(id));
    }

    @ApiOperation("应用历史对话-列表")
    @GetMapping("historyList/{modelId}")
    public R<List<ChatRecord>> historyListForModel(@ApiParam("应用主键") @PathVariable Long modelId) {
        List<ChatRecord> chatRecords = baseService.historyListForModel(modelId);
        return R.ok(chatRecords);
    }
    @ApiOperation("模型历史对话-列表")
    @GetMapping("historyListForBot")
    public R<List<ChatRecord>> historyListForBot() {
        List<ChatRecord> chatRecords = baseService.historyListForBot();
        return R.ok(chatRecords);
    }

    @ApiOperation("历史对话-详情")
    @GetMapping("historyDetail/{chatNo}")
    public R<List<ChatRecordDetailResponse>> historyDetail(@ApiParam("流水号") @PathVariable String chatNo) {
        return R.ok(baseService.historyDetail(chatNo));
    }

    @ApiOperation("分页查询")
    @PostMapping("/pageQuery")
    public RPage<ChatRecordQueryResponse> pageQuery(@RequestBody @Valid PageQueryChatRecord request){
        return RPage.build(baseService.pageQuery(request));
    }

    @ApiOperation("反馈-点赞")
    @PostMapping("/feedback/{id}/like")
    public R<String> like(@ApiParam("主键") @PathVariable Long id){
        baseService.like(id);
        return R.ok();
    }

    @ApiOperation("反馈-点踩")
    @PostMapping("/feedback/{id}/dislike")
    public R<String> dislike(@ApiParam("主键") @PathVariable Long id,
                                      @RequestBody @Valid ChatFeedbackContentRequest request){
        baseService.dislike(id, request);
        return R.ok();
    }

    @ApiOperation("导出")
    @PostMapping("/export")
    public ResponseEntity<org.springframework.core.io.Resource> export(@RequestBody @Valid PageQueryChatRecord request) {
        List<ChatRecordExportModel> dataList = baseService.export(request);
        Assert.notEmpty(dataList, "无数据，导出终止");

        String json = JSON.toJSONString(dataList);
        String fileName = "data_".concat(DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN)).concat(".json");

        // 创建 ByteArrayResource 对象
        ByteArrayResource resource = new ByteArrayResource(json.getBytes());

        MediaType mediaType = MediaType.APPLICATION_OCTET_STREAM;
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\""+fileName+"\"")
                .contentType(mediaType)
                .body(resource);
    }
}