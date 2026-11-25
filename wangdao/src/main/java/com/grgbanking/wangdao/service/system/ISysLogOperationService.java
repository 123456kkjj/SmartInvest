package com.grgbanking.wangdao.service.system;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.grgbanking.wangdao.domain.model.SysLogOperation;
import com.grgbanking.wangdao.domain.param.log.GetOperationLogListRequest;
import com.grgbanking.wangdao.domain.param.log.OperationLogSaveRequest;

/**
 * @author ryan
 * @version 1.0
 * @time 2023/6/25
 */
public interface ISysLogOperationService extends IService<SysLogOperation> {

    IPage<SysLogOperation> pageQuery(GetOperationLogListRequest request);

    void create(OperationLogSaveRequest request);
}
