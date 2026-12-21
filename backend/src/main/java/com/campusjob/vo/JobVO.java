package com.campusjob.vo;

import com.campusjob.entity.JobInfo;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.List;

/**
 * 岗位展示对象：岗位字段 + 企业名称 + 推荐匹配信息
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class JobVO extends JobInfo {

    private String entName;
    private String entIntro;
    private String entAddress;
    private Double matchScore;
    private List<String> matchTags = new ArrayList<>();
}