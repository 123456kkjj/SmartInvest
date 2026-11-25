package com.grgbanking.wangdao.service.write;

import com.baomidou.mybatisplus.extension.service.IService;
import com.grgbanking.wangdao.domain.model.TemplateClassificationRel;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author huangliwen
 * @date 2025/7/14 13:33
 * @description:
 */
public interface ITemplateClassificationRelService extends IService<TemplateClassificationRel> {

    void deleteByClassificationId(Long classificationId);

    void deleteByTemplateId(Long templateId);

    List<TemplateClassificationRel> getRelByClassficationIds(List<Long> subClassificationIds);

    void checkCountBySubClassificationIds( List<Long> subClassificationId, Long currentTemplateId);

    void removeBatchByTemplateIds(List<Long> ids);
}
