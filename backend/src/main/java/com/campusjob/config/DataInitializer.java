package com.campusjob.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campusjob.common.Const;
import com.campusjob.entity.EnterpriseInfo;
import com.campusjob.entity.JobInfo;
import com.campusjob.entity.StudentInfo;
import com.campusjob.entity.SysNotice;
import com.campusjob.entity.SysUser;
import com.campusjob.mapper.EnterpriseInfoMapper;
import com.campusjob.mapper.JobInfoMapper;
import com.campusjob.mapper.StudentInfoMapper;
import com.campusjob.mapper.SysNoticeMapper;
import com.campusjob.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * 演示数据初始化：仅当 sys_user 为空时执行，保证首次启动即可登录演示
 * 管理员账号预置，不开放注册
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {

    /** 演示账号统一与演示库、README、02_演示数据.sql 保持一致，避免出现第二套账号 */
    private static final String DEMO_STUDENT1 = "13800000011";
    private static final String DEMO_STUDENT2 = "13800000016";
    private static final String DEMO_ENT1 = "13900000001";
    private static final String DEMO_ENT2 = "13900000004";

    private final SysUserMapper userMapper;
    private final StudentInfoMapper studentMapper;
    private final EnterpriseInfoMapper enterpriseMapper;
    private final JobInfoMapper jobMapper;
    private final SysNoticeMapper noticeMapper;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Override
    public void run(ApplicationArguments args) {
        Long count = userMapper.selectCount(null);
        if (count != null && count > 0) {
            return;
        }
        log.info("检测到空库，开始写入演示数据……");

        SysUser admin = createUser("admin", "123456", Const.ROLE_ADMIN, "13800000000", "admin@campus.edu");
        createUser(DEMO_STUDENT1, "123456", Const.ROLE_STUDENT, DEMO_STUDENT1, DEMO_STUDENT1 + "@campus.edu");
        createUser(DEMO_STUDENT2, "123456", Const.ROLE_STUDENT, DEMO_STUDENT2, DEMO_STUDENT2 + "@campus.edu");
        SysUser entUser1 = createUser(DEMO_ENT1, "123456", Const.ROLE_ENTERPRISE, DEMO_ENT1, "hr@milktea.com");
        SysUser entUser2 = createUser(DEMO_ENT2, "123456", Const.ROLE_ENTERPRISE, DEMO_ENT2, "hr@tutor.com");

        StudentInfo s1 = new StudentInfo();
        s1.setUserId(userMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, DEMO_STUDENT1)).getId());
        s1.setRealName("李小明");
        s1.setStudentNo("2022010101");
        s1.setCollege("计算机学院");
        s1.setMajor("软件工程");
        s1.setGrade("2022级");
        s1.setSkillTags("Java,Vue,沟通,客服");
        s1.setExpectJob("家教辅导");
        s1.setExpectSalary(new BigDecimal("150.00"));
        s1.setResume("软件工程专业大三学生，熟悉 Java 与 Vue，做过校内在线的课程项目，性格耐心，适合家教导学类岗位。");
        studentMapper.insert(s1);

        StudentInfo s2 = new StudentInfo();
        s2.setUserId(userMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, DEMO_STUDENT2)).getId());
        s2.setRealName("王小雨");
        s2.setStudentNo("2022010102");
        s2.setCollege("外国语学院");
        s2.setMajor("英语");
        s2.setGrade("2022级");
        s2.setSkillTags("英语,翻译,沟通,促销");
        s2.setExpectJob("促销导购");
        s2.setExpectSalary(new BigDecimal("120.00"));
        s2.setResume("英语专业，口语表达流利，有商场促销与展台接待经验。");
        studentMapper.insert(s2);

        EnterpriseInfo e1 = new EnterpriseInfo();
        e1.setUserId(entUser1.getId());
        e1.setEntName("茶语时光奶茶店");
        e1.setContactName("张店长");
        e1.setContactPhone("13900000006");
        e1.setAddress("校南门商业街 12 号");
        e1.setIntro("校内连锁奶茶门店，周末客流较大，长期招聘兼职店员。");
        e1.setAuditStatus(Const.AUDIT_PASS);
        enterpriseMapper.insert(e1);

        EnterpriseInfo e2 = new EnterpriseInfo();
        e2.setUserId(entUser2.getId());
        e2.setEntName("启明教育辅导中心");
        e2.setContactName("陈老师");
        e2.setContactPhone("13900000007");
        e2.setAddress("文华路 88 号 3 楼");
        e2.setIntro("面向初中生的课后辅导机构，需要耐心细致的家教老师。");
        e2.setAuditStatus(Const.AUDIT_PENDING);
        enterpriseMapper.insert(e2);

        createJob(e1.getId(), "奶茶店店员", "促销导购", new BigDecimal("18.00"), 1,
                "校南门商业街 12 号", "周末 10:00-20:00", 3, "客服,沟通,收银",
                "负责点单、制作饮品与门店清洁，提供岗前培训。", "吃苦耐劳，周末可出勤，无需经验。", Const.AUDIT_PASS);
        createJob(e1.getId(), "校园推广专员", "促销导购", new BigDecimal("120.00"), 2,
                "校内各宿舍区", "每周 8 小时，时间灵活", 5, "促销,沟通,校园推广",
                "负责门店优惠活动的校内推广与扫码拉新。", "性格外向，善于沟通，有社团资源优先。", Const.AUDIT_PASS);
        createJob(e2.getId(), "初中数学家教", "家教辅导", new BigDecimal("150.00"), 2,
                "文华路 88 号 3 楼", "每周二、四 18:30-20:30", 2, "家教,数学,耐心",
                "一对一辅导初二数学，按周结课酬。", "数学基础扎实，有家教经验优先。", Const.AUDIT_PENDING);

        SysNotice notice1 = new SysNotice();
        notice1.setTitle("校园兼职招聘平台上线通知");
        notice1.setContent("平台已上线试运行。企业发布岗位需经平台审核，学生可完善简历后投递，投递进度与审核结果都会通过站内消息通知。");
        notice1.setPublisherId(admin.getId());
        notice1.setStatus(Const.NOTICE_PUBLISHED);
        noticeMapper.insert(notice1);

        SysNotice notice2 = new SysNotice();
        notice2.setTitle("兼职安全提示");
        notice2.setContent("请通过平台内岗位投递，不要向任何企业转账或缴纳押金，遇到收费岗位于消息中心反馈。");
        notice2.setPublisherId(admin.getId());
        notice2.setStatus(Const.NOTICE_PUBLISHED);
        noticeMapper.insert(notice2);

        log.info("演示数据写入完成：管理员 admin/123456，学生 {}、{}，企业 {}、{}，密码均为 123456（与 02_演示数据.sql 同一套账号）",
                DEMO_STUDENT1, DEMO_STUDENT2, DEMO_ENT1, DEMO_ENT2);
    }

    private SysUser createUser(String username, String password, int role, String phone, String email) {
        SysUser user = new SysUser();
        user.setUsername(username);
        user.setPassword(encoder.encode(password));
        user.setRole(role);
        user.setPhone(phone);
        user.setEmail(email);
        user.setStatus(Const.USER_NORMAL);
        userMapper.insert(user);
        return user;
    }

    private void createJob(Long entId, String title, String category, BigDecimal salary, int unit,
                           String place, String time, int headCount, String tag,
                           String description, String require, int auditStatus) {
        JobInfo job = new JobInfo();
        job.setEntId(entId);
        job.setTitle(title);
        job.setCategory(category);
        job.setSalary(salary);
        job.setSalaryUnit(unit);
        job.setWorkPlace(place);
        job.setWorkTime(time);
        job.setHeadCount(headCount);
        job.setTag(tag);
        job.setDescription(description);
        job.setRequireText(require);
        job.setAuditStatus(auditStatus);
        job.setStatus(Const.JOB_OPEN);
        jobMapper.insert(job);
    }
}