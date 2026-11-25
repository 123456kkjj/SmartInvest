package com.grgbanking.wangdao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.grgbanking.wangdao.domain.model.WriteTemplate;
import com.grgbanking.wangdao.domain.param.write.template.WriteTemplateQueryRequest;
import com.grgbanking.wangdao.domain.param.write.template.WriteTemplateRecordResponse;
import com.grgbanking.wangdao.domain.param.write.template.WriteTemplateResponse;
import com.grgbanking.wangdao.domain.param.write.template.WriteTemplateSysResponse;

/**
 * @author huangliwen
 * @date 2025/6/6 11:17
 * @description:
 */
public interface WriteTemplateMapper extends BaseMapper<WriteTemplate> {

    IPage<WriteTemplateSysResponse> querySysPage(IPage<WriteTemplateSysResponse> page, WriteTemplateQueryRequest req);

    WriteTemplateResponse getTemplateSysDetail(Long templateId);

    IPage<WriteTemplateRecordResponse> queryPage(IPage<WriteTemplateRecordResponse> page, WriteTemplateQueryRequest req);

    void updateTemplateParseContent(Long id, String data);
}
