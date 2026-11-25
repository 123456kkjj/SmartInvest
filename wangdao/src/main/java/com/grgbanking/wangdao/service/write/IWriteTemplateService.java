package com.grgbanking.wangdao.service.write;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.grgbanking.wangdao.domain.model.WriteTemplate;
import com.grgbanking.wangdao.domain.param.file.FileUploadResult;
import com.grgbanking.wangdao.domain.param.write.common.WriteDeleteRequest;
import com.grgbanking.wangdao.domain.param.write.template.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * @author huangliwen
 * @date 2025/6/6 15:21
 * @description: 模板库服务
 */
public interface IWriteTemplateService extends IService<WriteTemplate> {


    /**
     * 分页查询后台管理-模板库信息
     * @param req
     * @return
     */
    IPage<WriteTemplateSysResponse> querySysPage(WriteTemplateQueryRequest req);

    /**
     * 分页查询模板库
     * @param req
     * @return IPage<WriteTemplateResponse>
     */
    IPage<WriteTemplateRecordResponse> queryPage(WriteTemplateQueryRequest req);

    /**
     * 新增模板-后台管理
     * @param req
     * @return Long
     */
    Long addTemplate(WriteTemplateAddRequest req);

    /**
     * 删除-后台管理
     * @param templateId
     * @return Long
     */
    Long deleteTemplate(Long templateId);


    /**
     * 获取模板详情-后台管理
     * @param templateId
     * @return
     */
    WriteTemplateResponse getTemplateSysDetail(Long templateId);



    /**
     * 获取模板详情-前台
     * @param id
     * @return
     */
    WriteTemplateResponse getTemplateDetail(Long id);

    /**
     * 更新模板-后台管理
     * @param templateId
     * @param req
     * @return
     */
    Long updateTemplate(Long templateId, WriteTemplateAddRequest req);


    WriteTemplateUploadResult saveByFile(MultipartFile file) throws IOException;



    Long updateTemplateContent(Long templateId, WriteTemplateContentUpdateRequest req);

    Long updateTemplateFile(Long fileId, WriteTemplateContentUpdateRequest req);

    String getTemplateFileContent(Long fileId);

    void batchDeleteTemplate(WriteDeleteRequest req);
}
