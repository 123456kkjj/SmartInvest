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
import com.grgbanking.wangdao.domain.param.write.sentence.WriteSentenceAddRequest;
import com.grgbanking.wangdao.domain.param.write.sentence.WriteSentenceImportResponse;
import com.grgbanking.wangdao.domain.param.write.sentence.WriteSentenceQueryRequest;
import com.grgbanking.wangdao.domain.param.write.sentence.WriteSentenceResponse;
import com.grgbanking.wangdao.service.write.IWriteClassificationService;
import com.grgbanking.wangdao.service.write.IWriteSentenceService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;
import static org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE;

/**
 * @author huangliwen
 * @date 2025/6/3 8:50
 * @description: 公文写作-金句库后台管理
 */
@Api(tags = "公文写作-金句库后台管理")
@RestController
@RequestMapping("/manage/sys/sentence")
public class WriteSentenceSysController {


    @Resource
    private IWriteSentenceService writeSentenceService;

    @Resource
    private IWriteClassificationService classificationService;

    @ApiOperation(value = "分页查询金句", notes = "分页查询金句")
    @PostMapping("/pageQuery")
    public RPage<WriteSentenceResponse> queryPage(@RequestBody @Validated WriteSentenceQueryRequest req) {
        req.setUserId(null);
        IPage<WriteSentenceResponse> res = writeSentenceService.queryPage(req);
        return RPage.build(res);
    }


    @ApiOperation(value = "添加金句", notes = "添加金句")
    @PostMapping("")
    public R<Long> addSentence(@RequestBody @Validated WriteSentenceAddRequest req) {
        Long res = writeSentenceService.addSentence(req);
        return R.ok(res);
    }

    @ApiOperation(value = "删除金句", notes = "删除金句")
    @DeleteMapping("/{id}")
    public R<Long> deleteSentence(@PathVariable("id") Long id) {
        Long res = writeSentenceService.deleteSentence(id);
        return R.ok(res);
    }

    @ApiOperation(value = "批量删除金句", notes = "批量删除金句")
    @DeleteMapping("")
    public R<Long> batchDeleteSentence(@RequestBody @Validated WriteDeleteRequest req) {
        writeSentenceService.batchDeleteSentence(req);
        return R.ok();
    }


    @ApiOperation(value = "修改金句", notes = "修改金句")
    @PutMapping("/{id}")
    public R<Long> updateSentence(@PathVariable Long id, @RequestBody @Validated WriteSentenceAddRequest req) {
        Long res = writeSentenceService.updateSentence(id, req);
        return R.ok(res);
    }

    @ApiOperation(value = "批量导入", notes = "批量导入",consumes = MULTIPART_FORM_DATA_VALUE, produces = APPLICATION_JSON_VALUE)
    @PostMapping("/import")
    public R<WriteSentenceImportResponse> batchImport(@Validated MultipartFile file) throws IOException, InvalidFormatException {
        WriteSentenceImportResponse res = writeSentenceService.batchImport(file);
        return R.ok(res);
    }

    @ApiOperation(value = "批量导入模板下载", notes = "批量导入模板下载")
    @GetMapping("/downTemplate")
    public void batchImportTemplateDownload(HttpServletResponse response) {
        writeSentenceService.templateDownload(response);
    }



    @ApiOperation(value = "分页查询分类", notes = "分页查询分类")
    @PostMapping("/classification/pageQuery")
    public RPage<WriteClassificationResponse> queryClassificationPage(@RequestBody @Validated WriteClassificationQueryRequest req) {
        req.setClassificationType(WriteBizConstants.TYPE_SENTENCE);
        IPage<WriteClassificationResponse> res = classificationService.queryPage(req);
        return RPage.build(res);
    }


    @ApiOperation(value = "新增分类", notes = "新增分类")
    @PostMapping("/classification")
    public R<Long> addClassification(@RequestBody @Validated WriteClassificationAddRequest req) {
        req.setClassificationType(WriteBizConstants.TYPE_SENTENCE);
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
        req.setClassificationType(WriteBizConstants.TYPE_SENTENCE);
        Long res = classificationService.updateClassification(id, req);
        return R.ok(res);
    }

    @ApiOperation(value = "获取分类树", notes = "获取分类树")
    @GetMapping("/classification/tree")
    public R<List<Tree<Long>>> getClassificationTree() {
        List<Tree<Long>> res = classificationService.getClassificationTree(WriteBizConstants.TYPE_SENTENCE);
        return R.ok(res);
    }

}
