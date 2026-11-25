package com.grgbanking.wangdao.service.write;

import com.baomidou.mybatisplus.extension.service.IService;
import com.grgbanking.wangdao.domain.model.SentenceClassificationRel;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author huangliwen
 * @date 2025/6/4 8:39
 * @description:
 */
public interface ISentenceClassificationRelService extends IService<SentenceClassificationRel> {



    void deleteByClassificationId(Long classificationId);

    void deleteBySentenceId(Long sentenceId);

    List<SentenceClassificationRel> getRelByClassficationIds(List<Long> subClassificationIds);

    void deleteBySentenceIds( List<Long> ids);
}
