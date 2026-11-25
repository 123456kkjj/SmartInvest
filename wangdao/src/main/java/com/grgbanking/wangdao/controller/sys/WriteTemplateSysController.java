package com.grgbanking.wangdao.controller.sys;

import cn.hutool.core.lang.tree.Tree;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.grgbanking.wangdao.base.constant.WriteBizConstants;
import com.grgbanking.wangdao.base.entity.R;
import com.grgbanking.wangdao.base.entity.RPage;
import com.grgbanking.wangdao.domain.param.write.calssification.WriteClassificationAddRequest;
import com.grgbanking.wangdao.domain.param.write.calssification.WriteClassificationQueryRequest;
import com.grgbanking.wangdao.domain.param.write.calssification.WriteClassificationResponse;
import com.grgbanking.wangdao.domain.param.write.common.WriteDeleteRequest;
import com.grgbanking.wangdao.domain.param.write.template.WriteTemplateAddRequest;
import com.grgbanking.wangdao.domain.param.write.template.WriteTemplateContentUpdateRequest;
import com.grgbanking.wangdao.domain.param.write.template.WriteTemplateQueryRequest;
import com.grgbanking.wangdao.domain.param.write.template.WriteTemplateResponse;
import com.grgbanking.wangdao.domain.param.write.template.WriteTemplateSysResponse;
import com.grgbanking.wangdao.domain.param.write.template.WriteTemplateUploadResult;
import com.grgbanking.wangdao.service.write.IWriteClassificationService;
import com.grgbanking.wangdao.service.write.IWriteTemplateService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.List;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;
import static org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE;

/**
 * @author huangliwen
 * @date 2025/6/6 9:04
 * @description:
 */

@RestController
@RequestMapping("/manage/sys/template")
@Api(tags = "公文写作-模板库后台管理")
public class WriteTemplateSysController {


    @Resource
    private IWriteClassificationService classificationService;

    @Resource
    private IWriteTemplateService templateService;

    @ApiOperation(value = "分页查询")
    @PostMapping("/pageQuery")
    public RPage<WriteTemplateSysResponse> pageQuery(@RequestBody @Validated WriteTemplateQueryRequest req) {
        IPage<WriteTemplateSysResponse> res = templateService.querySysPage(req);
        return RPage.build(res);
    }

    @ApiOperation(value = "新增模板")
    @PostMapping("")
    public R<Long> addTemplate(@RequestBody @Validated WriteTemplateAddRequest req) {
        Long res = templateService.addTemplate(req);
        return R.ok(res);
    }

    @ApiOperation(value = "删除模板")
    @DeleteMapping("/{templateId}")
    public R<Long> deleteTemplate(@PathVariable("templateId") Long templateId) {
        Long res = templateService.deleteTemplate(templateId);
        return R.ok(res);
    }

    @ApiOperation(value = "批量删除模板")
    @DeleteMapping("")
    public R<Long> batchDeleteTemplate(@RequestBody @Validated WriteDeleteRequest req) {
        templateService.batchDeleteTemplate(req);
        return R.ok();
    }


    @ApiOperation(value = "获取单个模板详情")
    @GetMapping("/detail/{templateId}")
    public R<WriteTemplateResponse> getTemplateDetail(@PathVariable("templateId") Long templateId) {
        WriteTemplateResponse res = templateService.getTemplateDetail(templateId);
        return R.ok(res);
    }

    @ApiOperation(value = "根据文件id修改模板文档内容")
    @PutMapping("/file/{fileId}")
    public R<Long> updateTemplateFile(@PathVariable("fileId") Long fileId, @RequestBody @Validated WriteTemplateContentUpdateRequest req) {
        Long res = templateService.updateTemplateFile(fileId, req);
        return R.ok(res);
    }

    @ApiOperation(value = "根据文件id查询模板文档内容")
    @GetMapping("/file/{fileId}")
    public R<String> getTemplateFileContent(@PathVariable("fileId") Long fileId) {
        String res = templateService.getTemplateFileContent(fileId);
        return R.ok(res);
    }


    @ApiOperation(value = "修改模板")
    @PutMapping("/{templateId}")
    public R<Long> updateTemplate(@PathVariable("templateId") Long templateId, @RequestBody @Validated WriteTemplateAddRequest req) {
        Long res = templateService.updateTemplate(templateId, req);
        return R.ok(res);
    }



    @ApiOperation(value = "编辑模板内容")
    @PutMapping("/{templateId}/content")
    public R<Long> updateTemplateContent(@PathVariable("templateId") Long templateId, @RequestBody @Validated WriteTemplateContentUpdateRequest req) {
        Long res = templateService.updateTemplateContent(templateId, req);
        return R.ok(res);
    }



    @ApiOperation(value = "分页查询分类", notes = "分页查询分类")
    @PostMapping("/classification/pageQuery")
    public RPage<WriteClassificationResponse> queryClassificationPage(@RequestBody @Validated WriteClassificationQueryRequest req) {
        req.setClassificationType(WriteBizConstants.TYPE_TEMPLATE);
        IPage<WriteClassificationResponse> res = classificationService.queryPage(req);
        return RPage.build(res);
    }


    @ApiOperation(value = "新增分类", notes = "新增分类")
    @PostMapping("/classification")
    public R<Long> addClassification(@RequestBody @Validated WriteClassificationAddRequest req) {
        req.setClassificationType(WriteBizConstants.TYPE_TEMPLATE);
        Long res = classificationService.addClassification(req);
        return R.ok(res);
    }
    @ApiOperation(value = "删除分类", notes = "删除分类")
    @DeleteMapping("/classification/{id}")
    public R<Long> deleteClassification(@PathVariable("id") Long id) {
        Long res = classificationService.deleteClassification(id);
        return R.ok(res);
    }

    @ApiOperation(value = "批量删除分类", notes = "批量删除分类")
    @DeleteMapping("/classification")
    public R<Long> batchDeleteClassification(@RequestBody @Validated WriteDeleteRequest req) {
        classificationService.deleteBatchClassification(req.getIds());
        return R.ok();
    }


    @ApiOperation(value = "修改分类", notes = "修改分类")
    @PutMapping("/classification/{id}")
    public R<Long> updateClassification(@PathVariable Long id,@Validated @RequestBody WriteClassificationAddRequest req) {
        req.setClassificationType(WriteBizConstants.TYPE_TEMPLATE);
        Long res = classificationService.updateClassification(id, req);
        return R.ok(res);
    }

    @ApiOperation(value = "获取分类树", notes = "获取分类树")
    @GetMapping("/classification/tree")
    public R<List<Tree<Long>>> getClassificationTree() {
        List<Tree<Long>> res = classificationService.getClassificationTree(WriteBizConstants.TYPE_TEMPLATE);
        return R.ok(res);
    }


    @ApiOperation(value = "文件上传", consumes = MULTIPART_FORM_DATA_VALUE, produces = APPLICATION_JSON_VALUE)
    @PostMapping("/saveByFile")
    public R<WriteTemplateUploadResult> saveByFile(@Validated @RequestPart(value = "file") MultipartFile file) throws IOException {
        WriteTemplateUploadResult res = templateService.saveByFile(file);
        return R.ok(res);
    }




}
