package com.grgbanking.wangdao.service.chat.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import com.grgbanking.wangdao.domain.model.ChatFAQ;
import com.grgbanking.wangdao.domain.param.model.ChatFaqDepartmentVO;
import com.grgbanking.wangdao.domain.param.model.ChatFaqVO;
import com.grgbanking.wangdao.mapper.ChatFAQMapper;
import com.grgbanking.wangdao.service.chat.IChatFAQService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.constraints.NotNull;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author ryan
 * @version 1.0
 * @time 2023/6/25
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ChatFAQServiceImpl extends ServiceImpl<ChatFAQMapper, ChatFAQ>
        implements IChatFAQService {

    @Override
    public boolean deleteByModelId(Long modelId) {
        return this.remove(Wrappers.<ChatFAQ>lambdaQuery().eq(ChatFAQ::getModelId, modelId));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean save(Long modelId, List<ChatFaqVO> faqList){
        if (CollectionUtils.isEmpty(faqList)) {
            return Boolean.TRUE;
        }
        boolean result = this.deleteByModelId(modelId);

        Optional.of(faqList)
                // 如果 list 为 null，则创建一个空的 List
                .orElse(Lists.newArrayList())
                .forEach(data -> {
                    ChatFAQ entity = new ChatFAQ(modelId, data.getFaq(), data.getLibraries());
                    this.save(entity);
                });

        return result;
    }

    @Override
    public List<ChatFaqVO> getListByModelId(@NotNull Long modelId, String department) {
        LambdaQueryWrapper<ChatFAQ> query = Wrappers.lambdaQuery();
        query.eq(ChatFAQ::getModelId, modelId);

        // 新增领域匹配
        if (StrUtil.isNotBlank(department)) {
            query.eq(ChatFAQ::getDepartment, department);
        }

        List<ChatFAQ> faqList = this.list(query);

        // 过滤
        return faqList.stream()
                .map(entity -> new ChatFaqVO(
                        entity.getFaq(),
                        StrUtil.emptyIfNull(entity.getLibraries()),
                        StrUtil.emptyIfNull(entity.getDepartment())
                ))
                .collect(Collectors.toList());
    }


    @Override
    public List<ChatFaqDepartmentVO> getDepartment(Long id) {
        List<ChatFAQ> list = this.baseMapper.selectList(
                Wrappers.lambdaQuery(ChatFAQ.class)
                        .select(ChatFAQ::getDepartment)
                        .eq(ChatFAQ::getModelId, id)
        );

        // 如果查询结果为空，直接返回空列表
        if (list == null || list.isEmpty()) {
            return Collections.emptyList();
        }

        /* 修复空值错误 先过滤再映射，先映射会导致空指针 */
        return list.stream()
                // 先过滤掉department为null的ChatFAQ对象
                .filter(chatFAQ -> chatFAQ != null && chatFAQ.getDepartment() != null && !chatFAQ.getDepartment().isEmpty())
                // 再映射为department字段
                .map(ChatFAQ::getDepartment)
                // 过滤空字符串
                .filter(StrUtil::isNotBlank)
                // 去重
                .distinct()
                // 创建ChatFaqDepartmentVO对象
                .map(ChatFaqDepartmentVO::new)
                // 收集结果
                .collect(Collectors.toList());
    }

}
