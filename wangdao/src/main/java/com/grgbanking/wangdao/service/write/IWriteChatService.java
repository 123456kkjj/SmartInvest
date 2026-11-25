package com.grgbanking.wangdao.service.write;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.grgbanking.wangdao.domain.model.WriteChat;
import com.grgbanking.wangdao.domain.param.write.ai.WriteChatData;
import com.grgbanking.wangdao.domain.param.write.ai.WriteChatReq;

import java.util.List;

/**
 * @author huangliwen
 * @date 2025/7/8 9:27
 * @description:
 */
public interface IWriteChatService extends IService<WriteChat> {

    String getChatIdByDocId(Long docId);


    List<WriteChatData> getChatDataByWriterId(String writerId);

    WriteChat getChatByChatId(String chatId);


    Page<WriteChatData> getChatDataByDocId(Long docId, WriteChatReq req);

    Boolean chatExist(Long docId);
}
