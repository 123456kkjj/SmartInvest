package com.grgbanking.wangdao.service.chat;

import com.baomidou.mybatisplus.extension.service.IService;
import com.grgbanking.wangdao.domain.model.FilePdfRel;

/**
 * @author huangliwen
 * @date 2025/7/18 9:28
 * @description:
 */
public interface IFilePdfRelService extends IService<FilePdfRel> {


    Long getPdfFileIdByOriginalFileId(Long originalFileId);

}
