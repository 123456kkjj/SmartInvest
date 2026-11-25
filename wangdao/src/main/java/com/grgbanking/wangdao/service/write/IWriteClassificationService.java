package com.grgbanking.wangdao.service.write;

import cn.hutool.core.lang.tree.Tree;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.grgbanking.wangdao.domain.model.WriteClassification;
import com.grgbanking.wangdao.domain.param.write.calssification.WriteClassificationAddRequest;
import com.grgbanking.wangdao.domain.param.write.calssification.WriteClassificationQueryRequest;
import com.grgbanking.wangdao.domain.param.write.calssification.WriteClassificationResponse;

import java.util.List;

/**
 * @author huangliwen
 * @date 2025/6/3 14:52
 * @description: 写作分类服务
 */
public interface IWriteClassificationService extends IService<WriteClassification> {


    /**
     * 新增写作分类
     * @param req
     * @return 分类ID
     */
    Long addClassification(WriteClassificationAddRequest req);

    /**
     * 更新写作分类
     * @param id 分类ID
     * @param req
     * @return 分类ID
     */
    Long updateClassification(Long id , WriteClassificationAddRequest req);

    /**
     * 删除写作分类
     * @param id 分类ID
     * @return 分类ID
     */
    Long deleteClassification(Long id);


    /**
     * 批量删除写作分类
     */
    void deleteBatchClassification(List<Long> ids);



    /**
     * 分类分页查询
     * @param req
     * @return
     */
    IPage<WriteClassificationResponse> queryPage(WriteClassificationQueryRequest req);

    /**
     * 根据分类名称查询分类信息
     * @param name 名称
     * @return 分类信息
     */
    WriteClassification getClassificationByName(String name, Integer type);


    /**
     * 根据分类ID与分类类型查询分类信息
     * @param ids 分类IDlist
     * @param type 分类类型
     * @return 分类信息
     */
    List<WriteClassification>  getClassificationByIdsAndType(List<Long> ids, Integer type);

    /**
     * 获取分类树
     * @param typeSentence
     * @return
     */
    List<Tree<Long>> getClassificationTree(int typeSentence);


    /**
     * 新增分类(相同名称的分类直接返回)
     * @param req
     * @return 分类ID
     */
    Long addClassificationIfNotExist(WriteClassificationAddRequest req);

}
