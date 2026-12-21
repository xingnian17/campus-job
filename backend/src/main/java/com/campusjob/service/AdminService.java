package com.campusjob.service;

import com.campusjob.common.PageUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campusjob.common.BusinessException;
import com.campusjob.common.Const;
import com.campusjob.common.PageResult;
import com.campusjob.dto.AuditDTO;
import com.campusjob.entity.EnterpriseInfo;
import com.campusjob.entity.JobInfo;
import com.campusjob.entity.SysUser;
import com.campusjob.mapper.EnterpriseInfoMapper;
import com.campusjob.mapper.JobInfoMapper;
import com.campusjob.mapper.SysUserMapper;
import com.campusjob.vo.JobVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final EnterpriseInfoMapper enterpriseMapper;
    private final JobInfoMapper jobMapper;
    private final SysUserMapper userMapper;
    private final MessageService messageService;
    private final JobService jobService;

    public PageResult<EnterpriseInfo> enterprisePage(long current, long size, String keyword, Integer auditStatus) {
        LambdaQueryWrapper<EnterpriseInfo> wrapper = new LambdaQueryWrapper<EnterpriseInfo>()
                .like(StringUtils.hasText(keyword), EnterpriseInfo::getEntName, keyword)
                .eq(auditStatus != null, EnterpriseInfo::getAuditStatus, auditStatus)
                .orderByAsc(EnterpriseInfo::getAuditStatus)
                .orderByDesc(EnterpriseInfo::getCreateTime);
        Page<EnterpriseInfo> page = enterpriseMapper.selectPage(PageUtil.of(current, size), wrapper);
        return PageResult.of(page.getRecords(), page.getTotal(), page.getCurrent(), page.getSize());
    }

    /**
     * F20 企业审核：通过或驳回，驳回须填写意见，并写入审核消息
     */
    @Transactional
    public void auditEnterprise(Long id, AuditDTO dto) {
        EnterpriseInfo ent = enterpriseMapper.selectById(id);
        if (ent == null) {
            throw new BusinessException("企业不存在");
        }
        if (dto.getAuditStatus() != Const.AUDIT_PASS && dto.getAuditStatus() != Const.AUDIT_REJECT) {
            throw new BusinessException("审核结果只能是通过或驳回");
        }
        if (dto.getAuditStatus() == Const.AUDIT_REJECT && !StringUtils.hasText(dto.getAuditRemark())) {
            throw new BusinessException("驳回时必须填写审核意见");
        }
        ent.setAuditStatus(dto.getAuditStatus());
        ent.setAuditRemark(dto.getAuditRemark());
        ent.setAuditTime(LocalDateTime.now());
        enterpriseMapper.updateById(ent);

        String result = dto.getAuditStatus() == Const.AUDIT_PASS ? "已通过" : "已驳回";
        messageService.send(ent.getUserId(), 0L, "企业资质审核结果",
                "您的企业资质审核" + result
                        + (StringUtils.hasText(dto.getAuditRemark()) ? "，审核意见：" + dto.getAuditRemark() : ""),
                Const.MSG_AUDIT);
    }

    public PageResult<JobVO> jobPage(long current, long size, String keyword, Integer auditStatus) {
        LambdaQueryWrapper<JobInfo> wrapper = new LambdaQueryWrapper<JobInfo>()
                .like(StringUtils.hasText(keyword), JobInfo::getTitle, keyword)
                .eq(auditStatus != null, JobInfo::getAuditStatus, auditStatus)
                .orderByAsc(JobInfo::getAuditStatus)
                .orderByDesc(JobInfo::getCreateTime);
        Page<JobInfo> page = jobMapper.selectPage(PageUtil.of(current, size), wrapper);
        return PageResult.of(jobService.toVOList(page.getRecords()), page.getTotal(), page.getCurrent(), page.getSize());
    }

    /**
     * F21 岗位审核：通过后学生端可见，驳回须填写原因，并写入审核消息
     */
    @Transactional
    public void auditJob(Long id, AuditDTO dto) {
        JobInfo job = jobMapper.selectById(id);
        if (job == null) {
            throw new BusinessException("岗位不存在");
        }
        if (dto.getAuditStatus() != Const.AUDIT_PASS && dto.getAuditStatus() != Const.AUDIT_REJECT) {
            throw new BusinessException("审核结果只能是通过或驳回");
        }
        if (dto.getAuditStatus() == Const.AUDIT_REJECT && !StringUtils.hasText(dto.getAuditRemark())) {
            throw new BusinessException("驳回时必须填写审核意见");
        }
        EnterpriseInfo ent = enterpriseMapper.selectById(job.getEntId());
        if (ent == null) {
            throw new BusinessException("岗位所属企业不存在，无法审核");
        }
        if (dto.getAuditStatus() == Const.AUDIT_PASS && ent.getAuditStatus() != Const.AUDIT_PASS) {
            throw new BusinessException("该企业资质尚未通过审核，请先完成企业审核再通过岗位");
        }
        job.setAuditStatus(dto.getAuditStatus());
        job.setAuditRemark(dto.getAuditRemark());
        jobMapper.updateById(job);

        String result = dto.getAuditStatus() == Const.AUDIT_PASS ? "已通过审核并上架" : "未通过审核";
        messageService.send(ent.getUserId(), 0L, "岗位审核结果",
                "您发布的岗位《" + job.getTitle() + "》" + result
                        + (StringUtils.hasText(dto.getAuditRemark()) ? "，审核意见：" + dto.getAuditRemark() : ""),
                Const.MSG_AUDIT);
    }

    public PageResult<SysUser> userPage(long current, long size, Integer role, String keyword, Integer status) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<SysUser>()
                .eq(role != null, SysUser::getRole, role)
                .eq(status != null, SysUser::getStatus, status)
                .and(StringUtils.hasText(keyword), w -> w
                        .like(SysUser::getUsername, keyword)
                        .or().like(SysUser::getPhone, keyword))
                .orderByDesc(SysUser::getCreateTime);
        Page<SysUser> page = userMapper.selectPage(PageUtil.of(current, size), wrapper);
        page.getRecords().forEach(u -> u.setPassword(null));
        return PageResult.of(page.getRecords(), page.getTotal(), page.getCurrent(), page.getSize());
    }

    /**
     * F22 启用或禁用账号
     */
    public void updateUserStatus(Long id, Integer status) {
        if (status == null || (status != Const.USER_NORMAL && status != Const.USER_DISABLED)) {
            throw new BusinessException("账号状态取值不正确");
        }
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (user.getRole() == Const.ROLE_ADMIN) {
            throw new BusinessException("管理员账号不允许被禁用");
        }
        user.setStatus(status);
        userMapper.updateById(user);
    }
}