package com.grgbanking.wangdao.service.system.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.StopWatch;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.grgbanking.wangdao.base.constant.*;
import com.grgbanking.wangdao.base.exception.BaseException;
import com.grgbanking.wangdao.domain.model.SysFileParser;
import com.grgbanking.wangdao.domain.param.file.FileDataDTO;
import com.grgbanking.wangdao.domain.param.file.FileParserTaskDTO;
import com.grgbanking.wangdao.domain.param.file.FileUploadResult;
import com.grgbanking.wangdao.domain.param.write.parser.FileParserResultDTO;
import com.grgbanking.wangdao.mapper.SysConfigMapper;
import com.grgbanking.wangdao.mapper.SysFileParserMapper;
import com.grgbanking.wangdao.mapper.WriteMaterialMapper;
import com.grgbanking.wangdao.service.system.IPdfConvertService;
import com.grgbanking.wangdao.service.system.ISysFileInfoService;
import com.grgbanking.wangdao.service.system.ISysFileParserService;
import com.grgbanking.wangdao.utils.FileParserUtils;
import com.grgbanking.wangdao.utils.PdfToHtmlUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FilenameUtils;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * 文件 Service 实现
 *
 * @author ryan
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysFileParserServiceImpl implements ISysFileParserService {

    private static final Set<String> OFFICE_EXTENSIONS = CollUtil.newHashSet(
            "doc", "docx", "xls", "xlsx", "ppt", "pptx", "odt", "ods", "odp", "wps");

    private static final Set<String> TEXT_EXTENSIONS = CollUtil.newHashSet("txt", "md");

    private static final Set<String> IMAGE_EXTENSIONS = CollUtil.newHashSet(
            "png", "jpg", "jpeg", "bmp", "gif");

    private final SysFileParserMapper fileParserMapper;
    private final SysConfigMapper sysConfigMapper;
    private final ISysFileInfoService fileInfoService;
    private final WriteMaterialMapper writeMaterialMapper;
    private final IPdfConvertService pdfConvertService;

    // 用于处理文档解析结果
    private final Cache<String, CompletableFuture<FileParserResultDTO>> parserFutureCache = CacheBuilder.newBuilder()
            .expireAfterAccess(30, TimeUnit.MINUTES)
            .maximumSize(1000) // 添加最大大小限制
            .removalListener(notification -> {
                String errorMsg = "等待超时";

                if (notification.getValue() instanceof CompletableFuture) {
                    CompletableFuture<FileParserResultDTO> future = (CompletableFuture<FileParserResultDTO>) notification.getValue();
                    if (future != null && future.isDone()) {
                        try {
                            future.completeExceptionally(new IllegalArgumentException(errorMsg)); // 强制异常完成
                        } catch (RuntimeException e) {
                            log.error("[文档解析] 自动清理异步任务错误, key: {}", notification.getKey(), e);
                        }
                    }
                }
            })
            .build();

    public SysFileParser saveContent(String taskId, FileParserTaskTypeEnum taskType,
                               Long fileId, String fileName,
                               Double parserProgress, FileParserResultDTO result){
        boolean update = true;
        SysFileParser entity = fileParserMapper.getByFileId(fileId);
        if (Objects.isNull(entity)) {
            entity = new SysFileParser();
            update = false;
        }

        entity.setTaskId(taskId);
        entity.setTaskType(taskType.getValue());
        entity.setFileId(fileId);
        entity.setFileName(fileName);
        entity.setParserProgress(parserProgress);
        if (parserProgress == 1) {
            entity.setParserStatus(FileParserStatusEnum.SUCCESS.getValue());
        }
        if (Objects.nonNull(result)) {
            entity.setMdContent(result.getMd_content());
            entity.setHtmlContent(result.getHtml_content());
            if (Objects.nonNull(entity.getDetailInfo())) {
                entity.setDetailInfo(result.getDetail_info().toString());
            }
        }

        if (update) {
            fileParserMapper.updateById(entity);
        } else {
            fileParserMapper.insert(entity);
        }

        return entity;
    }

    // 辅助方法
    private void validateContent(FileParserContentTypeEnum contentType, FileParserResultDTO parserResult) {
        if (Objects.isNull(contentType)) {
            contentType = FileParserContentTypeEnum.ALL;
        }

        Assert.notNull(parserResult, "解析结果为空");

        if (FileParserStatusEnum.CANCEL.equalsValue(parserResult.getParserStatus())) {
            log.info("[文档解析] 结果校验 - 任务取消 - 跳过：{}", parserResult.getFileId());
            return;
        }

        String type = contentType.getValue();
        boolean requiresAll = FileParserContentTypeEnum.ALL.equalsValue(type);

        if (requiresAll || FileParserContentTypeEnum.MD_CONTENT.equalsValue(type)) {
            Assert.notBlank(parserResult.getMd_content(), "解析内容:为空");
        }

        if (requiresAll || FileParserContentTypeEnum.HTML_CONTENT.equalsValue(type)) {
            Assert.notBlank(parserResult.getHtml_content(), "解析内容：为空");
        }
    }

    private String getTaskRequestId(String taskId, FileParserTaskTypeEnum taskType) {
        return taskType.getName().concat("__").concat(taskId);
    }

    private FileParserTaskDTO splitTaskRequestId(String taskRequestId) {
        String parserTaskId = null;
        FileParserTaskTypeEnum parserTaskType = null;

        try {
            String[] split = taskRequestId.split("__");
            if (split.length != 2) {
                return new FileParserTaskDTO();
            }
            parserTaskId = split[1];
            String parserTaskTypeStr = split[0];
            parserTaskType = FileParserTaskTypeEnum.nameOf(parserTaskTypeStr);
        } catch (Exception e) {
            log.error("[文档解析] 结果回调 - 获取任务id失败：{}", taskRequestId);
        }

        return new FileParserTaskDTO(parserTaskId, parserTaskType);
    }

    @Override
    public FileParserResultDTO runAndGet(String taskId, MultipartFile file, FileParserContentTypeEnum contentType) {

        FileUploadResult fileUploadResult = null;
        try {
            fileUploadResult = fileInfoService.uploadFile(file);
        } catch (Exception e) {
            log.error("[文档解析] 上传minio失败", e);
            Assert.isTrue(Boolean.FALSE, "文件上传MINIO失败");
        }

        Long fileId = fileUploadResult.getId();
        FileParserTaskTypeEnum taskType = FileParserTaskTypeEnum.COMMON;
        FileUploadResult result = this.asyncStart(taskId, taskType, fileId);

        FileParserResultDTO parserResult = this.getResultByTaskId(taskId, taskType);
        // 校验结果
        this.validateContent(contentType, parserResult);

        return parserResult;
    }

    /**
     * 异步获取结果（需等待解析结果）
     * @param taskId
     * @param file
     * @return
     */
    @Override
    public FileUploadResult runAsyncGet(String taskId, MultipartFile file, FileParserContentTypeEnum contentType) {

        FileUploadResult fileUploadResult = null;
        try {
            fileUploadResult = fileInfoService.uploadFile(file);
        } catch (Exception e) {
            log.error("[文档解析] 上传minio失败", e);
            Assert.isTrue(Boolean.FALSE, "文件上传MINIO失败");
        }

        Long fileId = fileUploadResult.getId();
        FileParserTaskTypeEnum taskType = FileParserTaskTypeEnum.COMMON;
        FileUploadResult result = this.asyncStart(taskId, taskType, fileId);

        FileParserResultDTO parserResult = this.getResultByTaskId(taskId, taskType);
        // 校验结果
        this.validateContent(contentType, parserResult);

        return fileUploadResult;
    }

    /**
     * 异步任务执行
     */
    @Override
    public FileUploadResult asyncStart(String taskId, FileParserTaskTypeEnum taskType, Long fileId) {
        FileDataDTO fileData = fileInfoService.getDataById(fileId);
        Assert.notNull(fileData, "未获取到文件：{}", fileId);

        String fileName = fileData.getOriginalName();
        String fileFullUrl = fileData.getFullUrl();

        String taskRequestId = this.getTaskRequestId(taskId, taskType);

        // 使用异步任务
        CompletableFuture<FileParserResultDTO> future = parserFutureCache.getIfPresent(taskRequestId);
        Assert.isNull(future, "解析任务重复");

        String parserAsyncUrl = sysConfigMapper.getValueByCode(SysConfigEnum.SYSTEM_PARSER_ASYNC_URL.getCode());
        String parserCallbackUrl = sysConfigMapper.getValueByCode(SysConfigEnum.SYSTEM_PARSER_CALLBACK_URL.getCode());
        String apiUrl = parserAsyncUrl.concat("?CallbackUrl=").concat(parserCallbackUrl);

        SysFileParser entity = this.saveContent(taskId, taskType, fileId, fileName, 0.0, null);

        // 加入任务缓存
        parserFutureCache.put(taskRequestId, new CompletableFuture<>());

        String responseBody = FileParserUtils.parserFile(taskRequestId, apiUrl, FileParserUrlTypeEnum.URL.getValue(), fileName, fileFullUrl);
        Assert.notBlank(responseBody, "文档解析服务响应为空");

        JSONObject respObject = null;
        try {
            respObject = JSON.parseObject(responseBody);
        } catch (Exception e) {
            log.error("[文档解析] 服务响应内容错误：\n{}", responseBody);
            Assert.isTrue(Boolean.FALSE, "解析服务响应内容错误");
        }

        Integer status = respObject.getInteger("Status");
        String message = respObject.getString("Message");

        FileParserStatusEnum parserStatus = FileParserStatusEnum.RUNNING;
        if (ObjectUtil.notEqual(status, 200) && ObjectUtil.notEqual(status, 0)) {
            parserStatus = FileParserStatusEnum.FAILED;
        }
        //保存算法响应状态
        fileParserMapper.saveByRequest(entity.getId(), parserStatus, status, message);
        Assert.isTrue(FileParserStatusEnum.RUNNING.equalsValue(parserStatus.getValue()), "解析服务响应：" +message);

        FileUploadResult result = new FileUploadResult();
        result.setId(fileData.getId());
        result.setS3BucketName(fileData.getS3BucketName());
        result.setS3Key(fileData.getS3Key());
        result.setFileUrl(fileData.getFileUrl());
        result.setFullUrl(fileData.getFullUrl());

        return result;
    }

    @Override
    public void asyncStop(String taskId, FileParserTaskTypeEnum taskType, Long fileId) {

        String taskRequestId = this.getTaskRequestId(taskId, taskType);

        // 取消也当做完成任务
        FileParserResultDTO result = new FileParserResultDTO();
        result.setParserStatus(FileParserStatusEnum.CANCEL.getValue());
        result.setFileId(fileId);
        this.futureComplete(taskRequestId, result);

        try {
            fileParserMapper.updateRunningStatus(taskId, taskType, FileParserStatusEnum.CANCEL, "任务取消");
        } catch (Exception e) {
            log.error("[文档解析] 修改解析状态为：已取消 - 失败", e);
        }

    }

    @Override
    public FileParserResultDTO getResultByFileId(Long fileId) {
        SysFileParser entity = fileParserMapper.getByFileId(fileId);
        if (Objects.isNull(entity)) {
            return null;
        }

        FileParserResultDTO result = new FileParserResultDTO();
        result.setFileId(fileId);
        result.setFileName(entity.getFileName());
        result.setMd_content(entity.getMdContent());
        result.setHtml_content(entity.getHtmlContent());
        if (StringUtils.isNotBlank(entity.getDetailInfo())) {
            result.setDetail_info(JSON.parseArray(entity.getDetailInfo()));
        }
        return result;
    }

    @Override
    public FileParserResultDTO getResultByTaskId(String taskId, FileParserTaskTypeEnum taskType) {

        SysFileParser entity = fileParserMapper.getByTaskId(taskId, taskType.getValue());
        Assert.notNull(entity, "文档解析记录获取失败");

        FileParserResultDTO result = new FileParserResultDTO();
        result.setFileId(entity.getFileId());
        result.setFileName(entity.getFileName());
        result.setMd_content(entity.getMdContent());
        result.setHtml_content(entity.getHtmlContent());
        if (StringUtils.isNotBlank(entity.getDetailInfo())) {
            try {
                result.setDetail_info(JSON.parseArray(entity.getDetailInfo()));
            } catch (Exception e) {
                log.error("[文档解析] {}回写内容详情失败: {}", entity.getId(), entity.getDetailInfo());
            }
        }

        if (! FileParserStatusEnum.RUNNING.equalsValue(entity.getParserStatus())) {
            return result;
        }

        String taskRequestId = this.getTaskRequestId(taskId, taskType);
        result = this.futureGet(taskRequestId);
        if (Objects.nonNull(result)) {
            log.info("[文档解析] futureGet获得结果：{}__{}", taskType.getValue(), taskId);
            result.setFileId(entity.getFileId());
            result.setFileName(entity.getFileName());
        }

       return result;
    }

    private FileParserResultDTO futureGet(String taskRequestId) {

        CompletableFuture<FileParserResultDTO> future = parserFutureCache.getIfPresent(taskRequestId);
        if (Objects.isNull(future) || future.isCancelled()) {
           return null;
        }

        FileParserResultDTO result = null;
        try {
            result = future.get(30, TimeUnit.MINUTES);
            log.info("[文档解析] 结果等待 - 成功: {}", taskRequestId);
        } catch (Exception e) {
            log.error("[文档解析] 结果等待 - 失败: {}", taskRequestId, e);
        }

        return result;
    }

    private void futureComplete(String taskRequestId, FileParserResultDTO result) {
        CompletableFuture<FileParserResultDTO> future = parserFutureCache.getIfPresent(taskRequestId);
        if (Objects.isNull(future)) {
            log.info("[文档解析] 结果回调 - 任务已移除：{}", taskRequestId);
            return;
        }

        if (future.isCancelled()) {
            log.info("[文档解析] 结果回调 - 任务已取消：{}", taskRequestId);
            return;
        }

        try {
            future.complete(result);
            parserFutureCache.invalidate(taskRequestId);
            log.info("[文档解析] 结果回调 - {} - 完成future", taskRequestId);
        } catch (Exception e) {
            log.error("[文档解析] 结果回调 - {} - 完成future失败", taskRequestId, e);
        }
    }

    private void futureException(String taskRequestId, String message) {
        CompletableFuture<FileParserResultDTO> future = parserFutureCache.getIfPresent(taskRequestId);
        if (Objects.isNull(future) || future.isCancelled()) {
            return;
        }

        try {
            future.completeExceptionally(new IllegalArgumentException(message));
            parserFutureCache.invalidate(taskRequestId);
            log.info("[文档解析] 结果回调 - {} - future异常 - 完成: {}", taskRequestId, message);
        } catch (Exception e) {
            log.error("[文档解析] 结果回调 - {} - future异常 - 失败: {}", taskRequestId, message, e);
        }
    }

    @Override
    public void asyncCallback(String json) {
        log.info("[文档解析] parserCallback json:{}", json);

        JSONObject jsonObject = JSON.parseObject(json);
        Integer code = jsonObject.getIntValue("Code", -1);
        String message = jsonObject.getString("Message");
        String taskRequestId = jsonObject.getString("RequestId");

        // 处理请求ID
        FileParserTaskDTO taskDTO = this.splitTaskRequestId(taskRequestId);
        String taskId = taskDTO.getTaskId();
        FileParserTaskTypeEnum taskType = taskDTO.getTaskType();

        try {
            // 保存回调状态
            fileParserMapper.saveByCallback(taskId, taskType, code, message);

            // 校验回调状态
            Assert.isTrue((code.equals(0) || code.equals(200)), message);

            FileParserResultDTO result = jsonObject.getObject("Result", FileParserResultDTO.class);
            JSONObject pagesInfo = jsonObject.getJSONObject("Pages_Info");

            //进度缓存
            if (Objects.isNull(pagesInfo)) {
                log.info("[文档解析] taskId-{}, 未获取到解析进度", taskRequestId);
                return;
            }

            Double progress = pagesInfo.getDouble("progress");
            Integer currentPage = pagesInfo.getInteger("current");
            Integer totalPage = pagesInfo.getInteger("total");
            if (progress <= 1 && currentPage > 0) {
                log.info("[文档解析] taskId-{}, 解析进度: {}", taskRequestId, pagesInfo);
                return;
            }

            // 如果是素材库
            if (FileParserTaskTypeEnum.MATERIAL.equalsValue(taskType.getValue())) {
                Long materialId = Long.parseLong(taskId);
                String mdContent = result.getMd_content();
                if (StringUtils.isBlank(mdContent)) {
                    writeMaterialMapper.updateByFailed(materialId, "解析内容为空");
                    Assert.isTrue(false, "素材解析MD内容为空");
                } else {
                    writeMaterialMapper.updateByCompeted(materialId, mdContent);
                }
            }

            // 解析记录
            SysFileParser entity = fileParserMapper.getByTaskId(taskId, taskType.getValue());
            if (Objects.nonNull(entity)) {

                result.setFileId(entity.getFileId());
                result.setFileName(entity.getFileName());
                result.setParserStatus(FileParserStatusEnum.SUCCESS.getValue());

                fileParserMapper.completeByCallback(entity.getId(), result, progress, totalPage);
            }

            // 完成任务
            this.futureComplete(taskRequestId, result);
        } catch (Exception e) {
            message = e.getMessage();
            this.futureException(taskRequestId, message); // 异常完成任务
            fileParserMapper.updateRunningStatus(taskId, taskType, FileParserStatusEnum.FAILED, message);
            log.error("[文档解析] 结果回调 - 保存数据失败", e);
        }
    }

    @Scheduled(fixedRate = 600000) // 每10分钟执行一次清理
    public void parserStatusListener() {
        // 30分钟超时
        LocalDateTime before = LocalDateTime.now().plusMinutes(-30);

        try {
            int update = fileParserMapper.update(null, Wrappers.<SysFileParser>lambdaUpdate()
                    .set(SysFileParser::getParserStatus, FileParserStatusEnum.FAILED.getValue())
                    .set(SysFileParser::getParserMsg, "等待超时")
                    .eq(SysFileParser::getParserStatus, FileParserStatusEnum.RUNNING.getValue())
                    .lt(SysFileParser::getCreateTime, before)
            );
            if (update > 0) {
                log.info("[文档解析] 解析状态超时检查 - 修改{}条", update);
            }
        } catch (Exception e) {
            log.error("[文档解析] 解析状态超时检查 - 修改失败", e);
        }

        try {
            before = LocalDateTime.now().plusDays(-30);
            int delete = fileParserMapper.delete(Wrappers.<SysFileParser>lambdaQuery()
                    .lt(SysFileParser::getCreateTime, before)
            );
            if (delete > 0) {
                log.info("[文档解析] 清理超过30天解析记录 - 删除成功{}条", delete);
            }
        } catch (Exception e) {
            log.error("[文档解析] 清理超过30天解析记录 - 修改失败", e);
        }
    }

    @Override
    public FileParserResultDTO preview(Long fileId) {
        FileParserResultDTO res = getResultByFileId(fileId);
        return res;
    }

    @Override
    public String fileToHtml(String requestId, MultipartFile file) {
        String extension = StrUtil.emptyToDefault(
                FilenameUtils.getExtension(file.getOriginalFilename()), "").toLowerCase();

        // 纯文本与图片无需转换，直接生成HTML
        if (TEXT_EXTENSIONS.contains(extension)) {
            return PdfToHtmlUtils.txtToHtml(this.readBytes(requestId, file));
        }
        if (IMAGE_EXTENSIONS.contains(extension)) {
            return PdfToHtmlUtils.imageToHtml(this.readBytes(requestId, file), extension);
        }

        byte[] pdfBytes;
        if ("pdf".equals(extension)) {
            pdfBytes = this.readBytes(requestId, file);
        } else if (OFFICE_EXTENSIONS.contains(extension)) {
            pdfBytes = pdfConvertService.convertToPdf(file);
        } else {
            throw new BaseException("不支持的文件类型：" + extension + "，请上传PDF、Office、图片或文本文件");
        }

        return this.pdfToHtml(requestId, pdfBytes);
    }

    private byte[] readBytes(String requestId, MultipartFile file) {
        try {
            return file.getBytes();
        } catch (IOException e) {
            log.error("[文档解析] 读取文件失败，请求ID：" + requestId, e);
            throw new BaseException("读取文件失败", e);
        }
    }

    @Override
    public String pdfToHtml(String requestId, byte[] pdfBytes) {
        log.info("[PDF转HTML] 开始，请求ID：{}，大小：{}bytes", requestId, pdfBytes.length);
        StopWatch watch = new StopWatch();
        watch.start();
        try (InputStream inputStream = new ByteArrayInputStream(pdfBytes)) {
            String htmlContent = PdfToHtmlUtils.pdfToHtml(inputStream);
            watch.stop();
            log.info("[PDF转HTML] 完成，请求ID：{}，耗时：{}ms，内容长度：{}",
                    requestId, watch.getTotalTimeMillis(), htmlContent.length());
            return htmlContent;
        } catch (Exception e) {
            log.error("PDF转HTML失败，请求ID：" + requestId, e);
            throw new BaseException("PDF转HTML失败", e);
        }
    }
}
