package com.grgbanking.wangdao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.grgbanking.wangdao.domain.model.WriteArticle;
import com.grgbanking.wangdao.domain.param.write.example.WriteExampleArticleQueryRequest;
import com.grgbanking.wangdao.domain.param.write.example.WriteExampleArticleResponse;

/**
 * @author huangliwen
 * @date 2025/6/5 9:10
 * @description:
 */
public interface WriteArticleMapper extends BaseMapper<WriteArticle> {
    IPage<WriteExampleArticleResponse> queryPage(IPage<WriteExampleArticleResponse> page, WriteExampleArticleQueryRequest req);

    WriteExampleArticleResponse getArticleDetail(Long id);
}
