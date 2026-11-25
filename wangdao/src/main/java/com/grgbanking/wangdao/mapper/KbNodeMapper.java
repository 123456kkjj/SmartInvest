package com.grgbanking.wangdao.mapper;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.grgbanking.wangdao.domain.model.KbNode;
import com.grgbanking.wangdao.domain.param.kb.KbNodeListReq;
import com.grgbanking.wangdao.domain.param.kb.KbNodeResp;
import com.grgbanking.wangdao.domain.param.kb.KbNodeStatsDTO;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * 知识库 Mapper
 *
 * @author wuzefan
 * @date 2026-09-08
 */
public interface KbNodeMapper extends BaseMapper<KbNode> {

    default List<KbNode> selectByParentId(Long parentId) {
        return selectList(Wrappers.<KbNode>lambdaQuery().eq(KbNode::getParentId, parentId));
    }

    default long countByNameAndParentId(Long parentId, String name, Integer nodeType, Long userId) {
        return this.selectCount(Wrappers.<KbNode>lambdaQuery()
                .eq(Objects.nonNull(parentId), KbNode::getParentId, parentId)
                .eq(Objects.nonNull(nodeType), KbNode::getNodeType, nodeType)
                .eq(Objects.nonNull(userId), KbNode::getCreateId, userId)
                .eq(StrUtil.isNotBlank(name), KbNode::getNodeName, name)
        );
    }

    /**
     * 列表查询（含创建人）
     */
    List<KbNodeResp> selectNodeList(@Param("userId") Long userId, @Param("req") KbNodeListReq req);

    /**
     * 文件夹下文件数量与大小统计
     */
    List<KbNodeStatsDTO> statsFolder(@Param("folderIds") Set<Long> folderIds);
}
