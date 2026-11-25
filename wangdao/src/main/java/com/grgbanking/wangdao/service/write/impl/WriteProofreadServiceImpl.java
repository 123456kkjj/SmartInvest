package com.grgbanking.wangdao.service.write.impl;

import cn.hutool.core.lang.Assert;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.grgbanking.wangdao.domain.model.WriteProofread;
import com.grgbanking.wangdao.domain.param.write.proofread.WriteProofreadQueryReq;
import com.grgbanking.wangdao.domain.param.write.proofread.WriteProofreadSaveReq;
import com.grgbanking.wangdao.mapper.WriteProofreadMapper;
import com.grgbanking.wangdao.service.write.IWriteProofreadService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.constraints.NotNull;
import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class WriteProofreadServiceImpl extends ServiceImpl<WriteProofreadMapper, WriteProofread>
        implements IWriteProofreadService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(WriteProofreadSaveReq req) {
        // 数据校验
        this.saveValidate(null, req);
        WriteProofread entity = new WriteProofread();
        entity.setName(req.getName());
        entity.setType(req.getType());
        entity.setKeyword_list(req.getKeyword_list());
        boolean save = this.save(entity);

        Assert.isTrue(save, "保存失败");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateById(Long id, WriteProofreadSaveReq req) {
        // 检查数据记录是否存在
        WriteProofread entity = this.getNotNullById(id);
        // 数据校验
        this.saveValidate(id, req);
        entity.setName(req.getName());
        entity.setType(req.getType());
        entity.setKeyword_list(req.getKeyword_list());
        boolean update = this.updateById(entity);

        Assert.isTrue(update,"修改失败");
    }

    @Override
    public IPage<WriteProofread> pageQuery(WriteProofreadQueryReq req) {
        Page<WriteProofread> page = new Page<>(req.getPageNo(), req.getPageSize());

        return this.baseMapper.selectPage(page, Wrappers.<WriteProofread>lambdaQuery()
                .like(StringUtils.isNotBlank(req.getName()), WriteProofread::getName, req.getName())
                .like(Objects.nonNull(req.getType()), WriteProofread::getType, req.getType())
                .orderByDesc(WriteProofread::getId)
        );
    }

    public WriteProofread getNotNullById(@NotNull Long id) {
        WriteProofread entity = super.getById(id);
        Assert.notNull(entity, "记录不存在");
        return entity;
    }

    /**
     * 数据保存检查
     * @param id 主键
     * @param req
     */
    public void saveValidate(Long id, WriteProofreadSaveReq req){
        // 检查是否存在相同模型名
        long sameNameCount = this.count(Wrappers.<WriteProofread>lambdaQuery()
                .ne(Objects.nonNull(id), WriteProofread::getId, id)
                .eq(WriteProofread::getName, req.getName()));
        Assert.isTrue(sameNameCount == 0,"存在相同校对项");
    }
}
