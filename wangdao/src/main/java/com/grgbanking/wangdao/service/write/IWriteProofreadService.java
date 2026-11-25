package com.grgbanking.wangdao.service.write;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.grgbanking.wangdao.domain.model.WriteProofread;
import com.grgbanking.wangdao.domain.param.write.proofread.WriteProofreadQueryReq;
import com.grgbanking.wangdao.domain.param.write.proofread.WriteProofreadSaveReq;

import javax.validation.constraints.NotNull;

/**
 * 文件校对配置业务接口
 */
public interface IWriteProofreadService extends IService<WriteProofread> {

    /**
     * 创建
     */
    void create(WriteProofreadSaveReq req);

    /**
     * 修改
     */
    void updateById(@NotNull Long id, WriteProofreadSaveReq req);

    /**
     * 分页查询
     */
    IPage<WriteProofread> pageQuery(WriteProofreadQueryReq req);
}
