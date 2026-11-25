package com.grgbanking.wangdao.service.chat;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.grgbanking.wangdao.domain.model.ChatRecord;
import com.grgbanking.wangdao.domain.param.chat.ChatFeedbackContentRequest;
import com.grgbanking.wangdao.domain.param.chat.ChatRecordDetailResponse;
import com.grgbanking.wangdao.domain.param.chat.ChatRecordExportModel;
import com.grgbanking.wangdao.domain.param.chat.ChatRecordQueryResponse;
import com.grgbanking.wangdao.domain.param.model.PageQueryChatRecord;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 问答权限服务
 * @author ryan
 * @version 1.0
 * @time 2023/6/25
 */
public interface IChatRecordService extends IService<ChatRecord> {

    void deleteById(@NotNull Long id);

    void deleteByChatNo(@NotNull String chatNo);

    /**
     * 分页查询
     * @param request
     * @return
     */
    IPage<ChatRecordQueryResponse> pageQuery(PageQueryChatRecord request);

    List<ChatRecord> historyListForModel(@NotNull Long modelId);

    List<ChatRecord> historyListForBot();

    List<ChatRecordDetailResponse> historyDetail(@NotNull String chatNo);

    void like(@NotNull Long id);

    void dislike(@NotNull Long id, ChatFeedbackContentRequest request);

    /**
     * 导出数据
     * @param request 查询条件
     * @return
     */
    List<ChatRecordExportModel> export(PageQueryChatRecord request);
}
