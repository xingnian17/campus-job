package com.campusjob.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 近 7 日趋势：日期与各项累计值
 */
@Data
public class TrendVO {

    private List<String> dates = new ArrayList<>();
    private List<Integer> studentCount = new ArrayList<>();
    private List<Integer> enterpriseCount = new ArrayList<>();
    private List<Integer> jobCount = new ArrayList<>();
    private List<Integer> deliveryCount = new ArrayList<>();
    private List<Integer> hireCount = new ArrayList<>();
}