package com.grgbanking.wangdao.service.system;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.grgbanking.wangdao.domain.model.SysLoginLog;
import com.grgbanking.wangdao.domain.param.login.GetLoginLogListRequest;
import com.grgbanking.wangdao.domain.param.login.SysLoginLogModel;

/**
 * @author ryan
 * @version 1.0
 * @time 2023/6/25
 */
public interface ISysLoginLogService extends IService<SysLoginLog> {

    /** 分页查询登录日志 */
    IPage<SysLoginLogModel> pageQuery(GetLoginLogListRequest request);
}
