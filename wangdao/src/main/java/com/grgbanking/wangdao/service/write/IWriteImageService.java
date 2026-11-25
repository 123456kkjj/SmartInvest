package com.grgbanking.wangdao.service.write;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.grgbanking.wangdao.domain.model.WriteImage;
import com.grgbanking.wangdao.domain.param.write.common.WriteDeleteRequest;
import com.grgbanking.wangdao.domain.param.write.image.WriteImageExtractRequest;
import com.grgbanking.wangdao.domain.param.write.image.WriteImageQueryRequest;
import com.grgbanking.wangdao.domain.param.write.image.WriteImageResponse;
import com.grgbanking.wangdao.domain.param.write.image.WriteImageUploadRequest;

public interface IWriteImageService extends IService<WriteImage> {

    void upload(WriteImageUploadRequest req);

    IPage<WriteImageResponse> pageQuery(WriteImageQueryRequest req);

    void del(WriteDeleteRequest req);

    int extractFromDoc(WriteImageExtractRequest req);
}