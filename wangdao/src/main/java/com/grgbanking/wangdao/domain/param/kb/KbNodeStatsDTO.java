package com.grgbanking.wangdao.domain.param.kb;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author wuzefan
 * @date 2026-09-08
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class KbNodeStatsDTO {

    private Long id;

    private Integer totalCount;

    private Integer completedCount;

    private Long totalSize;
}