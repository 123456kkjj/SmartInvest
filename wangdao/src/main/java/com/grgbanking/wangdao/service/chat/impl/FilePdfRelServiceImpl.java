package com.grgbanking.wangdao.service.chat.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.grgbanking.wangdao.domain.model.FilePdfRel;
import com.grgbanking.wangdao.mapper.FilePdfRelMapper;
import com.grgbanking.wangdao.service.chat.IFilePdfRelService;
import org.springframework.stereotype.Service;

/**
 * @author huangliwen
 * @date 2025/7/18 9:31
 * @description:
 */

@Service
public class FilePdfRelServiceImpl extends ServiceImpl<FilePdfRelMapper, FilePdfRel> implements IFilePdfRelService {

    @Override
    public Long getPdfFileIdByOriginalFileId(Long originalFileId) {
        LambdaQueryWrapper<FilePdfRel> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(FilePdfRel::getOriginalFileId, originalFileId)
                .last("LIMIT 1");
        FilePdfRel filePdfRel = this.getOne(queryWrapper);
        if(ObjectUtil.isNotNull(filePdfRel)){
            return filePdfRel.getPdfFileId();
        }else {
            return null;
        }
    }
}
