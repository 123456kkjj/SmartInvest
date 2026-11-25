package com.grgbanking.wangdao.service.chat;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.grgbanking.wangdao.domain.model.ChatAssistant;
import com.grgbanking.wangdao.domain.param.model.*;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 助手管理业务逻辑
 * @author ryan
 * @version 1.0
 * @time 2023/6/25
 */
public interface IChatAssistantService extends IService<ChatAssistant> {

    /**
     * 创建助手信息
     * @param request
     */
    void create(SaveChatModelRequest request);

    /**
     * 根据id删除助手信息
     * @param id 助手id
     */
    void deleteById(@NotNull Long id);

    /**
     * 修改助手信息
     * @param request
     */
    void updateById(@NotNull Long id, SaveChatModelRequest request);

    /**
     * 获取当前用户可使用的助手列表
     * @return
     */
    List<GetChatModelListResponse> listAll();

    /**
     * 获取当前用户可使用的助手列表
     * @return
     */
    List<ChatAssistant> viewList();

    /**
     * 根据id查询助手信息
     * @param id
     * @return
     */
    ChatAssistant getNotNullById(@NotNull Long id);

    /**
     * 分页查询助手信息
     * @param request
     * @return
     */
    IPage<ChatAssistant> pageQuery(PageQueryChatModel request);

    /**
     * 详情
     * @param id
     * @return
     */
    ChatAssistant detail(@NotNull Long id);

    /**
     * 获取默认助手
     * @return
     */
    ChatAssistant defaultModel();

    /**
     * 获取用户助手列表（包含未选中项
     * @param userId 用户id
     * @param unselectKey 是否包含未选中项
     * @return
     */
    List<GetChatModelViewResponse> getViewListByUserId(Long userId, boolean unselectKey);

    /**
     * 获取微信用户模型列表（包含未选中项
     * @param openid
     * @return
     */
    List<GetChatModelViewResponse> modelApplyList(@NotNull String openid);

    List<ChatAssistant> getByModelType(@NotNull Integer modelType);

    // 默认知识库
    void saveDefaultLibrary(@NotNull Long id, List<ModelLibraryData> libraries);

    List<ModelLibraryData> getDefaultLibrary(@NotNull Long id);

    List<ChatAssistant> viewListByRole();

    /**
     * 获取有推荐问题的领域列表
     * @param id 助手Id
     * @return 领域列表
     */
    List<ChatFaqDepartmentVO> getDepartment(Long id);

    /**
     * 获取集合助手列表
     * @param modelType
     * @return
     */
    List<ChatAssistant> aggregateList(Integer modelType);

    /**
     * 获取该集合助手的子助手列表
     * @param id ID
     * @return 助手列表
     */
    List<ChatAssistant> getSub(Long id);
}
