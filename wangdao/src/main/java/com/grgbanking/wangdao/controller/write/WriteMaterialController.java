package com.grgbanking.wangdao.controller.write;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.grgbanking.wangdao.base.entity.R;
import com.grgbanking.wangdao.domain.model.WriteMaterial;
import com.grgbanking.wangdao.domain.param.write.common.WriteDeleteRequest;
import com.grgbanking.wangdao.domain.param.write.material.WriteMaterialLabelReq;
import com.grgbanking.wangdao.domain.param.write.material.*;
import com.grgbanking.wangdao.service.write.IWriteMaterialService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller
 *
 * @author lin
 * @date 2025-06-12
 */
@Api(tags = "素材库")
@Slf4j
@Validated
@RestController
@RequestMapping("writeMaterial")
public class WriteMaterialController {

    @Autowired
    private IWriteMaterialService writeMaterialService;


    @ApiOperation("列表查询")
    @PostMapping("/getList")
    public R<List<WriteMaterialResponse>> pageQuery(@RequestBody @Valid WriteMaterialReq materialReq) {
        if (materialReq.getParentId().equals(-1L) &&
                (StringUtils.isNotBlank(materialReq.getFileName()) || StringUtils.isNotBlank(materialReq.getLabelName()))) {
            materialReq.setParentId(null);
        }

        return R.ok(writeMaterialService.getList(materialReq));
    }

    /**
     * 新建文件夹
     *
     * @return
     * @throws Exception
     */
    @ApiOperation("新建文件夹")
//    @Parameters({@Parameter(name = "parentId", description = "父文件夹id,顶级父ID为-1", required = true),
//            @Parameter(name = "folderName", description = "文件名", required = true)
//    })
    @PostMapping("/createFolder")
    public R<String> createFolder(@RequestBody CreateFolderReqVO createFolderReqVO) throws Exception {
        try {
            writeMaterialService.createFolder(createFolderReqVO.getParentId(), createFolderReqVO.getFolderName());
        } catch (Exception e) {
            return R.fail(e.getMessage());
        }
        return R.ok("新建文件夹成功");
    }


    @PostMapping("/upload")
    @ApiOperation("上传文件")
    public R<String> uploadFile(DataFileUploadReqVO uploadReqVO) throws Exception {
        try {
            filterFile(uploadReqVO);
            if (uploadReqVO.getFiles() == null || uploadReqVO.getFiles().length == 0) {
                return R.fail("无符合条件的文件");
            }
            writeMaterialService.uploadFile(uploadReqVO);
            return R.ok("文件上传成功");
        } catch (Exception e) {
            return R.fail(e.getMessage());
        }
    }

    @PostMapping("/uploadFileAndFolder")
    @ApiOperation("上传文件或文件夹")
    public R<String> uploadFileAndFolder(DataFileUploadReqVO uploadReqVO) throws Exception {
        try {
            filterFile(uploadReqVO);
            if (uploadReqVO.getFiles() == null || uploadReqVO.getFiles().length == 0) {
                return R.fail("无符合条件的文件");
            }
            writeMaterialService.uploadFileAndFolder(uploadReqVO);
            return R.ok("上传成功");
        } catch (Exception e) {
            return R.fail(e.getMessage());
        }
    }


    @DeleteMapping("/del")
    @ApiOperation("删除")
    public R<String> delete(@RequestBody WriteDeleteRequest ids) {
        writeMaterialService.del(ids);
        return R.ok("删除成功");
    }

    /**
     * 上传类型限制
     *
     * @param uploadReqVO
     */
    public void filterFile(DataFileUploadReqVO uploadReqVO) {
        MultipartFile[] files = uploadReqVO.getFiles();
        List<MultipartFile> result = new ArrayList<MultipartFile>();
        if (files != null && files.length > 0) {
            for (MultipartFile f : files) {
                String originalFilename = f.getOriginalFilename();
                if (originalFilename.endsWith(".pdf") ||
                        originalFilename.endsWith(".doc") ||
                        originalFilename.endsWith(".docx") ||
                        originalFilename.endsWith(".xls") ||
                        originalFilename.endsWith(".xlsx")
                ) {
                    result.add(f);
                }
            }
        }
        uploadReqVO.setFiles(result.toArray(new MultipartFile[0]));
    }

    @ApiOperation("数据中心-上传文件夹-判断是否存在同名文件夹")
//    @Parameters({
//            @Parameter(name = "parentId", description ="父文件夹id"),
//            @Parameter(name = "folderName", description = "文件夹名称", required = true),
//    })
    @PostMapping("/existFolder")
    public R<DataFolderExistRspVO> existFolder(@RequestBody CreateFolderReqVO createFolderReqVO) throws Exception {
        try {
            DataFolderExistRspVO result = writeMaterialService.existFolder(createFolderReqVO.getParentId(), createFolderReqVO.getFolderName());
            return R.ok(result);
        } catch (Exception e) {
            return R.fail(e.getMessage());
        }

    }


    @ApiOperation(value = "查询详情", notes = "查询详情")
    @GetMapping("/{id}")
    public R<WriteMaterialResponse> getDetail(@PathVariable("id") Long id) {
        WriteMaterialResponse res = new WriteMaterialResponse();
        WriteMaterial byId = writeMaterialService.getById(id);
        BeanUtil.copyProperties(byId, res);
        //  WriteTemplateResponseDetail res = templateService.getTemplateDetail(id);
        return R.ok(res);
    }

    @ApiOperation("数据中心-上传文件-判断是否存在同名文件")
    @PostMapping("/existFile")
    public R<FileExistRspVO> existFile(@RequestBody FileNameRspVO fileNameRspVO) throws Exception {
        try {
            FileExistRspVO result = writeMaterialService.existFile(fileNameRspVO);
            return R.ok(result);
        } catch (Exception e) {
            return R.fail(e.getMessage());
        }
    }

    @ApiOperation("修改素材标签")
    @PostMapping("/updateWriteLabel")
    public R<String> updateWriteLabel(@RequestBody @Valid WriteMaterialLabelReq req) {
        writeMaterialService.updateWriteLabel(req);
        return R.ok();
    }

    @ApiOperation("重新解析")
    @PostMapping("/retryParser/{id}")
    public R<String> retryParser(@PathVariable("id") Long entityId) {
        writeMaterialService.retryAll(entityId);
        return R.ok();
    }

}
