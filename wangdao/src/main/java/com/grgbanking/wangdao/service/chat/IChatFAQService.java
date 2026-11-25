package com.grgbanking.wangdao.service.chat;

import com.baomidou.mybatisplus.extension.service.IService;
import com.grgbanking.wangdao.domain.model.ChatFAQ;
import com.grgbanking.wangdao.domain.param.model.ChatFaqDepartmentVO;
import com.grgbanking.wangdao.domain.param.model.ChatFaqVO;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 常见问题服务
 * @author ryan
 * @version 1.0
 * @time 2023/6/25
 */
public interface IChatFAQService extends IService<ChatFAQ> {
    /**
     * 根据模型id删除权限
     * @param modelId
     * @return
     */
    boolean deleteByModelId(@NotNull Long modelId);

    /**
     * 保存模型权限
     * @param modelId 模型主键
     * @param faqList 常见问题列表
     * @return
     */
    boolean save(Long modelId, List<ChatFaqVO> faqList);

    /**
     * 获取模型常见问题
     * @param modelId
     * @return
     */
    List<ChatFaqVO> getListByModelId(@NotNull Long modelId, String department);

    /**
     * 获取有推荐问题的领域列表
     * @param id 助手Id
     * @return 领域列表
     */
    List<ChatFaqDepartmentVO> getDepartment(Long id);
}
