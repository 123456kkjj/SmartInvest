package com.grgbanking.wangdao.service.write;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.grgbanking.wangdao.domain.model.WriteSentence;
import com.grgbanking.wangdao.domain.param.write.common.WriteDeleteRequest;
import com.grgbanking.wangdao.domain.param.write.sentence.*;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * @author huangliwen
 * @date 2025/6/3 14:50
 * @description: 金句库服务
 */
public interface IWriteSentenceService extends IService<WriteSentence> {


    /**
     * 添加金句
     * @param req
     * @return 金句id
      */
    Long addSentence(WriteSentenceAddRequest req);


    /**
     * 更新金句
     * @param id
     * @param req
     * @return 金句id
     */
    Long updateSentence(Long id, WriteSentenceAddRequest req);


    /**
     * 删除金句
     * @param id
     * @return 金句id
     */
    Long deleteSentence(Long id);

    /**
     * 分页查询金句
     * @param req
     * @return 分页结果
     */
    IPage<WriteSentenceResponse> queryPage(WriteSentenceQueryRequest req);


    /**
     * 根据内容查询金句-精准查询
     * @param content
     * @return 金句
     */
    WriteSentence getSentenceByContent(String content);

    /**
     * 批量导入金句
     * @param file
     * @return 导入成功的金句id列表
     * @throws Exception
     */
    WriteSentenceImportResponse batchImport(MultipartFile file) throws IOException, InvalidFormatException;

    void templateDownload(HttpServletResponse response);

    /**
     * 收藏金句
     * @param id 金句id
     * @return 金句id
     */
    Long favorSentence(Long id);

    /**
     * 取消收藏金句
     * @param id 金句id
     * @return
     */
    Long unFavorSentence(Long id);

    /**
     * 查询我的收藏列表
     * @param req
     * @return 分页结果
     */
    IPage<WriteSentenceResponse> queryMyFavorPage(WriteSentenceQueryRequest req);




    List<WriteSentence> getSuggesstionSentence(WriteSentenceSearchRequest req);


    void batchDeleteSentence(WriteDeleteRequest req);

    void processBatch(List<WriteSentenceExcelDTO> successList, WriteSentenceImportResponse result);

    String mergeSentence(WriteSentenceSearchRequest req);
}
