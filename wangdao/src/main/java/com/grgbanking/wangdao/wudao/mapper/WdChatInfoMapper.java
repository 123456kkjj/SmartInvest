package com.grgbanking.wangdao.wudao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.grgbanking.wangdao.wudao.entity.dto.ChatDetailDto;
import com.grgbanking.wangdao.wudao.entity.vo.req.ChatDetailReq;
import com.grgbanking.wangdao.wudao.entity.vo.resp.ChatDetailResp;
import com.grgbanking.wangdao.wudao.model.WdChatInfoPO;
import org.apache.ibatis.annotations.Param;

/**
 * @Entity com.macau.chipmate.palm.model.WdChatInfoPO
 */
public interface WdChatInfoMapper extends BaseMapper<WdChatInfoPO> {


    Page<ChatDetailDto> queryChatDetail(Page<ChatDetailResp> page, @Param("req") ChatDetailReq req);

}




