package com.campusjob.service;

import com.campusjob.common.PageUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campusjob.common.BusinessException;
import com.campusjob.common.Const;
import com.campusjob.common.PageResult;
import com.campusjob.common.UserContext;
import com.campusjob.entity.EnterpriseInfo;
import com.campusjob.entity.JobInfo;
import com.campusjob.mapper.EnterpriseInfoMapper;
import com.campusjob.mapper.JobInfoMapper;
import com.campusjob.vo.JobVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class JobService {

    private final JobInfoMapper jobMapper;
    private final EnterpriseInfoMapper enterpriseMapper;
    private final EnterpriseService enterpriseService;

    /**
     * F07 岗位浏览：仅返回审核通过且招聘中的岗位，支持关键字、类别、薪酬排序
     */
    public PageResult<JobVO> page(long current, long size, String keyword, String category, String salarySort) {
        List<Long> passedEntIds = passedEnterpriseIds();
        if (passedEntIds.isEmpty()) {
            return PageResult.of(new ArrayList<JobVO>(), 0L, PageUtil.normalizeCurrent(current), PageUtil.normalizeSize(size));
        }
        LambdaQueryWrapper<JobInfo> wrapper = new LambdaQueryWrapper<JobInfo>()
                .in(JobInfo::getEntId, passedEntIds)
                .eq(JobInfo::getAuditStatus, Const.AUDIT_PASS)
                .eq(JobInfo::getStatus, Const.JOB_OPEN)
                .eq(StringUtils.hasText(category), JobInfo::getCategory, category)
                .and(StringUtils.hasText(keyword), w -> w
                        .like(JobInfo::getTitle, keyword)
                        .or().like(JobInfo::getCategory, keyword)
                        .or().like(JobInfo::getTag, keyword)
                        .or().like(JobInfo::getWorkPlace, keyword));
        if ("asc".equalsIgnoreCase(salarySort)) {
            wrapper.orderByAsc(JobInfo::getSalary);
        } else if ("desc".equalsIgnoreCase(salarySort)) {
            wrapper.orderByDesc(JobInfo::getSalary);
        } else {
            wrapper.orderByDesc(JobInfo::getCreateTime);
        }
        Page<JobInfo> page = jobMapper.selectPage(PageUtil.of(current, size), wrapper);
        return PageResult.of(toVOList(page.getRecords()), page.getTotal(), page.getCurrent(), page.getSize());
    }

    /**
     * F08 岗位详情：岗位 + 企业信息
     */
    public JobVO detail(Long id) {
        JobInfo job = jobMapper.selectById(id);
        if (job == null) {
            throw new BusinessException("岗位不存在或已被删除");
        }
        if (job.getAuditStatus() != Const.AUDIT_PASS || job.getStatus() != Const.JOB_OPEN) {
            throw new BusinessException("该岗位已下架或尚未通过审核");
        }
        EnterpriseInfo ent = enterpriseMapper.selectById(job.getEntId());
        if (ent == null || ent.getAuditStatus() != Const.AUDIT_PASS) {
            throw new BusinessException("该岗位所属企业的资质未通过审核，暂不可查看或投递");
        }
        return toVOJob(job);
    }

    /**
     * 资质已通过审核的企业 id 列表：企业资料重新提交后回到待审核，其岗位需同步对学生隐藏
     */
    private List<Long> passedEnterpriseIds() {
        return enterpriseMapper.selectList(new LambdaQueryWrapper<EnterpriseInfo>()
                        .eq(EnterpriseInfo::getAuditStatus, Const.AUDIT_PASS))
                .stream().map(EnterpriseInfo::getId).collect(Collectors.toList());
    }

    /**
     * F15 岗位发布：提交后进入待审核
     */
    public Long create(JobInfo form) {
        EnterpriseInfo ent = enterpriseService.currentEnterprise();
        validate(form);
        JobInfo job = new JobInfo();
        copyForm(form, job);
        job.setEntId(ent.getId());
        job.setAuditStatus(Const.AUDIT_PENDING);
        job.setAuditRemark(null);
        job.setStatus(Const.JOB_OPEN);
        jobMapper.insert(job);
        return job.getId();
    }

    /**
     * F16 岗位编辑：编辑后重新进入待审核
     */
    public void update(Long id, JobInfo form) {
        JobInfo job = ownJob(id);
        validate(form);
        copyForm(form, job);
        job.setAuditStatus(Const.AUDIT_PENDING);
        job.setAuditRemark(null);
        jobMapper.updateById(job);
    }

    /**
     * F16 上架或关闭岗位
     */
    public void updateStatus(Long id, Integer status) {
        if (status == null || (status != Const.JOB_OPEN && status != Const.JOB_CLOSED)) {
            throw new BusinessException("岗位状态取值不正确");
        }
        JobInfo job = ownJob(id);
        job.setStatus(status);
        jobMapper.updateById(job);
    }

    /**
     * F17 我的岗位分页
     */
    public PageResult<JobVO> enterprisePage(long current, long size, String keyword, Integer auditStatus) {
        EnterpriseInfo ent = enterpriseService.currentEnterprise();
        LambdaQueryWrapper<JobInfo> wrapper = new LambdaQueryWrapper<JobInfo>()
                .eq(JobInfo::getEntId, ent.getId())
                .like(StringUtils.hasText(keyword), JobInfo::getTitle, keyword)
                .eq(auditStatus != null, JobInfo::getAuditStatus, auditStatus)
                .orderByDesc(JobInfo::getCreateTime);
        Page<JobInfo> page = jobMapper.selectPage(PageUtil.of(current, size), wrapper);
        return PageResult.of(toVOList(page.getRecords()), page.getTotal(), page.getCurrent(), page.getSize());
    }

    /**
     * 企业工作台所需：在招岗位数与待处理投递数由调用方补充
     */
    public Long countOpenJobs(Long entId) {
        return jobMapper.selectCount(new LambdaQueryWrapper<JobInfo>()
                .eq(JobInfo::getEntId, entId)
                .eq(JobInfo::getStatus, Const.JOB_OPEN));
    }

    public JobInfo getById(Long id) {
        return jobMapper.selectById(id);
    }

    private JobInfo ownJob(Long id) {
        JobInfo job = jobMapper.selectById(id);
        if (job == null) {
            throw new BusinessException("岗位不存在");
        }
        EnterpriseInfo ent = enterpriseService.currentEnterprise();
        if (!job.getEntId().equals(ent.getId())) {
            throw new BusinessException("只能操作自己发布的岗位");
        }
        return job;
    }

    private void validate(JobInfo form) {
        if (!StringUtils.hasText(form.getTitle())) {
            throw new BusinessException("请填写岗位名称");
        }
        if (form.getSalary() == null || form.getSalary().signum() <= 0) {
            throw new BusinessException("请填写正确的薪酬数值");
        }
        if (form.getSalaryUnit() == null || form.getSalaryUnit() < 1 || form.getSalaryUnit() > 3) {
            throw new BusinessException("请选择薪酬单位");
        }
    }

    private void copyForm(JobInfo form, JobInfo job) {
        job.setTitle(form.getTitle());
        job.setCategory(form.getCategory());
        job.setSalary(form.getSalary());
        job.setSalaryUnit(form.getSalaryUnit());
        job.setWorkPlace(form.getWorkPlace());
        job.setWorkTime(form.getWorkTime());
        job.setHeadCount(form.getHeadCount() == null ? 1 : form.getHeadCount());
        job.setTag(form.getTag());
        job.setDescription(form.getDescription());
        job.setRequireText(form.getRequireText());
    }

    /** 岗位实体转 VO，补齐企业名称等信息，供企业端与管理端复用 */
    public List<JobVO> toVOList(List<JobInfo> jobs) {
        if (jobs.isEmpty()) {
            return new ArrayList<>();
        }
        List<Long> entIds = jobs.stream().map(JobInfo::getEntId).distinct().collect(Collectors.toList());
        Map<Long, EnterpriseInfo> entMap = enterpriseMapper.selectBatchIds(entIds).stream()
                .collect(Collectors.toMap(EnterpriseInfo::getId, Function.identity()));
        return jobs.stream().map(job -> {
            JobVO vo = new JobVO();
            BeanUtils.copyProperties(job, vo);
            EnterpriseInfo ent = entMap.get(job.getEntId());
            if (ent != null) {
                vo.setEntName(ent.getEntName());
                vo.setEntIntro(ent.getIntro());
                vo.setEntAddress(ent.getAddress());
            }
            return vo;
        }).collect(Collectors.toList());
    }

    public JobVO toVOJob(JobInfo job) {
        JobVO vo = new JobVO();
        BeanUtils.copyProperties(job, vo);
        EnterpriseInfo ent = enterpriseMapper.selectById(job.getEntId());
        if (ent != null) {
            vo.setEntName(ent.getEntName());
            vo.setEntIntro(ent.getIntro());
            vo.setEntAddress(ent.getAddress());
        }
        return vo;
    }

    /**
     * 直接按岗位 id 取企业 id，供投递流程使用
     */
    public Long entIdOfJob(Long jobId) {
        JobInfo job = jobMapper.selectById(jobId);
        return job == null ? null : job.getEntId();
    }

    public boolean currentUserIsEntOwnerOf(Long jobId) {
        JobInfo job = jobMapper.selectById(jobId);
        if (job == null) {
            return false;
        }
        EnterpriseInfo ent = enterpriseMapper.selectOne(new LambdaQueryWrapper<EnterpriseInfo>()
                .eq(EnterpriseInfo::getUserId, UserContext.getUserId()));
        return ent != null && ent.getId().equals(job.getEntId());
    }
}