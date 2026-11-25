package com.grgbanking.wangdao.controller.write;

import com.grgbanking.wangdao.base.entity.R;
import com.grgbanking.wangdao.base.entity.RPage;
import com.grgbanking.wangdao.domain.model.WriteDoc;
import com.grgbanking.wangdao.domain.param.write.doc.BidTemplateExtractRequest;
import com.grgbanking.wangdao.domain.param.write.doc.BidTemplateExtractResult;
import com.grgbanking.wangdao.domain.param.write.doc.WriteDocDeleteRequest;
import com.grgbanking.wangdao.domain.param.write.doc.WriteDocQueryRequest;
import com.grgbanking.wangdao.service.write.IBidTemplateExtractService;
import com.grgbanking.wangdao.service.write.IWriteDocService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * @author ryan
 */
@RestController
@Api(tags = "公文写作 - 文档")
@RequestMapping("write/doc")
public class WriteDocController {

    @Resource
    private IWriteDocService baseService;

    @Resource
    private IBidTemplateExtractService bidTemplateExtractService;

    @ApiOperation("详情")
    @GetMapping("/{id}")
    public R<WriteDoc> detail(@ApiParam(name = "id", value = "主键", required = true) @PathVariable Long id){
        return R.ok(baseService.getById(id));
    }

    @ApiOperation("删除")
    @DeleteMapping("/{id}")
    public R<String> remove(@ApiParam(name = "id", value = "主键", required = true) @PathVariable Long id){
        baseService.removeById(id);
        return R.ok();
    }

    @ApiOperation("批量删除")
    @DeleteMapping("/batchDelete")
    public R<Boolean> remove(@RequestBody @Valid WriteDocDeleteRequest request){
        return R.ok(baseService.removeByIds(request.getIds()));
    }

    @ApiOperation("分页查询")
    @PostMapping("/pageQuery")
    public RPage<WriteDoc> pageQuery(@RequestBody @Valid WriteDocQueryRequest request) {
        return RPage.build(baseService.pageQuery(request));
    }

    @ApiOperation(value = "抽取投标文件模板",
            notes = "上传招标文件(.docx/.doc)，抽取其中的投标文件格式/模板部分，按源文件名重命名后存入MinIO")
    @PostMapping(value = "/extractBidTemplate", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public R<BidTemplateExtractResult> extractBidTemplate(@Validated BidTemplateExtractRequest request) {
        return R.ok(bidTemplateExtractService.extractBidTemplate(request));
    }

    @ApiOperation(value = "获取投标文件模板", notes = "按文件id下载MinIO中的抽取结果(.docx)")
    @GetMapping("/bidTemplate/{fileId}")
    public ResponseEntity<byte[]> getBidTemplate(
            @ApiParam(name = "fileId", value = "文件id", required = true) @PathVariable Long fileId) {
        return bidTemplateExtractService.getBidTemplate(fileId);
    }

    @ApiOperation(value = "删除投标文件模板", notes = "按文件id删除MinIO中的抽取结果")
    @DeleteMapping("/bidTemplate/{fileId}")
    public R<Long> deleteBidTemplate(
            @ApiParam(name = "fileId", value = "文件id", required = true) @PathVariable Long fileId) {
        bidTemplateExtractService.deleteBidTemplate(fileId);
        return R.ok(fileId);
    }

}