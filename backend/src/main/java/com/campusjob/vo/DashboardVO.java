package com.campusjob.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 管理仪表盘聚合数据（IF39 扩展接口）
 * 在 IF37 总量指标之外补充待办、分布与排行，供 P17 仪表盘一次取数
 */
@Data
public class DashboardVO {

    /** 注册学生数 */
    private Long studentCount = 0L;
    /** 企业数 */
    private Long enterpriseCount = 0L;
    /** 岗位总数 */
    private Long jobCount = 0L;
    /** 在招岗位数（已过审且在架） */
    private Long openJobCount = 0L;
    /** 累计投递 */
    private Long deliveryCount = 0L;
    /** 今日新增投递 */
    private Long todayDelivery = 0L;
    /** 累计录用 */
    private Long hireCount = 0L;
    /** 评价总数 */
    private Long evaluationCount = 0L;
    /** 平均评分，保留一位小数 */
    private Double avgScore = 0D;
    /** 待审核企业 */
    private Long pendingEnterprise = 0L;
    /** 待审核岗位 */
    private Long pendingJob = 0L;
    /** 待处理投递（状态为待查看） */
    private Long pendingDelivery = 0L;
    /** 被禁用账号 */
    private Long disabledUser = 0L;

    /** 投递状态分布 */
    private List<NameValueVO> deliveryStatus = new ArrayList<>();
    /** 各分类在招岗位数，降序 */
    private List<NameValueVO> categoryJobs = new ArrayList<>();
    /** 企业投递量 TOP5 */
    private List<NameValueVO> topEnterprise = new ArrayList<>();
}