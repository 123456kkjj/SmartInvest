package com.grgbanking.wangdao.service.chat.impl;

import cn.hutool.core.lang.Assert;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.base.Stopwatch;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.grgbanking.wangdao.converter.ChatLibraryConverter;
import com.grgbanking.wangdao.domain.model.ChatAssistant;
import com.grgbanking.wangdao.domain.model.ChatLibrary;
import com.grgbanking.wangdao.domain.param.library.*;
import com.grgbanking.wangdao.mapper.ChatAssistantMapper;
import com.grgbanking.wangdao.mapper.ChatLibraryMapper;
import com.grgbanking.wangdao.service.chat.IChatLibraryService;
import com.wuwenze.poi.ExcelKit;
import com.wuwenze.poi.handler.ExcelReadHandler;
import com.wuwenze.poi.pojo.ExcelErrorField;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author ryan
 * @version 1.0
 * @time 2023/6/25
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ChatLibraryServiceImpl extends ServiceImpl<ChatLibraryMapper, ChatLibrary>
        implements IChatLibraryService {

    private final ChatLibraryConverter baseConvert;

    private final ChatAssistantMapper chatAssistantMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(SaveChatLibraryRequest request) {

        ChatLibrary entity = baseConvert.saveRequestToEntity(request);
        boolean save = this.save(entity);

        Assert.isTrue(save,"保存失败");
    }

    /**
     * 修改系统用户信息
     * @param request
     * @param id 主键
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateById(Long id, SaveChatLibraryRequest request) {
        ChatLibrary entity = this.getById(id);

        this.baseConvert.updateRequestToEntity(request, entity);
        boolean update = this.updateById(entity);

        Assert.isTrue(update,"修改失败");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteById(Long id) {
        this.removeById(id);
    }

    public GetChatLibraryDictResponse dict(Long modelId) {

        List<ChatLibrary> list = this.list(Wrappers.<ChatLibrary>lambdaQuery()
                .select(ChatLibrary::getDataFrom, ChatLibrary::getDataCategory, ChatLibrary::getPublishOrg)
                .eq(ChatLibrary::getModelId, modelId)
        );

        List<String> dataFromDict = list.stream().map(ChatLibrary::getDataFrom).distinct().collect(Collectors.toList());
        List<String> dataCategoryDict = list.stream().map(ChatLibrary::getDataCategory).distinct().collect(Collectors.toList());
        List<String> publishOrgDict = list.stream()
                .map(ChatLibrary::getPublishOrg) // 获取原始的 publishOrg 字符串
                .flatMap(org -> Arrays.stream(org.split("\\s+"))) // 按照空格分隔成多个字符串并打平
                .distinct() // 去重
                .collect(Collectors.toList()); // 收集为 List

        return new GetChatLibraryDictResponse(dataFromDict, dataCategoryDict, publishOrgDict);
    }

    public GetChatLibraryDictResponse subDict(Long parentId) {

        List<ChatAssistant> assistantList = chatAssistantMapper.selectList(Wrappers.<ChatAssistant>lambdaQuery()
                .eq(ChatAssistant::getParentId, parentId)
        );
        if (CollectionUtils.isEmpty(assistantList)) {
            return new GetChatLibraryDictResponse();
        }
        List<Long> modelIdList = assistantList.stream().map(ChatAssistant::getId).distinct().collect(Collectors.toList());

        List<ChatLibrary> list = this.list(Wrappers.<ChatLibrary>lambdaQuery()
                .select(ChatLibrary::getDataFrom, ChatLibrary::getDataCategory, ChatLibrary::getPublishOrg)
                .in(ChatLibrary::getModelId, modelIdList)
        );

        List<String> dataFromDict = list.stream().map(ChatLibrary::getDataFrom).distinct().collect(Collectors.toList());
        List<String> dataCategoryDict = list.stream().map(ChatLibrary::getDataCategory).distinct().collect(Collectors.toList());
        List<String> publishOrgDict = list.stream()
                .map(ChatLibrary::getPublishOrg) // 获取原始的 publishOrg 字符串
                .flatMap(org -> Arrays.stream(org.split("\\s+"))) // 按照空格分隔成多个字符串并打平
                .distinct() // 去重
                .collect(Collectors.toList()); // 收集为 List

        return new GetChatLibraryDictResponse(dataFromDict, dataCategoryDict, publishOrgDict);
    }

    @Override
    public IPage<GetChatLibraryListResponse> pageQuery(GetChatLibraryListRequest request) {

        List<Long> modelIdList = Lists.newArrayList();
        if (Objects.nonNull(request.getParentId())) {
            List<ChatAssistant> list = chatAssistantMapper.selectList(Wrappers.<ChatAssistant>lambdaQuery()
                    .eq(ChatAssistant::getParentId, request.getParentId())
            );
            modelIdList = list.stream().map(ChatAssistant::getId).distinct().collect(Collectors.toList());
        } else if (Objects.nonNull(request.getModelId())) {
            modelIdList.add(request.getModelId());
        }

        if (CollectionUtils.isEmpty(modelIdList)) {
            Page<GetChatLibraryListResponse> result = new Page<>(0, 0, 0);
            result.setRecords(Lists.newArrayList());
            return result;
        }

        IPage<ChatLibrary> iPage = new Page<>(request.getPageNo(), request.getPageSize());
        IPage<ChatLibrary> entityPage = this.page(iPage, Wrappers.<ChatLibrary>lambdaQuery()
                .in(ChatLibrary::getModelId,modelIdList)
                .like(StringUtils.isNotBlank(request.getFileName()), ChatLibrary::getFileName, request.getFileName())
                .eq(StringUtils.isNotBlank(request.getDataFrom()), ChatLibrary::getDataFrom, request.getDataFrom())
                .eq(StringUtils.isNotBlank(request.getDataCategory()), ChatLibrary::getDataCategory, request.getDataCategory())
                .ge(Objects.nonNull(request.getPublishDateBegin()), ChatLibrary::getPublishDate, request.getPublishDateBegin())
                .le(Objects.nonNull(request.getPublishDateEnd()), ChatLibrary::getPublishDate, request.getPublishDateEnd())
                // 针对publish_org字段会有"民政部 公安部 财政部 劳动和社会保障部 建设部 卫生部"的值
                // 条件为"民政部"时，能查出"民政部"、"民政部 公安部 财政部"，不能查出"中国民政部"
                // SQLite 兼容：逗号分隔包含判断（等价 FIND_IN_SET）
                .apply(StringUtils.isNotBlank(request.getPublishOrg()),
                        "instr(',' || replace(publish_org, ' ', ',') || ',', ',' || {0} || ',') > 0",
                        request.getPublishOrg())
                .orderByAsc(ChatLibrary::getId)
        );
        Page<GetChatLibraryListResponse> result = new Page<>(entityPage.getCurrent(), entityPage.getSize(), entityPage.getTotal());
        result.setRecords(baseConvert.entitiesToListResponses(entityPage.getRecords()));

        return result;
    }

    @Override
    public ImportChatLibraryResponse dataImport(Long modelId, Boolean clearData, MultipartFile file){
        Assert.isFalse(file.isEmpty(), "导入文件为空");

        String filename = file.getOriginalFilename();
        Assert.isTrue(StringUtils.endsWith(filename, ".xlsx"), "只支持.xlsx类型文件导入");

        Stopwatch stopwatch = Stopwatch.createStarted();
        final List<ImportChatLibraryDTO> dataList = Lists.newArrayList();
        final List<Map<String, Object>> error = Lists.newArrayList();
        final String key_row = "row";
        final String key_errorFields = "errorFields";

        try {
            ExcelKit.$Import(ImportChatLibraryDTO.class).readXlsx(file.getInputStream(), new ExcelReadHandler<ImportChatLibraryDTO>() {
                @Override
                public void onSuccess(int sheet, int row, ImportChatLibraryDTO data) {
                    dataList.add(data);
                }

                @Override
                public void onError(int sheet, int row, List<ExcelErrorField> errorFields) {
                    error.add(ImmutableMap.of(key_row, row, key_errorFields, errorFields));
                }
            });
        } catch (Exception e) {

        }

        if (CollectionUtils.isEmpty(dataList)) {
            Assert.notEmpty(error, "导入数据不能为空");
        } else {
            this.importSave(modelId, clearData, dataList);
        }

        return new ImportChatLibraryResponse(stopwatch.stop().toString(), dataList, error);
    }

    public void importSave(Long modelId, Boolean clearData, List<ImportChatLibraryDTO> dataList) {

        // 清空旧数据
        if (Objects.nonNull(clearData) && clearData) {
            this.remove(Wrappers.<ChatLibrary>lambdaQuery().eq(ChatLibrary::getModelId, modelId));
        }

        final String remark = "IMPORT";
        for (ImportChatLibraryDTO data : dataList) {
            String dataFrom = data.getDataFrom();
            String dataCategory = data.getDataCategory();
            String fileName = data.getFileName();
            String fileUrl = data.getFileUrl();
            String publishOrg = data.getPublishOrg();
            LocalDate publishDate = data.getPublishDate();

            ChatLibrary entity = this.getOne(Wrappers.<ChatLibrary>lambdaQuery()
                    .eq(ChatLibrary::getModelId, modelId)
                    .eq(ChatLibrary::getDataFrom, dataFrom)
                    .eq(ChatLibrary::getDataCategory, dataCategory)
                    .eq(ChatLibrary::getFileName, fileName)
                    .eq(ChatLibrary::getPublishOrg, publishOrg)
            );

            if (Objects.isNull(entity)) {
                entity = new ChatLibrary();
                entity.setModelId(modelId).setDataFrom(dataFrom).setDataCategory(dataCategory).setFileName(fileName)
                        .setFileUrl(fileUrl).setPublishOrg(publishOrg).setPublishDate(publishDate).setRemark(remark);
                this.save(entity);
            } else {
                entity.setModelId(modelId).setDataFrom(dataFrom).setDataCategory(dataCategory).setFileName(fileName)
                        .setFileUrl(fileUrl).setPublishOrg(publishOrg).setPublishDate(publishDate).setRemark(remark);
                this.updateById(entity);
            }
        }
    }
}
