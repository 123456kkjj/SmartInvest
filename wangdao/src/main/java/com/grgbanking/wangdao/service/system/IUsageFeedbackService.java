package com.grgbanking.wangdao.service.system;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.grgbanking.wangdao.domain.model.UsageFeedback;
import com.grgbanking.wangdao.domain.param.usage.GetUsageFeedbackListResponse;
import com.grgbanking.wangdao.domain.param.usage.PageQueryUsageFeedback;
import com.grgbanking.wangdao.domain.param.usage.SaveUsageFeedbackRequest;

import javax.validation.constraints.NotNull;

/**
 * 意见反馈服务
 * @author ryan
 * @version 1.0
 * @time 2023/6/25
 */
public interface IUsageFeedbackService extends IService<UsageFeedback> {

    /**
     * 创建
     * @param request
     */
    void create(SaveUsageFeedbackRequest request);

    /**
     * 根据id删除
     * @param id id
     */
    void deleteById(@NotNull Long id);

    /**
     * 处理反馈
     * @param id
     */
    void handleById(@NotNull Long id);

    /**
     * 分页查询
     * @param request
     * @return
     */
    IPage<GetUsageFeedbackListResponse> pageQuery(PageQueryUsageFeedback request);

}
