package com.grgbanking.wangdao.service.write.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.grgbanking.wangdao.base.constant.SysConfigEnum;
import com.grgbanking.wangdao.base.constant.WriteBizConstants;
import com.grgbanking.wangdao.base.exception.BaseException;
import com.grgbanking.wangdao.domain.model.TemplateClassificationRel;
import com.grgbanking.wangdao.domain.model.WriteClassification;
import com.grgbanking.wangdao.domain.model.WriteTemplate;
import com.grgbanking.wangdao.domain.param.file.FileUploadResult;
import com.grgbanking.wangdao.domain.param.write.common.WriteDeleteRequest;
import com.grgbanking.wangdao.domain.param.write.parser.FileParserResultDTO;
import com.grgbanking.wangdao.domain.param.write.template.*;
import com.grgbanking.wangdao.mapper.SysConfigMapper;
import com.grgbanking.wangdao.mapper.WriteTemplateMapper;
import com.grgbanking.wangdao.service.system.ISysFileInfoService;
import com.grgbanking.wangdao.service.system.ISysFileParserService;
import com.grgbanking.wangdao.service.write.ITemplateClassificationRelService;
import com.grgbanking.wangdao.service.write.IWriteClassificationService;
import com.grgbanking.wangdao.service.write.IWriteTemplateService;
import com.grgbanking.wangdao.utils.RedisCache;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * @author huangliwen
 * @date 2025/6/6 15:27
 * @description:
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class WriteTemplateServiceImpl extends ServiceImpl<WriteTemplateMapper, WriteTemplate> implements IWriteTemplateService {

    private final ISysFileInfoService fileInfoService;

    private final IWriteClassificationService classificationService;

    private final RedisCache redisCache;

    private final ISysFileParserService fileParserService;

    private final SysConfigMapper sysConfigMapper;

    private final ITemplateClassificationRelService relService;

    private final String CACHE_KEY_PREFIX = "write_template_";


    @Override
    public IPage<WriteTemplateSysResponse> querySysPage(WriteTemplateQueryRequest req) {
        IPage<WriteTemplateSysResponse> page = new Page<>(req.getPageNo(), req.getPageSize());
        IPage<WriteTemplateSysResponse> res = baseMapper.querySysPage(page,req);
        return res;
    }

    @Override
    public IPage<WriteTemplateRecordResponse> queryPage(WriteTemplateQueryRequest req) {
        IPage<WriteTemplateRecordResponse> page = new Page<>(req.getPageNo(), req.getPageSize());
        IPage<WriteTemplateRecordResponse> res = baseMapper.queryPage(page, req);
        return res;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addTemplate(WriteTemplateAddRequest req)  {
        // checkParams(req);
        // relService.checkCountBySubClassificationIds(req.getSubClassificationId(),null);
        List<TemplateClassificationRel> relList = CollectionUtil.newArrayList();
        WriteTemplate writeTemplate = new WriteTemplate();
        writeTemplate.setFileId(req.getFileId());
        writeTemplate.setPreviewPicUrl(req.getPreviewPicUrl());
        writeTemplate.setTemplateName(req.getTemplateName());
        String content = req.getTemplateContent();
        Assert.isTrue(StrUtil.isNotEmpty(content),"[文档解析] 文档解析任务未完成或已过期，请重新解析");
        final int MAX_ALLOWED_PACKET = 4 * 1024 * 1024; // 4MB
        final double SAFETY_FACTOR = 0.85; // 安全系数，预留空间
        int maxSize = (int) (MAX_ALLOWED_PACKET * SAFETY_FACTOR);

        // 计算 UTF-8 编码下的字节数
        int byteLength = content.getBytes(StandardCharsets.UTF_8).length;

        if (byteLength > maxSize) {
            log.warn("HTML 内容过大：{} bytes，超过阈值 {} bytes", byteLength, maxSize);
            throw new BaseException("文档内容过大，包含过多图片，请删除部分图片或压缩后再上传");
        }
        writeTemplate.setTemplateContent(content);
        this.save(writeTemplate);
        if (CollectionUtil.isNotEmpty(req.getSubClassificationId())) {
            for (Long subClassificationId : req.getSubClassificationId()) {
                TemplateClassificationRel rel = new TemplateClassificationRel();
                rel.setTemplateId(writeTemplate.getId());
                rel.setSubClassificationId(subClassificationId);
                relList.add(rel);
            }
            relService.saveBatch(relList);
        }
        //  素材模板解析
        String apiUrl = sysConfigMapper.getValueByCode(SysConfigEnum.AI_WRITE_TEMPLATE_PARSING_URL.getCode());
        String htmlContent = writeTemplate.getTemplateContent();
        parseTemplateContentAsync(writeTemplate, htmlContent, apiUrl);
        return writeTemplate.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long deleteTemplate(Long templateId) {
        this.removeById(templateId);
        // todo 删除相应文件
        relService.deleteByTemplateId(templateId);
        return templateId;
    }

    @Override
    public WriteTemplateResponse getTemplateSysDetail(Long templateId) {
        WriteTemplateResponse res = baseMapper.getTemplateSysDetail(templateId);
        Assert.isTrue(ObjectUtil.isNotNull(res), "模板不存在");
        res.setFileInfo(fileInfoService.getFileById(res.getFileId()));
        return res;
    }

    @Override
    public WriteTemplateResponse getTemplateDetail(Long id) {
        WriteTemplateResponse res = getTemplateSysDetail(id);
        return res;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long updateTemplate(Long templateId, WriteTemplateAddRequest req) {
        // 合规检查
        // checkParams(req);
        // relService.checkCountBySubClassificationIds(req.getSubClassificationId(),templateId);
        WriteTemplate template = this.getById(templateId);
        Assert.isTrue(ObjectUtil.isNotNull(template), "模板不存在");
        template.setPreviewPicUrl(req.getPreviewPicUrl());

        // 修改关联表
        relService.deleteByTemplateId(template.getId());
        List<TemplateClassificationRel> relList = CollectionUtil.newArrayList();
        if (CollectionUtil.isNotEmpty(req.getSubClassificationId())) {
            for (Long subClassificationId : req.getSubClassificationId()) {
                TemplateClassificationRel rel = new TemplateClassificationRel();
                rel.setTemplateId(template.getId());
                rel.setSubClassificationId(subClassificationId);
                relList.add(rel);
            }
            relService.saveBatch(relList);
        }
        if(StrUtil.isNotEmpty(req.getTemplateName())){
            template.setTemplateName(req.getTemplateName());
        }
        String content = req.getTemplateContent();
        Long newFileId = req.getFileId();
        template.setFileId(newFileId);
        template.setTemplateParseContent(req.getTemplateParseContent());
        template.setTemplateContent(content);
        this.updateById(template);
        if(req.getFileId() != null && !req.getFileId().equals(template.getFileId())){
            String apiUrl = sysConfigMapper.getValueByCode(SysConfigEnum.AI_WRITE_TEMPLATE_PARSING_URL.getCode());
            parseTemplateContentAsync(template, content, apiUrl);
        }
        return template.getId();
    }

    @Override
    public WriteTemplateUploadResult saveByFile(MultipartFile file) throws IOException {
        String requestId = UUID.randomUUID().toString();
        FileParserResultDTO result = new FileParserResultDTO();
        try {
            String htmlContent = fileParserService.fileToHtml(requestId, file);
            result.setHtml_content(htmlContent);
        }catch (Exception e){
            log.error("[文档解析] 文档解析失败：{}", e.getMessage());
            throw new BaseException("[文档解析] 文档解析失败,请稍后再试！" );
        }
        String content = result.getHtml_content();
        Assert.isTrue(StrUtil.isNotEmpty(content), "[文档解析] 文档解析失败：解析内容为空");
        FileUploadResult fileUploadResult = fileInfoService.uploadFile(file);
        redisCache.setCacheObject(CACHE_KEY_PREFIX + fileUploadResult.getId(), content, 60 * 60 * 24, TimeUnit.SECONDS);
        WriteTemplateUploadResult res = new WriteTemplateUploadResult();
        BeanUtil.copyProperties(fileUploadResult, res);
        res.setTemplateContent(content);
        return  res;
    }



    @Override
    public Long updateTemplateContent(Long templateId, WriteTemplateContentUpdateRequest req) {
        WriteTemplate template = this.getById(templateId);
        Assert.isTrue(ObjectUtil.isNotNull(template), "模板不存在");
        template.setTemplateContent(req.getTemplateContent());
        this.updateById(template);
        return templateId;
    }

    @Override
    public Long updateTemplateFile(Long fileId, WriteTemplateContentUpdateRequest req) {
        Assert.isTrue(redisCache.hasKey(CACHE_KEY_PREFIX + fileId), "[文档解析] 文档解析任务未完成或已过期，请重新解析");
        redisCache.setCacheObject(CACHE_KEY_PREFIX + fileId, req.getTemplateContent(), 60 * 60 * 24, TimeUnit.SECONDS);
        return fileId;
    }

    @Override
    public String getTemplateFileContent(Long fileId) {
        Assert.isTrue(redisCache.hasKey(CACHE_KEY_PREFIX + fileId), "[文档解析] 文档解析任务未完成或已过期，请重新解析");
        String content = redisCache.getCacheObject(CACHE_KEY_PREFIX + fileId);
        return content;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchDeleteTemplate(WriteDeleteRequest req) {
        if(CollectionUtil.isEmpty(req.getIds())){
            return;
        }
        LambdaQueryWrapper<WriteTemplate> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(WriteTemplate::getId, req.getIds());
        this.remove(queryWrapper);
        relService.removeBatchByTemplateIds(req.getIds());
    }



    private void checkParams(WriteTemplateAddRequest req) {
        if (CollectionUtil.isEmpty(req.getSubClassificationId())) {
            return;
        }
        // 合规检查
        List<WriteClassification> classificationsList = classificationService.getClassificationByIdsAndType(CollectionUtil.newArrayList(req.getSubClassificationId()), WriteBizConstants.TYPE_TEMPLATE);
        Assert.isTrue(CollectionUtil.isNotEmpty(classificationsList), "分类不存在");
    }





    private void parseTemplateContentAsync(WriteTemplate writeTemplate, String htmlContent, String apiUrl) {
        CompletableFuture.runAsync(() -> {
            Map<String, Object> params = MapUtil.newHashMap();
            params.put("html_content", htmlContent);
            try {
                long start = System.currentTimeMillis();
                log.info("[异步解析开始] 模板ID={}, params={}, apiUrl={}",writeTemplate.getId(), params, apiUrl);
                String result = HttpRequest.post(apiUrl).body(JSONUtil.toJsonStr(params)).execute().body();
                JSONObject jsonObject = JSONUtil.parseObj(result);
                log.info("[异步解析成功] 模板ID={}, params={}, result={},耗时={}",
                        writeTemplate.getId(), params, result,System.currentTimeMillis() - start);
                this.baseMapper.updateTemplateParseContent(writeTemplate.getId(), jsonObject.getStr("data"));
            } catch (Exception e) {
                log.error("[异步解析失败] 模板ID={}, params={}, err={}",
                        writeTemplate.getId(), params, e.getMessage(), e);
                //todo 更新模板，设置默认值
            }
        });
    }

}
