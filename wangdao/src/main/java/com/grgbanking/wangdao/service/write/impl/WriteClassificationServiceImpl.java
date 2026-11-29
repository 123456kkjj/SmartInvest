package com.grgbanking.wangdao.service.write.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.lang.tree.Tree;
import cn.hutool.core.lang.tree.TreeNode;
import cn.hutool.core.lang.tree.TreeUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.grgbanking.wangdao.base.constant.WriteBizConstants;
import com.grgbanking.wangdao.base.exception.BaseException;
import com.grgbanking.wangdao.domain.model.WriteClassification;
import com.grgbanking.wangdao.domain.param.write.calssification.WriteClassificationAddRequest;
import com.grgbanking.wangdao.domain.param.write.calssification.WriteClassificationQueryRequest;
import com.grgbanking.wangdao.domain.param.write.calssification.WriteClassificationResponse;
import com.grgbanking.wangdao.mapper.WriteClassificationMapper;
import com.grgbanking.wangdao.service.write.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author huangliwen
 * @date 2025/6/3 14:52
 * @description:
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class WriteClassificationServiceImpl extends ServiceImpl<WriteClassificationMapper, WriteClassification> implements IWriteClassificationService {


    private final ISentenceClassificationRelService relService;

    private final List<ClassificationRelChecker> classificationRelCheckers;



    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addClassification(WriteClassificationAddRequest req) {
        String classificationName = req.getClassificationName();
        WriteClassification classification = getClassificationByName(classificationName,req.getClassificationType());
        if(ObjectUtil.isNull(classification)){
            WriteClassification classificationToAdd = new WriteClassification();
            classificationToAdd.setClassificationType(req.getClassificationType());
            classificationToAdd.setClassificationName(classificationName);
            classificationToAdd.setLevel(1);
            classificationToAdd.setParentId(WriteBizConstants.ROOT);
            this.save(classificationToAdd);
            classification = classificationToAdd;
        }else {
            // 同名检查
            String subClassificationName = req.getSubClassificationName();
            WriteClassification subClassification = getClassificationByNameAndParentId(subClassificationName,classification.getId());
            Assert.isTrue(ObjectUtil.isNull(subClassification),"已存在相同分类");
        }
        WriteClassification subClassification = new WriteClassification();
        subClassification.setClassificationType(req.getClassificationType());
        subClassification.setClassificationName(req.getSubClassificationName());
        subClassification.setLevel(2);
        subClassification.setParentId(classification.getId());
        this.save(subClassification);
        return subClassification.getId();
    }


    @Override
    public Long updateClassification(Long id, WriteClassificationAddRequest req) {
        WriteClassification subClassification = getById(id);
        Assert.isTrue(ObjectUtil.isNotNull(subClassification),"分类不存在");
        String classificationName = req.getClassificationName();
        WriteClassification classification = getClassificationByName(classificationName,req.getClassificationType());
        if(ObjectUtil.isNotNull(classification)){
            subClassification.setParentId(classification.getId());
        }else {
            WriteClassification classificationToAdd = new WriteClassification();
            classificationToAdd.setClassificationType(req.getClassificationType());
            classificationToAdd.setClassificationName(classificationName);
            classificationToAdd.setLevel(1);
            classificationToAdd.setParentId(WriteBizConstants.ROOT);
            this.save(classificationToAdd);
            subClassification.setParentId(classificationToAdd.getId());
        }
        subClassification.setClassificationName(req.getSubClassificationName());
        this.updateById(subClassification);
        return subClassification.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long deleteClassification(Long id) {
        WriteClassification subClassification = this.getById(id);
        for (ClassificationRelChecker checker : classificationRelCheckers) {
            if (checker.isClassificationRel(id)) {
                throw new BaseException("分类已被" + checker.getRefType() + "引用，无法删除");
            }
        }
        this.removeById(id);
        return id;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteBatchClassification(List<Long> ids) {
        if(CollectionUtil.isEmpty(ids)){
            return;
        }
        LambdaQueryWrapper<WriteClassification> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(WriteClassification::getId, ids);
        List<WriteClassification> classificationList = this.list(queryWrapper);
        for (WriteClassification classification : classificationList) {
            for (ClassificationRelChecker checker : classificationRelCheckers) {
                if (checker.isClassificationRel(classification.getId())) {
                    throw new BaseException("分类已被" + checker.getRefType() + "引用，无法删除");
                }
            }
        }
        this.remove(queryWrapper);

    }

    @Override
    public IPage<WriteClassificationResponse> queryPage(WriteClassificationQueryRequest req) {
        IPage<WriteClassificationResponse> page = new Page<>(req.getPageNo(), req.getPageSize());
        IPage<WriteClassificationResponse> record = baseMapper.queryPage(page, req.getClassificationType());
        return record;
    }

    @Override
    public WriteClassification getClassificationByName(String name, Integer type) {
        LambdaQueryWrapper<WriteClassification> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(WriteClassification::getClassificationName, name)
                .eq(WriteClassification::getClassificationType, type)
                .last("LIMIT 1");
        return this.getOne(queryWrapper);
    }


    private WriteClassification getClassificationByNameAndParentId(String name, Long parentId) {
        LambdaQueryWrapper<WriteClassification> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(WriteClassification::getClassificationName, name)
                .eq(WriteClassification::getParentId, parentId)
                .last("LIMIT 1");
        return this.getOne(queryWrapper);
    }




    @Override
    public List<WriteClassification> getClassificationByIdsAndType(List<Long> ids, Integer type) {
        LambdaQueryWrapper<WriteClassification> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(WriteClassification::getId, ids)
                .eq(WriteClassification::getLevel, 2)
                .eq(WriteClassification::getClassificationType, type);
        return this.list(queryWrapper);
    }

    @Override
    public List<Tree<Long>> getClassificationTree(int typeSentence) {
        LambdaQueryWrapper<WriteClassification> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(WriteClassification::getClassificationType, typeSentence);
        List<WriteClassification> classificationList = this.list(queryWrapper);
        List<TreeNode<Long>> nodeList = CollUtil.newArrayList();
        for (WriteClassification classification : classificationList) {
            TreeNode<Long> node = new TreeNode<>();
            node.setId(classification.getId());
            node.setParentId(classification.getParentId());
            node.setName(classification.getClassificationName());
            nodeList.add(node);
        }
        List<Tree<Long>> res = TreeUtil.build(nodeList, WriteBizConstants.ROOT);
        List<Tree<Long>> filterRes = CollectionUtil.newArrayList();
        // 空表时 Hutool TreeUtil.build 会返回 null，直接返回空列表避免 NPE
        if (res == null) {
            return filterRes;
        }
        for (Tree<Long> tree : res) {
            if(CollectionUtil.isNotEmpty(tree.getChildren())){
                filterRes.add(tree);
            }
        }
        return filterRes;
    }

    @Override
    public Long addClassificationIfNotExist(WriteClassificationAddRequest req) {
        String classificationName = req.getClassificationName();
        WriteClassification classification = getClassificationByName(classificationName,req.getClassificationType());
        if(ObjectUtil.isNull(classification)){
            WriteClassification classificationToAdd = new WriteClassification();
            classificationToAdd.setClassificationType(req.getClassificationType());
            classificationToAdd.setClassificationName(classificationName);
            classificationToAdd.setLevel(1);
            classificationToAdd.setParentId(WriteBizConstants.ROOT);
            this.save(classificationToAdd);
            classification = classificationToAdd;
        }else {
            // 同名检查
            String subClassificationName = req.getSubClassificationName();
            WriteClassification subClassification = getClassificationByNameAndParentId(subClassificationName,classification.getId());
            if(ObjectUtil.isNotNull(subClassification)){
                return subClassification.getId();
            }
        }
        WriteClassification subClassification = new WriteClassification();
        subClassification.setClassificationType(req.getClassificationType());
        subClassification.setClassificationName(req.getSubClassificationName());
        subClassification.setLevel(2);
        subClassification.setParentId(classification.getId());
        this.save(subClassification);
        return subClassification.getId();
    }
}
