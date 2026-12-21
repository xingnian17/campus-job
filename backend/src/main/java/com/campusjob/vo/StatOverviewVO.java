package com.campusjob.vo;

import lombok.Data;

/**
 * 平台总量指标
 */
@Data
public class StatOverviewVO {

    private Long studentCount = 0L;
    private Long enterpriseCount = 0L;
    private Long jobCount = 0L;
    private Long deliveryCount = 0L;
    private Long hireCount = 0L;
    /** 待审核企业数 */
    private Long pendingEnterprise = 0L;
    /** 待审核岗位数 */
    private Long pendingJob = 0L;
}