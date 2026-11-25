package com.grgbanking.wangdao.service.chat;

import com.grgbanking.wangdao.domain.model.ChatWrite;
import com.grgbanking.wangdao.domain.param.chat.*;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 问答服务
 * @author ryan
 * @version 1.0
 * @time 2023/6/25
 */
public interface IChatDocService {

    /**
     * 写作
     *
     * @param request  写作参数
     * @param response
     * @return 写作结果
     */
    void write(ChatWriteRequest request, HttpServletResponse response) throws InterruptedException;

    void writeStop(Long chatId);

    /**
     * 生成大纲
     * @param request 参数
     * @return 结果
     */
    ChatOutlineResponse outline(ChatOutlineRequest request);

    /**
     * 保存问答文档信息
     * @param request
     */
    Long saveOrUpdate(SaveArticleRequest request);

    /**
     * 删除
     * @param id 问答文档主键
     */
    void delete(Long id);

    /**
     * 获取文章写作内容
     * @param id 问答文档主键
     * @return
     */
    GetArticleResponse getDoc(Long id);

    /**
     * 查询文章写作列表
     * @param request 查询参数
     * @return 文章写作列表
     */
    List<GetArticleResponse> listArticle(GetArticleRequest request);

    /**
     * 查询文字写作记录
     * @param chatNo 流水号
     * @param writeType 写作类型
     * @return
     */
    List<ChatWrite> writeRecords(String chatNo, String writeType);

}
