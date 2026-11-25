package com.grgbanking.wangdao.controller.chat;

import com.grgbanking.wangdao.base.annotation.LogOperation;
import com.grgbanking.wangdao.base.entity.R;
import com.grgbanking.wangdao.base.entity.RPage;
import com.grgbanking.wangdao.domain.model.ChatBot;
import com.grgbanking.wangdao.domain.param.model.*;
import com.grgbanking.wangdao.service.chat.IChatBotService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@Api(tags = "聊天 - 模型")
@RequestMapping("chat/bot")
public class ChatBotController {

    @Resource
    private IChatBotService baseService;

    @LogOperation("创建模型")
    @ApiOperation(value = "创建模型")
    @PostMapping(value = "")
    public R<String> create(@RequestBody @Validated SaveChatBotRequest request){
        baseService.create(request);
        return R.ok();
    }

    @LogOperation("修改模型")
    @ApiOperation(value = "修改模型")
    @PutMapping(value = "/{id}")
    public R<String> update(@ApiParam(name = "id", value = "主键", required = true) @PathVariable Long id,
                            @RequestBody @Validated SaveChatBotRequest request){
        baseService.updateById(id, request);
        return R.ok();
    }

    @LogOperation("删除模型")
    @ApiOperation(value = "删除")
    @DeleteMapping(value = "/{id}/remove")
    public R<String> delete(@ApiParam(name = "id", value = "主键", required = true) @PathVariable Long id){
        baseService.deleteById(id);
        return R.ok();
    }

    @ApiOperation("默认模型")
    @GetMapping("/defaultModel")
    public R<ChatBot> defaultModel(){
        return R.ok(baseService.defaultModel());
    }

    @LogOperation("分页查询")
    @ApiOperation(value = "分页查询")
    @PostMapping("/pageQuery")
    public  RPage<ChatBot> pageQuery(@RequestBody @Validated PageQueryChatBot request){
        return RPage.build(baseService.pageQuery(request));
    }

    @ApiOperation(value = "获取当前用户可以使用的模型列表")
    @GetMapping("/list")
    public R<List<ChatBot>> list(){
        List<ChatBot> list = baseService.viewList();
        return R.ok(list);
    }

    @ApiOperation("获取所有模型列表")
    @GetMapping("/listAll")
    public R<List<GetChatBotListResponse>> listAll(){
        List<GetChatBotListResponse> list = baseService.listAll();
        return R.ok(list);
    }

    @ApiOperation("获取模型列表")
    @PostMapping("/list/show")
    public R<List<GetChatBotListResponse>> listByShowKey(@RequestBody @Validated ChatBotListRequest chatBotListRequest){
        List<GetChatBotListResponse> list = baseService.listByShowKey(chatBotListRequest);
        return R.ok(list);
    }

    @ApiOperation("获取模型详情")
    @GetMapping("/{id}/detail")
    public R<ChatBot> detail(@ApiParam("主键") @PathVariable Long id){
        return R.ok(baseService.detail(id));
    }

}
