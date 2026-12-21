package com.campusjob.service;

import com.campusjob.common.PageUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campusjob.common.BusinessException;
import com.campusjob.common.Const;
import com.campusjob.common.PageResult;
import com.campusjob.common.UserContext;
import com.campusjob.dto.EvaluationDTO;
import com.campusjob.entity.EnterpriseInfo;
import com.campusjob.entity.Evaluation;
import com.campusjob.entity.JobDelivery;
import com.campusjob.entity.JobInfo;
import com.campusjob.entity.StudentInfo;
import com.campusjob.entity.SysUser;
import com.campusjob.mapper.EnterpriseInfoMapper;
import com.campusjob.mapper.EvaluationMapper;
import com.campusjob.mapper.JobDeliveryMapper;
import com.campusjob.mapper.JobInfoMapper;
import com.campusjob.mapper.StudentInfoMapper;
import com.campusjob.mapper.SysUserMapper;
import com.campusjob.vo.EvaluationVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EvaluationService {

    private final EvaluationMapper evaluationMapper;
    private final JobDeliveryMapper deliveryMapper;
    private final JobInfoMapper jobMapper;
    private final StudentInfoMapper studentMapper;
    private final EnterpriseInfoMapper enterpriseMapper;
    private final SysUserMapper userMapper;

    /**
     * F12 / F18 提交评价：仅已录用记录可评，一单一次
     */
    @Transactional
    public void create(EvaluationDTO dto) {
        Integer role = UserContext.getRole();
        Long userId = UserContext.getUserId();
        JobDelivery delivery = deliveryMapper.selectById(dto.getDeliveryId());
        if (delivery == null) {
            throw new BusinessException("投递记录不存在");
        }
        if (delivery.getStatus() != Const.DELIVERY_HIRED) {
            throw new BusinessException("只有已录用的投递记录才能评价");
        }

        Evaluation evaluation = new Evaluation();
        evaluation.setDeliveryId(delivery.getId());
        evaluation.setFromUserId(userId);
        evaluation.setScore(dto.getScore());
        evaluation.setContent(dto.getContent());

        if (role == Const.ROLE_STUDENT) {
            StudentInfo student = studentMapper.selectOne(new LambdaQueryWrapper<StudentInfo>()
                    .eq(StudentInfo::getUserId, userId));
            if (student == null || !student.getId().equals(delivery.getStudentId())) {
                throw new BusinessException("只能评价自己的投递记录");
            }
            EnterpriseInfo ent = enterpriseMapper.selectById(delivery.getEntId());
            if (ent == null) {
                throw new BusinessException("企业信息不存在");
            }
            evaluation.setDirection(Const.DIRECTION_STUDENT_TO_ENT);
            evaluation.setToUserId(ent.getUserId());
        } else {
            EnterpriseInfo ent = enterpriseMapper.selectOne(new LambdaQueryWrapper<EnterpriseInfo>()
                    .eq(EnterpriseInfo::getUserId, userId));
            if (ent == null || !ent.getId().equals(delivery.getEntId())) {
                throw new BusinessException("只能评价自己企业的投递记录");
            }
            StudentInfo student = studentMapper.selectById(delivery.getStudentId());
            if (student == null) {
                throw new BusinessException("学生信息不存在");
            }
            evaluation.setDirection(Const.DIRECTION_ENT_TO_STUDENT);
            evaluation.setToUserId(student.getUserId());
        }

        Long exist = evaluationMapper.selectCount(new LambdaQueryWrapper<Evaluation>()
                .eq(Evaluation::getDeliveryId, delivery.getId())
                .eq(Evaluation::getDirection, evaluation.getDirection()));
        if (exist > 0) {
            throw new BusinessException("该方向已评价过，同一单投递每个方向只能评价一次");
        }
        try {
            evaluationMapper.insert(evaluation);
        } catch (DuplicateKeyException e) {
            throw new BusinessException("该方向已评价过，同一单投递每个方向只能评价一次");
        }
    }

    /**
     * F25 评价分页：管理员按被评价人查询，普通用户查看与自己相关的评价
     */
    public PageResult<EvaluationVO> page(long current, long size, Long toUserId, Integer direction) {
        LambdaQueryWrapper<Evaluation> wrapper = new LambdaQueryWrapper<Evaluation>()
                .eq(toUserId != null, Evaluation::getToUserId, toUserId)
                .eq(direction != null, Evaluation::getDirection, direction);
        if (UserContext.getRole() != Const.ROLE_ADMIN) {
            Long userId = UserContext.getUserId();
            wrapper.and(w -> w.eq(Evaluation::getToUserId, userId).or().eq(Evaluation::getFromUserId, userId));
        }
        wrapper.orderByDesc(Evaluation::getCreateTime);

        Page<Evaluation> page = evaluationMapper.selectPage(PageUtil.of(current, size), wrapper);
        return PageResult.of(toVOList(page.getRecords()), page.getTotal(), page.getCurrent(), page.getSize());
    }

    private List<EvaluationVO> toVOList(List<Evaluation> list) {
        if (list.isEmpty()) {
            return new ArrayList<>();
        }
        List<Long> userIds = list.stream()
                .flatMap(e -> java.util.stream.Stream.of(e.getFromUserId(), e.getToUserId()))
                .distinct().collect(Collectors.toList());
        Map<Long, SysUser> userMap = userMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(SysUser::getId, Function.identity()));

        List<Long> deliveryIds = list.stream().map(Evaluation::getDeliveryId).collect(Collectors.toList());
        Map<Long, JobDelivery> deliveryMap = deliveryMapper.selectBatchIds(deliveryIds).stream()
                .collect(Collectors.toMap(JobDelivery::getId, Function.identity()));
        List<Long> jobIds = deliveryMap.values().stream().map(JobDelivery::getJobId).distinct()
                .collect(Collectors.toList());
        Map<Long, JobInfo> jobMap = jobIds.isEmpty() ? Map.of()
                : jobMapper.selectBatchIds(jobIds).stream()
                .collect(Collectors.toMap(JobInfo::getId, Function.identity()));

        return list.stream().map(e -> {
            EvaluationVO vo = new EvaluationVO();
            BeanUtils.copyProperties(e, vo);
            vo.setFromName(nameOf(e.getFromUserId(), userMap));
            vo.setToName(nameOf(e.getToUserId(), userMap));
            JobDelivery delivery = deliveryMap.get(e.getDeliveryId());
            if (delivery != null) {
                JobInfo job = jobMap.get(delivery.getJobId());
                if (job != null) {
                    vo.setJobTitle(job.getTitle());
                }
            }
            return vo;
        }).collect(Collectors.toList());
    }

    private String nameOf(Long userId, Map<Long, SysUser> userMap) {
        SysUser user = userMap.get(userId);
        return user == null ? "未知用户" : user.getUsername();
    }
}