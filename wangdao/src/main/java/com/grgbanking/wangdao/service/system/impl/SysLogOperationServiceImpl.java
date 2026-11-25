package com.grgbanking.wangdao.service.system.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.grgbanking.wangdao.domain.model.SysLogOperation;
import com.grgbanking.wangdao.domain.param.log.GetOperationLogListRequest;
import com.grgbanking.wangdao.domain.param.log.OperationLogSaveRequest;
import com.grgbanking.wangdao.mapper.SysLogOperationMapper;
import com.grgbanking.wangdao.service.system.ISysLogOperationService;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * @author ryan
 * @version 1.0
 * @time 2023/6/25
 */
@Service
public class SysLogOperationServiceImpl extends ServiceImpl<SysLogOperationMapper, SysLogOperation>
            implements ISysLogOperationService {

    @Override
    public IPage<SysLogOperation> pageQuery(GetOperationLogListRequest request) {
        IPage<SysLogOperation> page = new Page<>(request.getPageNo(), request.getPageSize());

        IPage<SysLogOperation> iPage = this.baseMapper.selectPage(page, Wrappers.<SysLogOperation>lambdaQuery()
                .eq(Objects.nonNull(request.getStatus()), SysLogOperation::getStatus, request.getStatus())
                .like(Objects.nonNull(request.getOperation()), SysLogOperation::getOperation, request.getOperation())
                .like(Objects.nonNull(request.getRequestUri()), SysLogOperation::getRequestUri, request.getRequestUri())
                .eq(Objects.nonNull(request.getRequestMethod()), SysLogOperation::getRequestMethod, request.getRequestMethod())
                .like(Objects.nonNull(request.getIp()), SysLogOperation::getIp, request.getIp())
                .like(Objects.nonNull(request.getUsername()), SysLogOperation::getUsername, request.getUsername())
                .ge(Objects.nonNull(request.getStartTime()), SysLogOperation::getCreateTime, request.getStartTime())
                .le(Objects.nonNull(request.getEndTime()), SysLogOperation::getCreateTime, request.getEndTime())
                .orderByDesc(SysLogOperation::getId)
        );

        return iPage;
    }

    @Override
    public void create(OperationLogSaveRequest request){
        SysLogOperation entity = new SysLogOperation();
        entity.setOperation(request.getOperation());
        entity.setRequestUri(request.getRequestUri());
        entity.setRequestMethod(request.getRequestMethod());
        entity.setRequestParams(Objects.isNull(request.getRequestParams()) ? null : request.getRequestParams().toString());
        entity.setRequestTime(request.getRequestTime());
        entity.setIp(request.getIp());
        entity.setUsername(request.getUsername());
        entity.setStatus(request.getStatus());
        entity.setRemark(request.getRemark());
        this.save(entity);
    }
}
