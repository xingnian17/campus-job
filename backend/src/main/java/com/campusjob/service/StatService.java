package com.campusjob.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.campusjob.common.Const;
import com.campusjob.entity.EnterpriseInfo;
import com.campusjob.entity.Evaluation;
import com.campusjob.entity.JobDelivery;
import com.campusjob.entity.JobInfo;
import com.campusjob.entity.StatData;
import com.campusjob.entity.SysUser;
import com.campusjob.mapper.EnterpriseInfoMapper;
import com.campusjob.mapper.EvaluationMapper;
import com.campusjob.mapper.JobDeliveryMapper;
import com.campusjob.mapper.JobInfoMapper;
import com.campusjob.mapper.StatDataMapper;
import com.campusjob.mapper.SysUserMapper;
import com.campusjob.vo.DashboardVO;
import com.campusjob.vo.NameValueVO;
import com.campusjob.vo.StatOverviewVO;
import com.campusjob.vo.TrendVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StatService {

    private final SysUserMapper userMapper;
    private final EnterpriseInfoMapper enterpriseMapper;
    private final JobInfoMapper jobMapper;
    private final JobDeliveryMapper deliveryMapper;
    private final StatDataMapper statDataMapper;
    private final EvaluationMapper evaluationMapper;

    /**
     * IF39 仪表盘聚合：总量指标 + 待办 + 分布 + 排行，一次取数供 P17 展示
     */
    public DashboardVO dashboard() {
        DashboardVO vo = new DashboardVO();

        vo.setStudentCount(userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getRole, Const.ROLE_STUDENT)));
        vo.setEnterpriseCount(userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getRole, Const.ROLE_ENTERPRISE)));
        vo.setJobCount(jobMapper.selectCount(null));
        vo.setOpenJobCount(jobMapper.selectCount(new LambdaQueryWrapper<JobInfo>()
                .eq(JobInfo::getAuditStatus, Const.AUDIT_PASS)
                .eq(JobInfo::getStatus, Const.JOB_OPEN)));
        vo.setDeliveryCount(deliveryMapper.selectCount(null));
        vo.setTodayDelivery(deliveryMapper.selectCount(new LambdaQueryWrapper<JobDelivery>()
                .ge(JobDelivery::getApplyTime, LocalDate.now().atStartOfDay())));
        vo.setHireCount(deliveryMapper.selectCount(new LambdaQueryWrapper<JobDelivery>()
                .eq(JobDelivery::getStatus, Const.DELIVERY_HIRED)));
        vo.setEvaluationCount(evaluationMapper.selectCount(null));

        vo.setPendingEnterprise(enterpriseMapper.selectCount(new LambdaQueryWrapper<EnterpriseInfo>()
                .eq(EnterpriseInfo::getAuditStatus, Const.AUDIT_PENDING)));
        vo.setPendingJob(jobMapper.selectCount(new LambdaQueryWrapper<JobInfo>()
                .eq(JobInfo::getAuditStatus, Const.AUDIT_PENDING)));
        vo.setPendingDelivery(deliveryMapper.selectCount(new LambdaQueryWrapper<JobDelivery>()
                .eq(JobDelivery::getStatus, Const.DELIVERY_UNREAD)));
        vo.setDisabledUser(userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getStatus, Const.USER_DISABLED)));

        vo.setAvgScore(avgScore());

        List<NameValueVO> status = new ArrayList<>();
        status.add(new NameValueVO("待查看", deliveryMapper.selectCount(new LambdaQueryWrapper<JobDelivery>()
                .eq(JobDelivery::getStatus, Const.DELIVERY_UNREAD))));
        status.add(new NameValueVO("已查看", deliveryMapper.selectCount(new LambdaQueryWrapper<JobDelivery>()
                .eq(JobDelivery::getStatus, Const.DELIVERY_READ))));
        status.add(new NameValueVO("已录用", deliveryMapper.selectCount(new LambdaQueryWrapper<JobDelivery>()
                .eq(JobDelivery::getStatus, Const.DELIVERY_HIRED))));
        status.add(new NameValueVO("已拒绝", deliveryMapper.selectCount(new LambdaQueryWrapper<JobDelivery>()
                .eq(JobDelivery::getStatus, Const.DELIVERY_REJECTED))));
        vo.setDeliveryStatus(status);

        vo.setCategoryJobs(categoryJobs());
        vo.setTopEnterprise(topEnterprise());
        return vo;
    }

    private Double avgScore() {
        List<Map<String, Object>> maps = evaluationMapper.selectMaps(new QueryWrapper<Evaluation>()
                .select("IFNULL(AVG(score),0) AS avg_score"));
        if (maps.isEmpty() || maps.get(0) == null || maps.get(0).get("avg_score") == null) {
            return 0D;
        }
        BigDecimal value = new BigDecimal(maps.get(0).get("avg_score").toString());
        return value.setScale(1, RoundingMode.HALF_UP).doubleValue();
    }

    private List<NameValueVO> categoryJobs() {
        List<Map<String, Object>> maps = jobMapper.selectMaps(new QueryWrapper<JobInfo>()
                .select("IFNULL(category,'其他') AS name", "COUNT(*) AS value")
                .eq("audit_status", Const.AUDIT_PASS)
                .eq("status", Const.JOB_OPEN)
                .groupBy("category")
                .orderByDesc("value"));
        List<NameValueVO> list = new ArrayList<>();
        for (Map<String, Object> row : maps) {
            list.add(new NameValueVO(String.valueOf(row.get("name")), toLong(row.get("value"))));
        }
        return list;
    }

    private List<NameValueVO> topEnterprise() {
        List<Map<String, Object>> maps = deliveryMapper.selectMaps(new QueryWrapper<JobDelivery>()
                .select("ent_id AS ent_id", "COUNT(*) AS value")
                .groupBy("ent_id")
                .orderByDesc("value")
                .last("limit 5"));
        List<NameValueVO> list = new ArrayList<>();
        if (maps.isEmpty()) {
            return list;
        }
        List<Long> entIds = maps.stream()
                .map(row -> toLong(row.get("ent_id")))
                .collect(Collectors.toList());
        Map<Long, String> names = enterpriseMapper.selectBatchIds(entIds).stream()
                .collect(Collectors.toMap(EnterpriseInfo::getId, EnterpriseInfo::getEntName, (a, b) -> a));
        for (Map<String, Object> row : maps) {
            Long entId = toLong(row.get("ent_id"));
            list.add(new NameValueVO(names.getOrDefault(entId, "企业 " + entId), toLong(row.get("value"))));
        }
        return list;
    }

    private Long toLong(Object value) {
        return value == null ? 0L : Long.valueOf(value.toString());
    }

    /**
     * F24 总量指标
     */
    public StatOverviewVO overview() {
        StatOverviewVO vo = new StatOverviewVO();
        vo.setStudentCount(userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getRole, Const.ROLE_STUDENT)));
        vo.setEnterpriseCount(userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getRole, Const.ROLE_ENTERPRISE)));
        vo.setJobCount(jobMapper.selectCount(null));
        vo.setDeliveryCount(deliveryMapper.selectCount(null));
        vo.setHireCount(deliveryMapper.selectCount(new LambdaQueryWrapper<JobDelivery>()
                .eq(JobDelivery::getStatus, Const.DELIVERY_HIRED)));
        vo.setPendingEnterprise(enterpriseMapper.selectCount(new LambdaQueryWrapper<EnterpriseInfo>()
                .eq(EnterpriseInfo::getAuditStatus, Const.AUDIT_PENDING)));
        vo.setPendingJob(jobMapper.selectCount(new LambdaQueryWrapper<JobInfo>()
                .eq(JobInfo::getAuditStatus, Const.AUDIT_PENDING)));
        return vo;
    }

    /**
     * F24 近 7 日趋势：读取 stat_data 中最近 7 天的快照，缺失按 0 计。
     *
     * 说明：只有「7 天区间之前」的那条记录会作为补位值带入区间首日；
     * 区间内部没有快照的日期不做沿用，直接记 0（当日无访问即无快照，图上表现为回落）。
     */
    public TrendVO trend() {
        snapshotToday();

        LocalDate today = LocalDate.now();
        LocalDate start = today.minusDays(6);
        List<StatData> list = statDataMapper.selectList(new LambdaQueryWrapper<StatData>()
                .between(StatData::getStatDate, start, today)
                .orderByAsc(StatData::getStatDate));
        Map<LocalDate, StatData> map = list.stream()
                .collect(Collectors.toMap(StatData::getStatDate, Function.identity(), (a, b) -> b));

        // 取「7 天区间之前」最近的一条记录，仅用于区间首日缺快照时的补位；
        // 区间内部缺快照的日期不参与补位，落 0
        StatData last = latestBefore(start);

        TrendVO vo = new TrendVO();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");
        for (int i = 0; i < 7; i++) {
            LocalDate date = start.plusDays(i);
            StatData data = map.get(date);
            if (data == null && last != null) {
                data = last;
            }
            vo.getDates().add(date.format(formatter));
            vo.getStudentCount().add(data == null ? 0 : data.getStudentCount());
            vo.getEnterpriseCount().add(data == null ? 0 : data.getEnterpriseCount());
            vo.getJobCount().add(data == null ? 0 : data.getJobCount());
            vo.getDeliveryCount().add(data == null ? 0 : data.getDeliveryCount());
            vo.getHireCount().add(data == null ? 0 : data.getHireCount());
        }
        return vo;
    }

    private StatData latestBefore(LocalDate date) {
        return statDataMapper.selectOne(new LambdaQueryWrapper<StatData>()
                .lt(StatData::getStatDate, date)
                .orderByDesc(StatData::getStatDate)
                .last("limit 1"));
    }

    /**
     * 按日聚合写入 stat_data（当天一行，重复调用覆盖）
     */
    public void snapshotToday() {
        StatOverviewVO overview = overview();
        LocalDate today = LocalDate.now();
        StatData data = statDataMapper.selectOne(new LambdaQueryWrapper<StatData>()
                .eq(StatData::getStatDate, today));
        boolean insert = data == null;
        if (insert) {
            data = new StatData();
            data.setStatDate(today);
        }
        data.setStudentCount(overview.getStudentCount().intValue());
        data.setEnterpriseCount(overview.getEnterpriseCount().intValue());
        data.setJobCount(overview.getJobCount().intValue());
        data.setDeliveryCount(overview.getDeliveryCount().intValue());
        data.setHireCount(overview.getHireCount().intValue());
        if (insert) {
            statDataMapper.insert(data);
        } else {
            statDataMapper.updateById(data);
        }
    }
}