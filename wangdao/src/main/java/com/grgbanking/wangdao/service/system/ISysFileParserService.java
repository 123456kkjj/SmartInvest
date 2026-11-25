package com.grgbanking.wangdao.service.system;

import com.grgbanking.wangdao.base.constant.FileParserContentTypeEnum;
import com.grgbanking.wangdao.base.constant.FileParserTaskTypeEnum;
import com.grgbanking.wangdao.domain.param.file.FileUploadResult;
import com.grgbanking.wangdao.domain.param.write.parser.FileParserResultDTO;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件 Service
 *
 * @author ryan
 */
public interface ISysFileParserService {

    /**
     * 同步获取结果
     * 【需要】等待解析结果
     * 使用场景：需等待文件解析完成，马上使用结果
     * @param taskId 任务ID，一般为UUID
     * @param file 文件
     * @return
     */
    FileParserResultDTO runAndGet(String taskId, MultipartFile file, FileParserContentTypeEnum contentType);

    /**
     * 异步获取结果
     * 【需要】等待解析结果，配合{@link #getResultByFileId(Long)} d}方法使用
     * 使用场景：需等待文件解析完成，但在其他方法使用结果
     * @param taskId 任务ID，一般为UUID
     * @param file 文件
     * @return
     */
    FileUploadResult runAsyncGet(String taskId, MultipartFile file, FileParserContentTypeEnum contentType);
    
    /**
     * 获取结果
     * @param fileId 文件ID
     * @return
     */
    FileParserResultDTO getResultByFileId(Long fileId);
    
    /**
     * 异步
     * 【不需要】等待解析结果,配合{@link #getResultByTaskId} d}方法使用
     * 使用场景：不需要等待文件解析完成，在其他方法使用结果
     * @param taskId 任务ID，一般为UUID
     * @param taskType 任务类型
     * @param fileId 文件ID
     * @return
     */
    FileUploadResult asyncStart(String taskId, FileParserTaskTypeEnum taskType, Long fileId);

    /**
     * 异步任务停止
     * @param taskId 任务ID，一般为UUID
     * @param fileId 文件ID
     */
    void asyncStop(String taskId, FileParserTaskTypeEnum taskType, Long fileId);

    /**
     * 获取结果
     * @param taskId
     * @return
     */
    FileParserResultDTO getResultByTaskId(String taskId, FileParserTaskTypeEnum taskType);

    /**
     * 异步回调
     * @param json
     */
    void asyncCallback(String json);

    FileParserResultDTO preview(Long fileId);

    /**
     * 模板文件转HTML：支持PDF、Office（先经Gotenberg转PDF）、图片、纯文本，均本地解析为HTML
     */
    String fileToHtml(String requestId, MultipartFile file);

    /**
     * PDF转HTML（本地解析）
     */
    String pdfToHtml(String requestId, byte[] pdfBytes);
}