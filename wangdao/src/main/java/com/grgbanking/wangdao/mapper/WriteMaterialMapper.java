package com.grgbanking.wangdao.mapper;


import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.grgbanking.wangdao.domain.model.WriteMaterial;
import com.grgbanking.wangdao.domain.param.enums.DataFileStatusEnum;
import com.grgbanking.wangdao.domain.param.write.material.WriteMaterialStatsDTO;
import com.grgbanking.wangdao.domain.param.write.material.WriteMaterialReq;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 *  Mapper
 *
 * @author lin
 * @date 2025-06-12
 */
public interface WriteMaterialMapper extends BaseMapper<WriteMaterial> {

    default List<WriteMaterial> selectByParentId(Long parentId) {
        return selectList(Wrappers.<WriteMaterial>lambdaQuery().eq(WriteMaterial::getParentId, parentId));
    }

    default List<WriteMaterial> selectList(Long userId, WriteMaterialReq req) {
        return selectList(Wrappers.<WriteMaterial>lambdaQuery()
                .eq(Objects.nonNull(req.getParentId()), WriteMaterial::getParentId, req.getParentId())
                .like(Objects.nonNull(req.getFileName()), WriteMaterial::getFileName, req.getFileName())
                .like(Objects.nonNull(req.getLabelName()), WriteMaterial::getLabelName, req.getLabelName())
                .eq(WriteMaterial::getCreateId, userId)
        );
    }

    /**
     * 统计数量
     * @param parentId
     * @param name
     * @return
     */
    default long countByNameAndParentId(Long parentId,String name,Integer materialType, Long userId){
        return this.selectCount(Wrappers.<WriteMaterial>lambdaQuery()
                .eq(Objects.nonNull(parentId), WriteMaterial::getParentId, parentId)
                .eq(Objects.nonNull(materialType), WriteMaterial::getMaterialType, materialType)
                .eq(Objects.nonNull(userId), WriteMaterial::getCreateId, userId)
                .eq(StrUtil.isNotBlank(name), WriteMaterial::getFileName, name)
        );
    }

    default List<WriteMaterial> findResourceCatalogList(WriteMaterial writeMaterial) {
        return this.selectList(Wrappers.<WriteMaterial>lambdaQuery()
                .eq(Objects.nonNull(writeMaterial.getParentId()), WriteMaterial::getParentId, writeMaterial.getParentId())
                .eq(Objects.nonNull(writeMaterial.getMaterialType()), WriteMaterial::getMaterialType, writeMaterial.getMaterialType())
                .eq(Objects.nonNull(writeMaterial.getCreateId()), WriteMaterial::getCreateId, writeMaterial.getCreateId())
                .eq(StrUtil.isNotBlank(writeMaterial.getFileName()), WriteMaterial::getFileName, writeMaterial.getFileName())
        );
    }

    default int updateByCompeted(Long id, String content) {
        return update(null, Wrappers.<WriteMaterial>lambdaUpdate()
                .eq(WriteMaterial::getId, id)
                .set(WriteMaterial::getMaterialStatus, DataFileStatusEnum.COMPLETED.getStatus())
                .set(WriteMaterial::getMaterialContent, content)
                .set(WriteMaterial::getUpdateTime, LocalDateTime.now())
        );
    }

    default int updateByFailed(Long id, String remark) {
        return update(null, Wrappers.<WriteMaterial>lambdaUpdate()
                .eq(WriteMaterial::getId, id)
                .set(WriteMaterial::getMaterialStatus, DataFileStatusEnum.FAILED.getStatus())
                .set(WriteMaterial::getRemark, remark)
                .set(WriteMaterial::getUpdateTime, LocalDateTime.now())
        );
    }

    List<WriteMaterialStatsDTO> statsStatusAndSize(@Param("folderIds") Set<Long> folderIds);
}
