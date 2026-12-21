package com.campusjob.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campusjob.common.Const;
import com.campusjob.common.UserContext;
import com.campusjob.entity.EnterpriseInfo;
import com.campusjob.entity.JobInfo;
import com.campusjob.entity.StudentInfo;
import com.campusjob.mapper.EnterpriseInfoMapper;
import com.campusjob.mapper.JobInfoMapper;
import com.campusjob.mapper.StudentInfoMapper;
import com.campusjob.vo.JobVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * M08 岗位标签相似度推荐
 * Score = 0.7 × St（杰卡德系数） + 0.2 × Si（意向匹配） + 0.1 × Ss（薪酬匹配）
 */
@Service
@RequiredArgsConstructor
public class RecommendService {

    private static final double W_TAG = 0.7;
    private static final double W_EXPECT = 0.2;
    private static final double W_SALARY = 0.1;

    private final JobInfoMapper jobMapper;
    private final StudentInfoMapper studentMapper;
    private final EnterpriseInfoMapper enterpriseMapper;

    public List<JobVO> recommend(Integer limitParam) {
        int limit = limitParam == null ? 8 : Math.max(1, Math.min(limitParam, 20));

        StudentInfo student = studentMapper.selectOne(new LambdaQueryWrapper<StudentInfo>()
                .eq(StudentInfo::getUserId, UserContext.getUserId()));

        List<JobInfo> jobs = jobMapper.selectList(new LambdaQueryWrapper<JobInfo>()
                .eq(JobInfo::getAuditStatus, Const.AUDIT_PASS)
                .eq(JobInfo::getStatus, Const.JOB_OPEN)
                .select(JobInfo::getId, JobInfo::getEntId, JobInfo::getTitle, JobInfo::getCategory,
                        JobInfo::getTag, JobInfo::getSalary, JobInfo::getSalaryUnit, JobInfo::getWorkPlace,
                        JobInfo::getWorkTime, JobInfo::getHeadCount, JobInfo::getCreateTime));

        Map<Long, EnterpriseInfo> entMap = enterpriseMapper.selectList(null).stream()
                .collect(Collectors.toMap(EnterpriseInfo::getId, Function.identity()));

        List<JobVO> result = new ArrayList<>();
        if (student == null) {
            // 冷启动：未建档，按发布时间倒序兜底
            jobs.sort(Comparator.comparing(JobInfo::getCreateTime).reversed());
            jobs.stream().limit(limit).forEach(job -> result.add(toVO(job, entMap, 0D, new ArrayList<>())));
            return result;
        }

        Set<String> studentTags = splitTags(student.getSkillTags());
        BigDecimal expectSalary = student.getExpectSalary();
        String expectJob = student.getExpectJob() == null ? "" : student.getExpectJob().replace(" ", "");

        for (JobInfo job : jobs) {
            Set<String> jobTags = splitTags(job.getTag());

            // 1. 标签相似度：杰卡德系数
            double st = 0D;
            List<String> matched = new ArrayList<>();
            if (!studentTags.isEmpty() && !jobTags.isEmpty()) {
                Set<String> inter = new HashSet<>(studentTags);
                inter.retainAll(jobTags);
                Set<String> union = new HashSet<>(studentTags);
                union.addAll(jobTags);
                st = union.isEmpty() ? 0D : (double) inter.size() / union.size();
                matched = new ArrayList<>(new LinkedHashSet<>(jobTags));
                matched.retainAll(studentTags);
            }

            // 2. 意向匹配度：意向岗位作为子串出现在标题或类别中
            double si = 0D;
            if (!expectJob.isEmpty()) {
                String title = job.getTitle() == null ? "" : job.getTitle().replace(" ", "");
                String category = job.getCategory() == null ? "" : job.getCategory().replace(" ", "");
                if (title.contains(expectJob) || category.contains(expectJob)) {
                    si = 1D;
                }
            }

            // 3. 薪酬匹配度：期望日薪与岗位折算日薪的接近程度
            double ss;
            if (expectSalary == null || expectSalary.signum() <= 0) {
                ss = 0.5D;
            } else {
                double expect = expectSalary.doubleValue();
                double daily = dailySalary(job);
                ss = 1 - Math.min(Math.abs(expect - daily) / expect, 1D);
            }

            double score = W_TAG * st + W_EXPECT * si + W_SALARY * ss;
            score = BigDecimal.valueOf(score).setScale(4, RoundingMode.HALF_UP).doubleValue();
            result.add(toVO(job, entMap, score, matched));
        }

        result.sort(Comparator.comparing(JobVO::getMatchScore).reversed()
                .thenComparing(JobVO::getCreateTime, Comparator.nullsLast(Comparator.reverseOrder())));

        if (result.size() > limit) {
            return new ArrayList<>(result.subList(0, limit));
        }
        return result;
    }

    /**
     * 岗位日薪折算：元/小时 ×6，元/天 不变，元/月 ÷22
     */
    private double dailySalary(JobInfo job) {
        if (job.getSalary() == null) {
            return 0D;
        }
        double salary = job.getSalary().doubleValue();
        int unit = job.getSalaryUnit() == null ? 2 : job.getSalaryUnit();
        return switch (unit) {
            case 1 -> salary * 6;
            case 3 -> salary / 22;
            default -> salary;
        };
    }

    private Set<String> splitTags(String tags) {
        Set<String> set = new LinkedHashSet<>();
        if (tags == null || tags.isBlank()) {
            return set;
        }
        for (String tag : tags.split(",")) {
            String trimmed = tag.trim().toLowerCase();
            if (!trimmed.isEmpty()) {
                set.add(trimmed);
            }
        }
        return set;
    }

    private JobVO toVO(JobInfo job, Map<Long, EnterpriseInfo> entMap, Double score, List<String> matchTags) {
        JobVO vo = new JobVO();
        BeanUtils.copyProperties(job, vo);
        EnterpriseInfo ent = entMap.get(job.getEntId());
        if (ent != null) {
            vo.setEntName(ent.getEntName());
            vo.setEntIntro(ent.getIntro());
            vo.setEntAddress(ent.getAddress());
        }
        vo.setMatchScore(score);
        vo.setMatchTags(matchTags);
        return vo;
    }
}