package com.grgbanking.wangdao.service.system.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.grgbanking.wangdao.converter.SysDictConverter;
import com.grgbanking.wangdao.domain.model.SysDict;
import com.grgbanking.wangdao.domain.param.dict.GetDictDetailResponse;
import com.grgbanking.wangdao.domain.param.dict.GetDictListRequest;
import com.grgbanking.wangdao.domain.param.dict.SaveDictRequest;
import com.grgbanking.wangdao.mapper.SysDictMapper;
import com.grgbanking.wangdao.service.system.ISysDictService;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * @author lijiheng
 */
@Slf4j
@Service
public class SysDictServiceImpl extends ServiceImpl<SysDictMapper, SysDict> implements ISysDictService {

    @Resource
    private SysDictConverter dictConverter;

    @Override
    public IPage<GetDictDetailResponse> getDictList(GetDictListRequest request) {
        //构建分页参数
        Page<SysDict> page = new Page<>(request.getPageNo(), request.getPageSize());

        //构建查询条件
        IPage<SysDict> entityPage = this.baseMapper.selectPage(page, Wrappers.<SysDict>lambdaQuery()
                .like(Objects.nonNull(request.getDictCode()), SysDict::getDictCode, request.getDictCode())
                .like(Objects.nonNull(request.getDictName()), SysDict::getDictName, request.getDictName())
                .like(Objects.nonNull(request.getItemName()), SysDict::getItemName, request.getItemName())
                .like(Objects.nonNull(request.getItemValue()), SysDict::getItemValue, request.getItemValue())
                .orderByAsc(SysDict::getDictCode).orderByAsc(SysDict::getOrderNum)
        );

        //构建返回结果
        Page<GetDictDetailResponse> result = new Page<>(entityPage.getCurrent(), entityPage.getSize(), entityPage.getTotal());
        result.setRecords(dictConverter.entitiesToDetailResponses(entityPage.getRecords()));
        return result;
    }

    @Override
    public List<GetDictDetailResponse> getItemsByCode(@NonNull String dictCode) {
        return dictConverter.entitiesToDetailResponses(this.baseMapper.selectList(
                Wrappers.<SysDict>lambdaQuery().eq(SysDict::getDictCode, dictCode).orderByAsc(SysDict::getOrderNum))
        );
    }

    @Override
    public GetDictDetailResponse getDictById(@NonNull Long id) {
        return dictConverter.entityToDetailResponse(getDictByIdThrowExceptionIfNotFound(id));
    }

    @Override
    public int createDict(@NonNull SaveDictRequest request) {
        return this.baseMapper.insert(dictConverter.createRequestToEntity(request));
    }

    @Override
    public int replicateDict(@NonNull Long sourceId) {
        SysDict dict = getDictByIdThrowExceptionIfNotFound(sourceId);
        dict.setId(null).setItemName(dict.getItemName() + "-副本")
                .setCreateId(null).setCreateTime(null).setUpdateId(null).setUpdateTime(null);
        return this.baseMapper.insert(dict);
    }

    @Override
    public int updateDict(@NonNull Long id, @NonNull SaveDictRequest request) {
        SysDict dict = getDictByIdThrowExceptionIfNotFound(id);
        dictConverter.updateRequestToEntity(request, dict);
        return this.baseMapper.updateById(dict);
    }

    @Override
    public int deleteDictById(@NonNull Long id) {
        getDictByIdThrowExceptionIfNotFound(id);
        return this.baseMapper.deleteById(id);
    }

    private SysDict getDictByIdThrowExceptionIfNotFound(@NonNull Long id) {
        SysDict dict = this.baseMapper.selectById(id);
        Assert.notNull(dict, "找不到字典");
        return dict;
    }
}
