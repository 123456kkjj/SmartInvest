package com.grgbanking.wangdao.service.write;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.grgbanking.wangdao.domain.model.WriteImageLibrary;
import com.grgbanking.wangdao.domain.param.write.common.WriteDeleteRequest;
import com.grgbanking.wangdao.domain.param.write.image.WriteImageLibraryQueryRequest;
import com.grgbanking.wangdao.domain.param.write.image.WriteImageLibraryResponse;
import com.grgbanking.wangdao.domain.param.write.image.WriteImageLibrarySaveRequest;

public interface IWriteImageLibraryService extends IService<WriteImageLibrary> {

    Long create(WriteImageLibrarySaveRequest req);

    void update(Long id, WriteImageLibrarySaveRequest req);

    IPage<WriteImageLibraryResponse> pageQuery(WriteImageLibraryQueryRequest req);

    void del(WriteDeleteRequest req);
}