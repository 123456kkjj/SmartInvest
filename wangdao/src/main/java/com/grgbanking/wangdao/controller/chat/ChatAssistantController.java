package com.grgbanking.wangdao.controller.chat;

import com.grgbanking.wangdao.base.annotation.LogOperation;
import com.grgbanking.wangdao.base.entity.R;
import com.grgbanking.wangdao.base.entity.RPage;
import com.grgbanking.wangdao.domain.model.ChatAssistant;
import com.grgbanking.wangdao.domain.param.model.*;
import com.grgbanking.wangdao.service.chat.IChatAssistantService;
import com.grgbanking.wangdao.service.chat.IChatFAQService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * @author ryan
 */
@RestController
@Api(tags = "聊天 - 助手")
@RequestMapping("chat/model")
public class ChatAssistantController {

    @Resource
    private IChatAssistantService baseService;
    @Resource
    private IChatFAQService faqService;

    @LogOperation("创建助手")
    @ApiOperation(value = "创建助手")
    @PostMapping(value = "")
    public R<String> create(@RequestBody @Validated SaveChatModelRequest request){
        baseService.create(request);
        return R.ok();
    }

    @LogOperation("修改助手")
    @ApiOperation(value = "修改助手")
    @PutMapping(value = "/{id}")
    public R<String> update(@ApiParam(name = "id", value = "主键", required = true) @PathVariable Long id,
                            @RequestBody @Validated SaveChatModelRequest request){
        baseService.updateById(id, request);
        return R.ok();
    }

    @ApiOperation(value = "获取推荐问题")
    @GetMapping(value = "/faq/{id}")
    public R<List<ChatFaqVO>> faq(@ApiParam(name = "id", value = "模型主键", required = true) @PathVariable Long id, @ApiParam(name = "department", value = "部门名称", required = false) @RequestParam(value = "department", required = false) String department){
        List<ChatFaqVO> list = faqService.getListByModelId(id, department);
        return R.ok(list);
    }

    @ApiOperation(value = "获取模型领域")
    @GetMapping(value = "/department/{id}")
    public R<List<ChatFaqDepartmentVO>> getDepartment(@ApiParam("主键") @PathVariable Long id){
        return R.ok(baseService.getDepartment(id));
    }

    @LogOperation("保存推荐问题")
    @ApiOperation(value = "保存推荐问题")
    @PostMapping(value = "/faq/{id}")
    public R<String> faq(@ApiParam(name = "id", value = "模型主键", required = true) @PathVariable Long id,
                            @RequestBody @Validated List<ChatFaqVO> request){
        faqService.save(id, request);
        return R.ok();
    }

    @LogOperation("删除助手")
    @ApiOperation("删除助手")
    @DeleteMapping("/{id}")
    public R<String> delete(@ApiParam(name = "id", value = "主键", required = true) @PathVariable Long id){
        baseService.deleteById(id);
        return R.ok();
    }

    @ApiOperation("助手详情")
    @GetMapping("/{id}/detail")
    public R<ChatAssistant> detail(@ApiParam("主键") @PathVariable Long id){
        return R.ok(baseService.detail(id));
    }

    @ApiOperation("集合助手列表")
    @GetMapping("/aggregateList")
    public R<List<ChatAssistant>> aggregateList(@RequestParam(value = "modelType", required = false) Integer modelType){
        return R.ok(baseService.aggregateList(modelType));
    }

    @ApiOperation("助手子集列表")
    @GetMapping("/{id}/sublist")
    public R<List<ChatAssistant>> getSub(@ApiParam("主键") @PathVariable Long id){
        return R.ok(baseService.getSub(id));
    }

    @ApiOperation("默认助手")
    @GetMapping("/defaultModel")
    public R<ChatAssistant> defaultModel(){
        return R.ok(baseService.defaultModel());
    }

    @ApiOperation("获取所有助手列表")
    @GetMapping("/listAll")
    public R<List<GetChatModelListResponse>> listAll(){
        return R.ok(baseService.listAll());
    }

    @ApiOperation("获取当前用户可使用的助手列表")
    @GetMapping("/list")
    public R<List<ChatAssistant>> list(){
        List<ChatAssistant> list = baseService.viewList();
        return R.ok(list);
    }

    @ApiOperation("获取当前用户角色可使用的助手列表")
    @GetMapping("/roleList")
    public R<List<ChatAssistant>> listByRole(){
        List<ChatAssistant> list = baseService.viewListByRole();
        return R.ok(list);
    }

    @ApiOperation("分页查询")
    @PostMapping("/pageQuery")
    public RPage<ChatAssistant> pageQuery(@RequestBody @Valid PageQueryChatModel request){
        return RPage.build(baseService.pageQuery(request));
    }

    @LogOperation("保存默认知识库")
    @ApiOperation(value = "保存默认知识库")
    @PutMapping(value = "/defaultLibrary/{id}")
    public R<String> saveDefaultLibrary(@ApiParam("主键") @PathVariable Long id, @RequestBody List<ModelLibraryData> libraries){
        baseService.saveDefaultLibrary(id, libraries);
        return R.ok();
    }

    @ApiOperation(value = "获取默认知识库")
    @GetMapping(value = "/defaultLibrary/{id}")
    public R<List<ModelLibraryData>> getDefaultLibrary(@ApiParam("主键") @PathVariable Long id){
        return R.ok(baseService.getDefaultLibrary(id));
    }

}