package com.grgbanking.wangdao.service.chat;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.grgbanking.wangdao.domain.model.ChatLibrary;
import com.grgbanking.wangdao.domain.param.library.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotNull;

/**
 * 问答知识库服务
 * @author ryan
 * @version 1.0
 * @time 2023/6/25
 */
public interface IChatLibraryService extends IService<ChatLibrary> {

    /**
     * 创建
     * @param request
     */
    void create(SaveChatLibraryRequest request);

    /**
     * 根据id删除
     * @param id 大模型id
     */
    void deleteById(@NotNull Long id);

    /**
     * 数据字典
     * @return
     */
    GetChatLibraryDictResponse dict(@NotNull Long modelId);

    /**
     * 数据字典
     * @return
     */
    GetChatLibraryDictResponse subDict(@NotNull Long parentId);

    /**
     * 修改
     * @param request
     */
    void updateById(@NotNull Long id, @NotNull SaveChatLibraryRequest request);

    /**
     * 分页查询
     * @param request
     * @return
     */
    IPage<GetChatLibraryListResponse> pageQuery(GetChatLibraryListRequest request);

    /**
     * 数据导入
     */
    ImportChatLibraryResponse dataImport(@NotNull Long modelId, Boolean clearData, @NotNull MultipartFile file);
}
