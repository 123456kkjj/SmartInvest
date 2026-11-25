package com.grgbanking.wangdao.service.write;


import com.baomidou.mybatisplus.extension.service.IService;
import com.grgbanking.wangdao.domain.model.WriteMaterial;
import com.grgbanking.wangdao.domain.param.write.common.WriteDeleteRequest;
import com.grgbanking.wangdao.domain.param.write.material.WriteMaterialLabelReq;
import com.grgbanking.wangdao.domain.param.write.material.*;

import java.util.List;

/**
 *  Service接口
 *
 * @author lin
 * @date 2025-06-12
 */
public interface IWriteMaterialService extends IService<WriteMaterial> {

    /**
     * 新建文件夹
     * @param parentId
     * @param folderName
     */
    void createFolder(Long parentId,String folderName);

    /**
     *获取list
     * @param materialReq
     * @return
     */
    List<WriteMaterialResponse> getList(WriteMaterialReq materialReq);

    /**
     * 上传文件或文件夹
     * @param uploadReqVO
     */
    void uploadFileAndFolder(DataFileUploadReqVO uploadReqVO);

    /**
     * 上传文件
     * @param uploadReqVO
     */
    void uploadFile(DataFileUploadReqVO uploadReqVO);


    /**
     * 删除
     * @param ids
     */
    void  del(WriteDeleteRequest ids);

    /**
     *判断是否存在同名文件
     * @param fileNameRspVO
     * @return
     */
    FileExistRspVO existFile(FileNameRspVO fileNameRspVO);

    /**
     * 判断文件夹是否同名
     * @param folderId
     * @param folderName
     * @return
     */
    DataFolderExistRspVO existFolder(Long folderId, String folderName);



    /**
     * 修改标签
     * @param req
     */
    void  updateWriteLabel(WriteMaterialLabelReq req);

    /**
     * 获取列表
     * @param ids
     * @return
     */
    List<WriteMaterial> getListByIds(List<Long> ids);

    /**
     * 解析重试
     * @param entityId
     */
    void retryAll(Long entityId);

}
