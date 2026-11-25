package com.grgbanking.wangdao.service.system.impl;

import cn.hutool.core.lang.Assert;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.grgbanking.wangdao.converter.UsageFeedbackConverter;
import com.grgbanking.wangdao.domain.model.SysUser;
import com.grgbanking.wangdao.domain.model.UsageFeedback;
import com.grgbanking.wangdao.domain.param.usage.GetUsageFeedbackListResponse;
import com.grgbanking.wangdao.domain.param.usage.PageQueryUsageFeedback;
import com.grgbanking.wangdao.domain.param.usage.SaveUsageFeedbackRequest;
import com.grgbanking.wangdao.mapper.UsageFeedbackMapper;
import com.grgbanking.wangdao.service.system.IUsageFeedbackService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

/**
 * @author ryan
 * @version 1.0
 * @time 2023/6/25
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UsageFeedbackServiceImpl extends ServiceImpl<UsageFeedbackMapper, UsageFeedback>
        implements IUsageFeedbackService {

    private final UsageFeedbackConverter baseConvert;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(SaveUsageFeedbackRequest request) {
        UsageFeedback entity = baseConvert.saveRequestToEntity(request);
        boolean save = this.save(entity);

        Assert.isTrue(save,"保存失败");
    }

    /**
     * 处理
     * @param id 主键
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void handleById(Long id) {

        boolean update = this.update(Wrappers.<UsageFeedback>lambdaUpdate()
                .set(UsageFeedback::getHandleResult, 1)
                .eq(UsageFeedback::getId, id)
        );

        Assert.isTrue(update,"处理失败");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteById(Long id) {

        boolean remove = this.removeById(id);

        Assert.isTrue(remove,"删除失败");
    }

    @Override
    public IPage<GetUsageFeedbackListResponse> pageQuery(PageQueryUsageFeedback request) {

        //构建分页参数
        Page<UsageFeedback> page = new Page<>(request.getPageNo(), request.getPageSize());

        IPage<GetUsageFeedbackListResponse> result = this.baseMapper.selectJoinPage(page, GetUsageFeedbackListResponse.class, new MPJLambdaWrapper<UsageFeedback>()
                .leftJoin(SysUser.class, SysUser::getId, UsageFeedback::getCreateId)
                .selectAll(UsageFeedback.class)
                .selectAs(SysUser::getNickName, GetUsageFeedbackListResponse::getCreateUser)
                .eq(Objects.nonNull(request.getDataType()), UsageFeedback::getDataType, request.getDataType())
                .eq(Objects.nonNull(request.getDataSource()), UsageFeedback::getDataSource, request.getDataSource())
                .eq(Objects.nonNull(request.getHandleResult()), UsageFeedback::getHandleResult, request.getHandleResult())
                .like(StringUtils.isNotBlank(request.getContactWay()), UsageFeedback::getContactWay, request.getContactWay())
                .ge(Objects.nonNull(request.getStartTime()), UsageFeedback::getCreateTime, request.getEndTime())
                .le(Objects.nonNull(request.getStartTime()), UsageFeedback::getCreateTime, request.getEndTime())
        );

        return result;
    }
}
