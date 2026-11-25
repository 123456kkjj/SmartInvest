package com.grgbanking.wangdao.service.write.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.grgbanking.wangdao.domain.model.WriteChat;
import com.grgbanking.wangdao.domain.param.file.GetFileInfoDetailResponse;
import com.grgbanking.wangdao.domain.param.write.ai.WriteChatData;
import com.grgbanking.wangdao.domain.param.write.ai.WriteChatReq;
import com.grgbanking.wangdao.mapper.WriteChatMapper;
import com.grgbanking.wangdao.service.system.ISysFileInfoService;
import com.grgbanking.wangdao.service.write.IWriteChatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author huangliwen
 * @date 2025/7/8 9:28
 * @description:
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class WriteChatServiceImpl extends ServiceImpl<WriteChatMapper, WriteChat> implements IWriteChatService {

    private final ISysFileInfoService fileInfoService;


    @Override
    public String getChatIdByDocId(Long docId) {
        LambdaQueryWrapper<WriteChat> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(WriteChat::getDocId, docId)
                .last("LIMIT 1");
        WriteChat chat = this.getOne(queryWrapper);
        return ObjectUtil.isNotNull(chat)? chat.getChatNo() : null;
    }

    @Override
    public List<WriteChatData> getChatDataByWriterId(String writerId) {
        LambdaQueryWrapper<WriteChat> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(WriteChat::getChatNo, writerId)
                .orderByAsc(WriteChat::getCreateTime);
        List<WriteChat> chatList = this.list(queryWrapper);
        List<WriteChatData> res = Convert.toList(WriteChatData.class, chatList);
        return res;
    }

    @Override
    public WriteChat getChatByChatId(String chatId) {
        LambdaQueryWrapper<WriteChat> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(WriteChat::getChatNo, chatId)
                .last("LIMIT 1");
        WriteChat chat = this.getOne(queryWrapper);
        return chat;
    }

    @Override
    public Page<WriteChatData> getChatDataByDocId(Long docId, WriteChatReq req) {
        LambdaQueryWrapper<WriteChat> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(WriteChat::getDocId, docId)
                .lt(ObjectUtil.isNotNull(req.getEndTime()),WriteChat::getCreateTime,req.getEndTime())
                .orderByDesc(WriteChat::getCreateTime);
        Page<WriteChat> page = new Page<>(req.getPageNo(), req.getPageSize());
        Page<WriteChat> chatList = this.page(page,queryWrapper);
        List<WriteChatData> res = CollectionUtil.newArrayList();
        for (WriteChat chat : chatList.getRecords()) {
            WriteChatData x = new WriteChatData();
            BeanUtil.copyProperties(chat, x);
            if(StrUtil.isNotEmpty(chat.getFileId())){
                x.setFileId(CollectionUtil.newArrayList(chat.getFileId().split(",")));
                List<GetFileInfoDetailResponse> fileInfoDetailList = CollectionUtil.newArrayList();
                for (String fileId : x.getFileId()) {
                    GetFileInfoDetailResponse fileInfoDetail = fileInfoService.getFileById(Convert.toLong(fileId));
                    fileInfoDetailList.add(fileInfoDetail);
                }
                x.setFileInfo(fileInfoDetailList);

            }
            if(StrUtil.isNotEmpty(chat.getReference())){
                JSONArray referenceArray = JSONUtil.parseArray(chat.getReference());
                x.setReference(referenceArray.toList(String.class));
            }
            res.add(x);
        }
        List<WriteChatData> reverseRes = CollectionUtil.reverse(res);
        Page<WriteChatData> newPage = new Page<>(req.getPageNo(), req.getPageSize(), chatList.getTotal());
        newPage.setRecords(reverseRes);
        return newPage;
    }

    @Override
    public Boolean chatExist(Long docId) {
        if(ObjectUtil.isNull(docId)){
            return false;
        }
        LambdaQueryWrapper<WriteChat> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(WriteChat::getDocId, docId);
        long count = this.count(queryWrapper);
        return count > 0;
    }
}
