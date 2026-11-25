package com.grgbanking.wangdao.service.system;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.grgbanking.wangdao.domain.model.ApplyUser;
import com.grgbanking.wangdao.domain.param.apply.*;

/**
 * @author zting5
 * @description
 * @date 2023/8/29 11:41
 * @since
 */
public interface IApplyUserService extends IService<ApplyUser> {

    IPage<GetApplyUserDetailResponse> getApplyUserList(GetApplyUserListRequest request);

    Integer createApplyUser(CreateApplyUserRequest request);

    GetApplyUserDetailResponse getUserInfoById(Long id);

    Integer auditApplyUser(AuditApplyUserRequest request);

    Integer batchAudit(BatchAuditRequest request);

    GetApplyUserDetailResponse getCurrentApply();
}