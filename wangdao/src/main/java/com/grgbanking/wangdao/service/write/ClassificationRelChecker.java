package com.grgbanking.wangdao.service.write;

/**
 * @author huangliwen
 * @date 2025/6/18 10:26
 * @description: 分类引用检查器接口
 */
public interface ClassificationRelChecker {

    boolean isClassificationRel(Long subClassificationId);

    String getRefType();

    void deleteClassificationRel(Long subClassificationId);

}
