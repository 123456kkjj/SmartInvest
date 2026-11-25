package com.grgbanking.wangdao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.grgbanking.wangdao.domain.model.WriteSentence;
import com.grgbanking.wangdao.domain.param.write.sentence.WriteSentenceQueryRequest;
import com.grgbanking.wangdao.domain.param.write.sentence.WriteSentenceResponse;
import org.apache.ibatis.annotations.Mapper;


/**
 * @author huangliwen
 * @date 2025/6/3 9:59
 * @description:
 */
@Mapper
public interface WriteSentenceMapper extends BaseMapper<WriteSentence> {


    IPage<WriteSentenceResponse> queryPage(IPage<WriteSentenceResponse> page, WriteSentenceQueryRequest req);
}
