package com.grgbanking.wangdao.controller.chat;

import com.google.common.collect.Lists;
import com.grgbanking.wangdao.base.annotation.LogOperation;
import com.grgbanking.wangdao.base.entity.R;
import com.grgbanking.wangdao.base.entity.RPage;
import com.grgbanking.wangdao.domain.param.library.*;
import com.grgbanking.wangdao.service.chat.IChatLibraryService;
import com.wuwenze.poi.ExcelKit;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;
import java.util.stream.IntStream;

/**
 * @author ryan
 */
@RestController
@Api(tags = "聊天 - 知识库")
@RequestMapping("chat/library")
public class ChatLibraryController {

    @Resource
    private IChatLibraryService baseService;

    @LogOperation("创建")
    @ApiOperation(value = "创建")
    @PostMapping(value = "")
    public R<String> create(@Validated @RequestBody SaveChatLibraryRequest request){
        baseService.create(request);
        return R.ok();
    }

    @LogOperation("修改")
    @ApiOperation(value = "修改")
    @PutMapping(value = "/{id}")
    public R<String> update(@ApiParam(name = "id", value = "主键", required = true) @PathVariable Long id,
                    @Validated @RequestBody SaveChatLibraryRequest request){
        baseService.updateById(id, request);
        return R.ok();
    }

    @LogOperation("删除")
    @ApiOperation("删除")
    @DeleteMapping("/{id}")
    public R<String> delete(@ApiParam(name = "id", value = "主键", required = true) @PathVariable Long id){
        baseService.deleteById(id);
        return R.ok();
    }

    @LogOperation("字典")
    @ApiOperation("字典")
    @GetMapping("/{modelId}/dataDict")
    public R<GetChatLibraryDictResponse> getDict(@ApiParam(name = "modelId", value = "助手主键", required = true)
                                                     @PathVariable Long modelId){
        return R.ok(baseService.dict(modelId));
    }

    @LogOperation("下级字典")
    @ApiOperation("下级字典")
    @GetMapping("/{parentId}/subDataDict")
    public R<GetChatLibraryDictResponse> getSubDict(@ApiParam(name = "parentId", value = "上级助手主键", required = true)
                                                 @PathVariable Long parentId){
        return R.ok(baseService.subDict(parentId));
    }

    @ApiOperation("分页查询")
    @PostMapping("/pageQuery")
    public RPage<GetChatLibraryListResponse> pageQuery(@RequestBody @Valid GetChatLibraryListRequest request){
        return RPage.build(baseService.pageQuery(request));
    }

    @ApiOperation("导入数据")
    @PostMapping("/{modelId}/dataImport")
    public R<ImportChatLibraryResponse> dataImport(
            @ApiParam(name = "modelId", value = "模型主键", required = true) @PathVariable Long modelId,
            @ApiParam(name = "clearData", value = "是否清空旧数据") @RequestParam(required = false) Boolean clearData,
            @ApiParam(name = "file", value = "文件", required = true) @RequestPart(value = "file") MultipartFile file){

        ImportChatLibraryResponse response = this.baseService.dataImport(modelId, clearData, file);

        return R.ok(response);
    }

    @ApiOperation(value = "导入模板")
    @GetMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) {
        List<ImportChatLibraryDTO> list = Lists.newArrayList();
        IntStream.range(0, 1).forEach(i -> {
            ImportChatLibraryDTO eximport = new ImportChatLibraryDTO();
            list.add(eximport);
        });
        ExcelKit.$Export(ImportChatLibraryDTO.class, response).downXlsx(list, true);
    }
}