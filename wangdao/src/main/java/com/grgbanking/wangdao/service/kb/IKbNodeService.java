package com.grgbanking.wangdao.service.kb;

import com.baomidou.mybatisplus.extension.service.IService;
import com.grgbanking.wangdao.domain.model.KbNode;
import com.grgbanking.wangdao.domain.param.file.GetFileInfoDetailResponse;
import com.grgbanking.wangdao.domain.param.kb.KbFileUploadReq;
import com.grgbanking.wangdao.domain.param.kb.KbFolderCreateReq;
import com.grgbanking.wangdao.domain.param.kb.KbNodeListReq;
import com.grgbanking.wangdao.domain.param.kb.KbNodeResp;
import com.grgbanking.wangdao.domain.param.kb.KbRetrieveReq;
import com.grgbanking.wangdao.domain.param.kb.KbRetrieveResp;

import java.util.List;

/**
 * 知识库 Service接口
 *
 * @author wuzefan
 * @date 2026-09-08
 */
public interface IKbNodeService extends IService<KbNode> {

    /**
     * 列表查询
     */
    List<KbNodeResp> getList(KbNodeListReq req);

    /**
     * 新建文件夹
     */
    void createFolder(KbFolderCreateReq req);

    /**
     * 上传文件或文件夹
     */
    void upload(KbFileUploadReq req);

    /**
     * 批量删除
     */
    void del(List<Long> ids);

    /**
     * 按选定文件检索
     */
    KbRetrieveResp retrieve(KbRetrieveReq req);

    /**
     * 文件预览
     */
    GetFileInfoDetailResponse preview(Long id);

    /**
     * 个人版：重新建立本地向量索引，返回提交的文件数
     */
    int reindexLocal();

    /**
     * 同步Dify索引状态
     */
    void syncIndexStatus();
}