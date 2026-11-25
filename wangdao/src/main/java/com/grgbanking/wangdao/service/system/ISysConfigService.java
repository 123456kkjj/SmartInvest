package com.grgbanking.wangdao.service.system;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.grgbanking.wangdao.domain.model.SysConfig;
import com.grgbanking.wangdao.domain.param.config.PageQuerySysConfig;
import com.grgbanking.wangdao.domain.param.config.SysConfigSaveRequest;
import com.grgbanking.wangdao.domain.param.config.SysConfigViewResp;

import java.util.List;

public interface ISysConfigService extends IService<SysConfig> {

    /** 获取参数列表 */
    List<SysConfig> queryList(PageQuerySysConfig request);

    List<SysConfigViewResp> queryByType(Integer type, String paramCode);

    /** 分页查询参数配置*/
    IPage<SysConfig> pageQuery(PageQuerySysConfig request);

    /** 新增参数配置 */
    void createSysConfig(SysConfigSaveRequest sysConfig);

    /** 修改参数配置 */
    void updateSysConfig(Long id, SysConfigSaveRequest sysConfig);

    /** 删除参数配置 */
    void deleteSysConfigById(Long id);
}
