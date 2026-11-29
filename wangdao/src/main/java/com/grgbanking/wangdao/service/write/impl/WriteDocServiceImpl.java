package com.grgbanking.wangdao.service.write.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.base.Joiner;
import com.grgbanking.wangdao.base.constant.SysConfigEnum;
import com.grgbanking.wangdao.base.constant.WriteDocSourceConstants;
import com.grgbanking.wangdao.base.constant.WriteDocStatusConstants;
import com.grgbanking.wangdao.base.security.AuthenticationContextHolder;
import com.grgbanking.wangdao.domain.model.WriteDoc;
import com.grgbanking.wangdao.domain.param.write.ai.WriteReferenceData;
import com.grgbanking.wangdao.domain.param.write.ai.WriteSummaryWebReq;
import com.grgbanking.wangdao.domain.param.write.doc.WriteDocAddReq;
import com.grgbanking.wangdao.domain.param.write.doc.WriteDocQueryRequest;
import com.grgbanking.wangdao.domain.param.write.doc.WriteDocSaveReq;
import com.grgbanking.wangdao.mapper.SysConfigMapper;
import com.grgbanking.wangdao.mapper.WriteDocMapper;
import com.grgbanking.wangdao.service.write.IWriteDocService;
import com.grgbanking.wangdao.utils.HttpUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class WriteDocServiceImpl
        extends ServiceImpl<WriteDocMapper, WriteDoc>
        implements IWriteDocService {

    private final SysConfigMapper sysConfigMapper;

    @Override
    public IPage<WriteDoc> pageQuery(WriteDocQueryRequest request) {
        Long userId = AuthenticationContextHolder.getUserId();
        Page<WriteDoc> page = new Page<>(request.getPageNo(), request.getPageSize());

        IPage<WriteDoc> result = this.baseMapper.selectPage(page, Wrappers.<WriteDoc>lambdaQuery()
                .select(
                        WriteDoc::getId,
                        WriteDoc::getTitle,
                        WriteDoc::getWords,
                        WriteDoc::getSource,
                        WriteDoc::getCreateId,
                        WriteDoc::getCreateTime,
                        WriteDoc::getContent,
                        WriteDoc::getBidContent
                )
                .eq(WriteDoc::getCreateId, userId)
                .eq(WriteDoc::getStatus, WriteDocStatusConstants.READY.getValue())
                .like(StringUtils.isNotBlank(request.getTitle()), WriteDoc::getTitle, request.getTitle())
                .orderByDesc(WriteDoc::getId)
        );
        // “招标文件”列表统一按招标文件正文统计；没有正文时才回退到成稿 content。
        // 历史上有些记录 words 来自 content、有些来自 bidContent，必须在返回时统一重算。
        result.getRecords().forEach(doc -> {
            String bidContent = doc.getBidContent();
            String source = StringUtils.isNotBlank(bidContent) ? bidContent : doc.getContent();
            doc.setWords(words(source));
            // 列表不需要把大段正文返回给前端
            doc.setContent(null);
            doc.setBidContent(null);
        });
        return result;
    }

    public WriteDoc getNotNullById(Long id) {
        WriteDoc entity = this.getById(id);
        Assert.notNull(entity, "文档记录不存在");
        return entity;
    }

    private void validateStatus(WriteDoc entity, Integer newStatus) {
        if (entity.getStatus() < newStatus) {
            entity.setStatus(newStatus);
        }
    }

    @Override
    public WriteDoc saveFirst(WriteSummaryWebReq req) {

        String keywords = CollUtil.isEmpty(req.getKeywords()) ? null : Joiner.on(",").join(req.getKeywords());

        Long docId = req.getDocId();
        WriteDoc entity;
        if (Objects.isNull(docId)) {
            entity = new  WriteDoc();
            entity.setStatus(WriteDocStatusConstants.DISABLED.getValue());
            entity.setWords(0L);
        } else {
            entity = this.getNotNullById(docId);
        }

        entity.setTitle(req.getTitle());
        entity.setScene(req.getScene());
        entity.setKeywords(keywords);
        entity.setReason(req.getReason());
        entity.setMatter(req.getMatter());
        entity.setRemark(req.getRemark());
        entity.setTemplateId(req.getTemplateId());
        entity.setSource(WriteDocSourceConstants.AI.getValue());
        this.saveOrUpdate(entity);

        return entity;
    }

    @Override
    public WriteDoc saveSummary(Long id, String summary) {

        WriteDoc entity = this.getNotNullById(id);

        // 设置状态
        this.validateStatus(entity, WriteDocStatusConstants.SAVE_SUMMARY.getValue());

        entity.setSummary(summary);
        this.updateById(entity);

        return entity;
    }

    @Override
    public WriteDoc saveOutline(Long id, String outline) {
        WriteDoc entity = this.getNotNullById(id);

        // 设置状态
        this.validateStatus(entity, WriteDocStatusConstants.SAVE_OUTLINE.getValue());

        entity.setOutline(outline);

        this.updateById(entity);

        return entity;
    }

    @Override
    public WriteDoc saveReference(Long id, List<WriteReferenceData> referenceDataList) {
        WriteDoc entity = this.getNotNullById(id);

        // 引用文件序列化
        String reference = null;
        if (CollUtil.isNotEmpty(referenceDataList)) {
            List<WriteReferenceData> uniqueList = referenceDataList.stream()
                    .distinct()
                    .collect(Collectors.toList());
            reference =  JSON.toJSONString(uniqueList);
        }

        // 设置状态
        this.validateStatus(entity, WriteDocStatusConstants.SAVE_REFERENCE.getValue());

        entity.setReference(reference);
        this.updateById(entity);

        return entity;
    }

    @Override
    public void saveContent(WriteDocSaveReq req) {
        Long id = req.getId();
        String content = req.getContent();
        String outline = req.getOutline();
        String bidContent = req.getBidContent();
        Long bidTemplateId = req.getBidTemplateId();

        // “招标文件”维度统一优先按 bidContent 统计，和列表展示保持一致；没有招标文件正文时回退到成稿 content。
        Long words = null;
        if (StringUtils.isNotBlank(bidContent)) {
            words = this.words(bidContent);
        } else if (StringUtils.isNotBlank(content)) {
            words = this.words(content);
        }

        baseMapper.update(null, Wrappers.<WriteDoc>lambdaUpdate()
                .set(StringUtils.isNotBlank(req.getTitle()), WriteDoc::getTitle, req.getTitle())
                .set(StringUtils.isNotBlank(content), WriteDoc::getContent, content)
                .set(StringUtils.isNotBlank(outline), WriteDoc::getOutline, outline)
                .set(StringUtils.isNotBlank(bidContent), WriteDoc::getBidContent, bidContent)
                .set(Objects.nonNull(bidTemplateId), WriteDoc::getBidTemplateId, bidTemplateId)
                .set(StringUtils.isNotBlank(content), WriteDoc::getStatus, WriteDocStatusConstants.READY.getValue())
                .set(Objects.nonNull(words), WriteDoc::getWords, words)
                .eq(WriteDoc::getId, id)
        );
    }

    @Override
    public Long insertByTemplate(WriteDocAddReq req) {
        WriteDoc doc = new WriteDoc();
        doc.setTitle(req.getTitle());
        doc.setContent(req.getContent());
        if (ObjectUtil.isNotNull(req.getContent())) {
            doc.setWords(this.words(req.getContent()));
        }
        doc.setSource(WriteDocSourceConstants.AI.getValue());
        doc.setStatus(WriteDocStatusConstants.READY.getValue());
        this.save(doc);
        return doc.getId();
    }

    public Long words(String text) {
        if (text == null || text.isEmpty()) {
            return 0L;
        }
        // 列表列名是“字符数”：去掉 HTML 标签/实体后，统计非空白字符（中文、英文、数字、标点都算）。
        // 不再按“英文单词”计数，避免同一份招标文件历史值和新值口径不一致。
        String plain = text.replaceAll("<[^>]+>", " ")
                .replace("&nbsp;", " ")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&amp;", "&");
        return (long) plain.replaceAll("\\s+", "").length();
    }

    // 每月1号凌晨0点执行
    @Scheduled(cron = "0 0 0 1 * ?")
    public void executeMonthlyTask() {
        LocalDateTime now = LocalDateTime.now();
        // 这里是每月1号要执行的代码块
        log.info("每月1号定时任务执行 start " + now);

        try {
            // 删除超过1个月没完成的文档
            LocalDateTime before = now.minusMonths(1);
            int count = baseMapper.delete(Wrappers.<WriteDoc>lambdaQuery()
                    .ne(WriteDoc::getStatus, WriteDocStatusConstants.READY.getValue())
                    .lt(WriteDoc::getCreateTime, before)
            );

            log.info("每月1号定时任务执行 end - 删除  {} 条 ", count);
        } catch (Exception e) {
            log.info("每月1号定时任务执行 error", e);
        }
    }
}
