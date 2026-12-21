package com.campusjob.vo;

import com.campusjob.entity.JobDelivery;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 投递展示对象：投递字段 + 岗位/企业/学生信息 + 评价状态
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class DeliveryVO extends JobDelivery {

    private String jobTitle;
    private String salaryText;
    private String entName;
    private String studentName;
    private String studentNo;
    private String college;
    private String major;
    private String grade;
    private String skillTags;
    private String expectJob;
    private BigDecimal expectSalary;
    private String resume;
    private String phone;
    private String studentAvatar;
    /** 学生是否已评价企业 */
    private Boolean studentEvaluated;
    /** 企业是否已评价学生 */
    private Boolean entEvaluated;
}