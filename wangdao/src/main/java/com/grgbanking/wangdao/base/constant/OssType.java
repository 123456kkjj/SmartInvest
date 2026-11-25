package com.grgbanking.wangdao.base.constant;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author zhuokunteng
 */
@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public enum OssType {

    /**
     * GRG OBS
     */
    GRG_OBS,
    /**
     * MINIO
     */
    MINIO;

}
