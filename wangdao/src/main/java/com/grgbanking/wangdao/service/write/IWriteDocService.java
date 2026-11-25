package com.grgbanking.wangdao.service.write;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.grgbanking.wangdao.domain.model.WriteDoc;
import com.grgbanking.wangdao.domain.param.write.ai.WriteReferenceData;
import com.grgbanking.wangdao.domain.param.write.ai.WriteSummaryWebReq;
import com.grgbanking.wangdao.domain.param.write.doc.WriteDocAddReq;
import com.grgbanking.wangdao.domain.param.write.doc.WriteDocQueryRequest;
import com.grgbanking.wangdao.domain.param.write.doc.WriteDocSaveReq;

import java.util.List;

/**
 * 写作文档业务接口
 * @author ryan
 * @version 1.0
 * @time 2025/5/6
 */
public interface IWriteDocService extends IService<WriteDoc> {

    /**
     * 分页查询
     * @param request
     * @return
     */
    IPage<WriteDoc> pageQuery(WriteDocQueryRequest request);

    WriteDoc saveFirst(WriteSummaryWebReq req);

    /**
     * 保存摘要
     */
    WriteDoc saveSummary(Long id, String summary);

    /**
     * 保存大纲
     */
    WriteDoc saveOutline(Long id, String outline);

    /**
     * 保存引用文件
     */
    WriteDoc saveReference(Long id, List<WriteReferenceData> referenceDataList);

    /**
     * 保存内容
     */
    void saveContent(WriteDocSaveReq req);

    Long insertByTemplate(WriteDocAddReq req);

}
