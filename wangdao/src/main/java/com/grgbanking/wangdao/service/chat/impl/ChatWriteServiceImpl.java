package com.grgbanking.wangdao.service.chat.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.grgbanking.wangdao.domain.model.ChatWrite;
import com.grgbanking.wangdao.mapper.ChatWriteMapper;
import com.grgbanking.wangdao.service.chat.IChatWriteService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author ryan
 * @version 1.0
 * @time 2023/6/25
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ChatWriteServiceImpl extends ServiceImpl<ChatWriteMapper, ChatWrite>
        implements IChatWriteService {

}
