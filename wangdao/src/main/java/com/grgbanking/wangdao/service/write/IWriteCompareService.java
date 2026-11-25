package com.grgbanking.wangdao.service.write;

import com.grgbanking.wangdao.domain.param.write.compare.WriteCompareDocRequest;
import com.grgbanking.wangdao.domain.param.write.compare.WriteCompareDocResponse;

/**
 * @author zting5
 * @description
 * @date 2025/7/1 14:17
 * @since
 */
public interface IWriteCompareService {

    WriteCompareDocResponse docCompare(WriteCompareDocRequest docRequest);
}