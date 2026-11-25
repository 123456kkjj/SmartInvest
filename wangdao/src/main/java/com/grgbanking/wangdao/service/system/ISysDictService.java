package com.grgbanking.wangdao.service.system;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.grgbanking.wangdao.domain.model.SysDict;
import com.grgbanking.wangdao.domain.param.dict.GetDictDetailResponse;
import com.grgbanking.wangdao.domain.param.dict.GetDictListRequest;
import com.grgbanking.wangdao.domain.param.dict.SaveDictRequest;
import lombok.NonNull;

import java.util.List;

/**
 * @author lijiheng
 */
public interface ISysDictService extends IService<SysDict> {

    /**
     * 分页查询字典列表
     *
     * @param request 请求参数
     * @return 字典列表
     */
    IPage<GetDictDetailResponse> getDictList(GetDictListRequest request);

    /**
     * 根据字典编码查询字典项列表
     *
     * @param dictCode 字典编码
     * @return 字典项列表
     */
    List<GetDictDetailResponse> getItemsByCode(@NonNull String dictCode);

    /**
     * 查询字典详情
     *
     * @param id 字典主键
     * @return 字典详情
     */
    GetDictDetailResponse getDictById(@NonNull Long id);

    /**
     * 创建字典
     *
     * @param request 请求参数
     * @return 影响行数
     */
    int createDict(@NonNull SaveDictRequest request);

    /**
     * 复制字典
     *
     * @param sourceId 源字典主键
     * @return 影响行数
     */
    int replicateDict(@NonNull Long sourceId);

    /**
     * 更新字典
     *
     * @param id 主键
     * @param request 请求参数
     * @return 影响行数
     */
    int updateDict(@NonNull Long id, @NonNull SaveDictRequest request);

    /**
     * 删除字典
     *
     * @param id 字典主键
     * @return 影响行数
     */
    int deleteDictById(@NonNull Long id);
}
