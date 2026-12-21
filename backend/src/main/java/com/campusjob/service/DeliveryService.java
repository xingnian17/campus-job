package com.campusjob.service;

import com.campusjob.common.PageUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campusjob.common.BusinessException;
import com.campusjob.common.Const;
import com.campusjob.common.PageResult;
import com.campusjob.dto.DeliveryHandleDTO;
import com.campusjob.entity.EnterpriseInfo;
import com.campusjob.entity.Evaluation;
import com.campusjob.entity.JobDelivery;
import com.campusjob.entity.JobInfo;
import com.campusjob.entity.StudentInfo;
import com.campusjob.entity.SysUser;
import com.campusjob.mapper.EvaluationMapper;
import com.campusjob.mapper.EnterpriseInfoMapper;
import com.campusjob.mapper.JobDeliveryMapper;
import com.campusjob.mapper.JobInfoMapper;
import com.campusjob.mapper.StudentInfoMapper;
import com.campusjob.mapper.SysUserMapper;
import com.campusjob.vo.DeliveryVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DeliveryService {

    private final JobDeliveryMapper deliveryMapper;
    private final JobInfoMapper jobMapper;
    private final StudentInfoMapper studentMapper;
    private final SysUserMapper userMapper;
    private final EvaluationMapper evaluationMapper;
    private final EnterpriseInfoMapper enterpriseMapper;
    private final StudentService studentService;
    private final EnterpriseService enterpriseService;
    private final MessageService messageService;

    /**
     * F10 投递岗位：校验简历关键字段 + 依赖唯一索引拦截重复投递 + 通知企业
     */
    @Transactional
    public void apply(Long jobId, String applyRemark) {
        StudentInfo student = studentService.currentStudent();
        if (!StringUtils.hasText(student.getSkillTags()) || !StringUtils.hasText(student.getExpectJob())) {
            throw new BusinessException("请先完善简历中的技能标签与意向岗位后再投递");
        }
        JobInfo job = jobMapper.selectById(jobId);
        if (job == null || job.getAuditStatus() != Const.AUDIT_PASS || job.getStatus() != Const.JOB_OPEN) {
            throw new BusinessException("该岗位不存在或已停止招聘");
        }
        Long exist = deliveryMapper.selectCount(new LambdaQueryWrapper<JobDelivery>()
                .eq(JobDelivery::getJobId, jobId)
                .eq(JobDelivery::getStudentId, student.getId()));
        if (exist > 0) {
            throw new BusinessException("您已投递过该岗位，请勿重复投递");
        }

        JobDelivery delivery = new JobDelivery();
        delivery.setJobId(jobId);
        delivery.setStudentId(student.getId());
        delivery.setEntId(job.getEntId());
        delivery.setStatus(Const.DELIVERY_UNREAD);
        delivery.setApplyRemark(applyRemark);
        delivery.setApplyTime(LocalDateTime.now());
        try {
            deliveryMapper.insert(delivery);
        } catch (DuplicateKeyException e) {
            throw new BusinessException("您已投递过该岗位，请勿重复投递");
        }

        EnterpriseInfo ent = enterpriseMapper.selectById(job.getEntId());
        if (ent != null) {
            messageService.send(ent.getUserId(), student.getUserId(), "收到新的岗位投递",
                    student.getRealName() + " 投递了岗位《" + job.getTitle() + "》，请及时处理。", Const.MSG_DELIVERY);
        }
    }

    /**
     * F11 我的投递分页
     */
    public PageResult<DeliveryVO> myPage(long current, long size, Integer status) {
        StudentInfo student = studentService.currentStudent();
        LambdaQueryWrapper<JobDelivery> wrapper = new LambdaQueryWrapper<JobDelivery>()
                .eq(JobDelivery::getStudentId, student.getId())
                .eq(status != null, JobDelivery::getStatus, status)
                .orderByDesc(JobDelivery::getApplyTime);
        Page<JobDelivery> page = deliveryMapper.selectPage(PageUtil.of(current, size), wrapper);
        return PageResult.of(toVOList(page.getRecords()), page.getTotal(), page.getCurrent(), page.getSize());
    }

    /**
     * F17 企业收到的投递分页
     */
    public PageResult<DeliveryVO> receivedPage(long current, long size, Integer status, String keyword) {
        EnterpriseInfo ent = enterpriseService.currentEnterprise();
        LambdaQueryWrapper<JobDelivery> wrapper = new LambdaQueryWrapper<JobDelivery>()
                .eq(JobDelivery::getEntId, ent.getId())
                .eq(status != null, JobDelivery::getStatus, status)
                .orderByDesc(JobDelivery::getApplyTime);
        if (StringUtils.hasText(keyword)) {
            List<Long> jobIds = jobMapper.selectList(new LambdaQueryWrapper<JobInfo>()
                            .like(JobInfo::getTitle, keyword))
                    .stream().map(JobInfo::getId).collect(Collectors.toList());
            List<Long> studentIds = studentMapper.selectList(new LambdaQueryWrapper<StudentInfo>()
                            .like(StudentInfo::getRealName, keyword))
                    .stream().map(StudentInfo::getId).collect(Collectors.toList());
            if (jobIds.isEmpty() && studentIds.isEmpty()) {
                return PageResult.of(new ArrayList<DeliveryVO>(), 0L, PageUtil.normalizeCurrent(current), PageUtil.normalizeSize(size));
            }
            wrapper.and(w -> {
                if (!jobIds.isEmpty()) {
                    w.in(JobDelivery::getJobId, jobIds);
                    if (!studentIds.isEmpty()) {
                        w.or().in(JobDelivery::getStudentId, studentIds);
                    }
                } else {
                    w.in(JobDelivery::getStudentId, studentIds);
                }
            });
        }
        Page<JobDelivery> page = deliveryMapper.selectPage(PageUtil.of(current, size), wrapper);
        return PageResult.of(toVOList(page.getRecords()), page.getTotal(), page.getCurrent(), page.getSize());
    }

    /**
     * F17 投递处理：0/1 可前进到 2 或 3，已处理记录不允许回退
     */
    @Transactional
    public void handle(Long id, DeliveryHandleDTO dto) {
        EnterpriseInfo ent = enterpriseService.currentEnterprise();
        JobDelivery delivery = deliveryMapper.selectById(id);
        if (delivery == null || !delivery.getEntId().equals(ent.getId())) {
            throw new BusinessException("投递记录不存在");
        }
        Integer target = dto.getStatus();
        if (target == null || target < Const.DELIVERY_READ || target > Const.DELIVERY_REJECTED) {
            throw new BusinessException("处理结果取值不正确");
        }
        if (delivery.getStatus() == Const.DELIVERY_HIRED || delivery.getStatus() == Const.DELIVERY_REJECTED) {
            throw new BusinessException("该投递已处理完成，不允许重复处理");
        }
        if (target == Const.DELIVERY_READ) {
            delivery.setStatus(Const.DELIVERY_READ);
            deliveryMapper.updateById(delivery);
            return;
        }

        delivery.setStatus(target);
        delivery.setHandleRemark(dto.getHandleRemark());
        delivery.setHandleTime(LocalDateTime.now());
        deliveryMapper.updateById(delivery);

        StudentInfo student = studentMapper.selectById(delivery.getStudentId());
        JobInfo job = jobMapper.selectById(delivery.getJobId());
        if (student != null && job != null) {
            String result = target == Const.DELIVERY_HIRED ? "已录用" : "未通过";
            messageService.send(student.getUserId(), 0L, "投递结果通知",
                    "您投递的岗位《" + job.getTitle() + "》处理结果为：" + result
                            + (StringUtils.hasText(dto.getHandleRemark()) ? "，企业反馈：" + dto.getHandleRemark() : ""),
                    Const.MSG_DELIVERY);
        }
    }

    public JobDelivery getById(Long id) {
        return deliveryMapper.selectById(id);
    }

    private List<DeliveryVO> toVOList(List<JobDelivery> list) {
        if (list.isEmpty()) {
            return new ArrayList<>();
        }
        List<Long> jobIds = list.stream().map(JobDelivery::getJobId).distinct().collect(Collectors.toList());
        List<Long> studentIds = list.stream().map(JobDelivery::getStudentId).distinct().collect(Collectors.toList());
        List<Long> deliveryIds = list.stream().map(JobDelivery::getId).collect(Collectors.toList());

        Map<Long, JobInfo> jobMap = jobMapper.selectBatchIds(jobIds).stream()
                .collect(Collectors.toMap(JobInfo::getId, Function.identity()));
        Map<Long, StudentInfo> studentMap = studentMapper.selectBatchIds(studentIds).stream()
                .collect(Collectors.toMap(StudentInfo::getId, Function.identity()));
        Map<Long, SysUser> userMap = userMapper.selectBatchIds(
                        studentMap.values().stream().map(StudentInfo::getUserId).collect(Collectors.toList()))
                .stream().collect(Collectors.toMap(SysUser::getId, Function.identity()));
        Map<Long, EnterpriseInfo> entMap = enterpriseMapperSelect(jobMap.values());

        List<Evaluation> evaluations = evaluationMapper.selectList(new LambdaQueryWrapper<Evaluation>()
                .in(Evaluation::getDeliveryId, deliveryIds));
        Map<Long, List<Evaluation>> evalMap = evaluations.stream()
                .collect(Collectors.groupingBy(Evaluation::getDeliveryId));

        return list.stream().map(delivery -> {
            DeliveryVO vo = new DeliveryVO();
            BeanUtils.copyProperties(delivery, vo);
            JobInfo job = jobMap.get(delivery.getJobId());
            if (job != null) {
                vo.setJobTitle(job.getTitle());
                vo.setSalaryText(salaryText(job));
                EnterpriseInfo ent = entMap.get(job.getEntId());
                if (ent != null) {
                    vo.setEntName(ent.getEntName());
                }
            }
            StudentInfo student = studentMap.get(delivery.getStudentId());
            if (student != null) {
                vo.setStudentName(student.getRealName());
                vo.setStudentNo(student.getStudentNo());
                vo.setCollege(student.getCollege());
                vo.setMajor(student.getMajor());
                vo.setGrade(student.getGrade());
                vo.setSkillTags(student.getSkillTags());
                vo.setExpectJob(student.getExpectJob());
                vo.setExpectSalary(student.getExpectSalary());
                vo.setResume(student.getResume());
                SysUser user = userMap.get(student.getUserId());
                if (user != null) {
                    vo.setPhone(user.getPhone());
                    vo.setStudentAvatar(user.getAvatar());
                }
            }
            List<Evaluation> evals = evalMap.getOrDefault(delivery.getId(), new ArrayList<>());
            vo.setStudentEvaluated(evals.stream()
                    .anyMatch(e -> e.getDirection() == Const.DIRECTION_STUDENT_TO_ENT));
            vo.setEntEvaluated(evals.stream()
                    .anyMatch(e -> e.getDirection() == Const.DIRECTION_ENT_TO_STUDENT));
            return vo;
        }).collect(Collectors.toList());
    }

    private Map<Long, EnterpriseInfo> enterpriseMapperSelect(java.util.Collection<JobInfo> jobs) {
        List<Long> entIds = jobs.stream().map(JobInfo::getEntId).distinct().collect(Collectors.toList());
        if (entIds.isEmpty()) {
            return java.util.Collections.emptyMap();
        }
        return enterpriseMapper.selectBatchIds(entIds).stream()
                .collect(Collectors.toMap(EnterpriseInfo::getId, Function.identity()));
    }

    public static String salaryText(JobInfo job) {
        if (job.getSalary() == null) {
            return "";
        }
        String unit = switch (job.getSalaryUnit() == null ? 2 : job.getSalaryUnit()) {
            case 1 -> "元/小时";
            case 3 -> "元/月";
            default -> "元/天";
        };
        return job.getSalary().stripTrailingZeros().toPlainString() + " " + unit;
    }
}