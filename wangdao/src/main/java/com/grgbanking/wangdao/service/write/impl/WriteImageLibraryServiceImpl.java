package com.grgbanking.wangdao.service.write.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.grgbanking.wangdao.base.security.AuthenticationContextHolder;
import com.grgbanking.wangdao.domain.model.WriteImage;
import com.grgbanking.wangdao.domain.model.WriteImageLibrary;
import com.grgbanking.wangdao.domain.param.write.common.WriteDeleteRequest;
import com.grgbanking.wangdao.domain.param.write.image.WriteImageLibraryQueryRequest;
import com.grgbanking.wangdao.domain.param.write.image.WriteImageLibraryResponse;
import com.grgbanking.wangdao.domain.param.write.image.WriteImageLibrarySaveRequest;
import com.grgbanking.wangdao.mapper.WriteImageLibraryMapper;
import com.grgbanking.wangdao.mapper.WriteImageMapper;
import com.grgbanking.wangdao.service.system.ISysFileInfoService;
import com.grgbanking.wangdao.service.write.IWriteImageLibraryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class WriteImageLibraryServiceImpl extends ServiceImpl<WriteImageLibraryMapper, WriteImageLibrary>
        implements IWriteImageLibraryService {

    private final WriteImageMapper imageMapper;
    private final ISysFileInfoService fileInfoService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(WriteImageLibrarySaveRequest req) {
        Long userId = AuthenticationContextHolder.getUserId();
        long count = baseMapper.countByName(req.getLibraryName(), null, userId);
        Assert.isFalse(count > 0, "图库名称已存在");

        WriteImageLibrary entity = new WriteImageLibrary();
        entity.setLibraryName(req.getLibraryName());
        entity.setLibraryDesc(req.getLibraryDesc());
        this.save(entity);
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, WriteImageLibrarySaveRequest req) {
        WriteImageLibrary entity = this.getOwnById(id);
        long count = baseMapper.countByName(req.getLibraryName(), id, entity.getCreateId());
        Assert.isFalse(count > 0, "图库名称已存在");

        entity.setLibraryName(req.getLibraryName());
        entity.setLibraryDesc(req.getLibraryDesc());
        this.updateById(entity);
    }

    @Override
    public IPage<WriteImageLibraryResponse> pageQuery(WriteImageLibraryQueryRequest req) {
        Long userId = AuthenticationContextHolder.getUserId();
        Page<WriteImageLibrary> page = new Page<>(req.getPageNo(), req.getPageSize());
        IPage<WriteImageLibrary> entityPage = this.page(page, Wrappers.<WriteImageLibrary>lambdaQuery()
                .eq(WriteImageLibrary::getCreateId, userId)
                .like(StrUtil.isNotBlank(req.getKeyword()), WriteImageLibrary::getLibraryName, req.getKeyword())
                .orderByDesc(WriteImageLibrary::getCreateTime)
        );

        Page<WriteImageLibraryResponse> result = new Page<>(entityPage.getCurrent(), entityPage.getSize(), entityPage.getTotal());
        result.setRecords(BeanUtil.copyToList(entityPage.getRecords(), WriteImageLibraryResponse.class));
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void del(WriteDeleteRequest req) {
        List<Long> ids = req.getIds();
        if (CollectionUtil.isEmpty(ids)) {
            return;
        }
        Long userId = AuthenticationContextHolder.getUserId();
        long own = baseMapper.countByIdsAndUser(ids, userId);
        Assert.isTrue(own == ids.size(), "存在无权删除的图库");

        // 级联查询图片，用于删除物理文件
        List<WriteImage> images = imageMapper.selectList(Wrappers.<WriteImage>lambdaQuery()
                .in(WriteImage::getLibraryId, ids));
        // 级联删除图片记录
        imageMapper.delete(Wrappers.<WriteImage>lambdaQuery().in(WriteImage::getLibraryId, ids));
        // 删除图库
        this.removeByIds(ids);
        // 删除MinIO物理文件
        for (WriteImage image : images) {
            if (Objects.nonNull(image.getFileId())) {
                try {
                    fileInfoService.deleteFileById(image.getFileId());
                } catch (Exception e) {
                    log.error("[图片库] 删除物理文件失败, fileId={}", image.getFileId(), e);
                }
            }
        }
    }

    private WriteImageLibrary getOwnById(Long id) {
        WriteImageLibrary entity = this.getById(id);
        Assert.notNull(entity, "图库不存在");
        Long userId = AuthenticationContextHolder.getUserId();
        Assert.isTrue(entity.getCreateId().equals(userId), "无权操作该图库");
        return entity;
    }
}