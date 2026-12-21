-- ============================================================
-- 校园兼职招聘系统 建表脚本（唯一建库建表脚本）
-- 数据库：campus_job  字符集 utf8mb4  排序规则 utf8mb4_general_ci
-- 与《总体设计与小组分工规格说明书》5.3、5.4 节逐项对应
-- 说明：本期不建立物理外键，关联关系由 Service 层校验
-- ============================================================

DROP DATABASE IF EXISTS campus_job;
CREATE DATABASE campus_job DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE campus_job;
SET FOREIGN_KEY_CHECKS = 0;

-- ------------------------------------------------------------
-- 1. sys_user 用户表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    user_id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户主键',
    username    VARCHAR(50)  NOT NULL COMMENT '登录账号',
    password    VARCHAR(100) NOT NULL COMMENT 'BCrypt 加密后的密文',
    role        TINYINT      NOT NULL COMMENT '角色：1 学生，2 企业，3 管理员',
    phone       VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
    email       VARCHAR(50)  DEFAULT NULL COMMENT '邮箱',
    avatar      VARCHAR(255) DEFAULT NULL COMMENT '头像图片地址',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '账号状态：1 正常，0 禁用',
    create_time DATETIME     NOT NULL COMMENT '创建时间',
    update_time DATETIME     NOT NULL COMMENT '更新时间',
    PRIMARY KEY (user_id),
    UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='用户表';

-- ------------------------------------------------------------
-- 2. student_info 学生档案表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS student_info;
CREATE TABLE student_info (
    student_id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '档案主键',
    user_id       BIGINT       NOT NULL COMMENT '关联 sys_user.user_id',
    real_name     VARCHAR(30)  NOT NULL COMMENT '真实姓名',
    student_no    VARCHAR(20)  NOT NULL COMMENT '学号',
    college       VARCHAR(50)  DEFAULT NULL COMMENT '学院',
    major         VARCHAR(50)  DEFAULT NULL COMMENT '专业',
    grade         VARCHAR(20)  DEFAULT NULL COMMENT '年级',
    skill_tags    VARCHAR(255) DEFAULT NULL COMMENT '技能标签，英文逗号分隔',
    expect_job    VARCHAR(100) DEFAULT NULL COMMENT '意向岗位',
    expect_salary DECIMAL(8,2) DEFAULT NULL COMMENT '期望薪酬，元/天',
    resume        TEXT         DEFAULT NULL COMMENT '简历自述',
    create_time   DATETIME     NOT NULL COMMENT '创建时间',
    update_time   DATETIME     NOT NULL COMMENT '更新时间',
    PRIMARY KEY (student_id),
    UNIQUE KEY uk_student_user_id (user_id),
    UNIQUE KEY uk_student_no (student_no),
    CONSTRAINT fk_student_user FOREIGN KEY (user_id) REFERENCES sys_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='学生档案表';

-- ------------------------------------------------------------
-- 3. enterprise_info 企业档案表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS enterprise_info;
CREATE TABLE enterprise_info (
    ent_id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '企业主键',
    user_id       BIGINT       NOT NULL COMMENT '关联 sys_user.user_id',
    ent_name      VARCHAR(100) NOT NULL COMMENT '企业或店铺名称',
    contact_name  VARCHAR(30)  NOT NULL COMMENT '联系人',
    contact_phone VARCHAR(20)  NOT NULL COMMENT '联系电话',
    address       VARCHAR(150) DEFAULT NULL COMMENT '经营地址',
    license_img   VARCHAR(255) DEFAULT NULL COMMENT '资质图片地址',
    intro         TEXT         DEFAULT NULL COMMENT '企业简介',
    audit_status  TINYINT      NOT NULL DEFAULT 0 COMMENT '审核状态：0 待审核，1 通过，2 驳回',
    audit_remark  VARCHAR(255) DEFAULT NULL COMMENT '审核意见',
    audit_time    DATETIME     DEFAULT NULL COMMENT '审核时间',
    create_time   DATETIME     NOT NULL COMMENT '创建时间',
    update_time   DATETIME     NOT NULL COMMENT '更新时间',
    PRIMARY KEY (ent_id),
    UNIQUE KEY uk_ent_user_id (user_id),
    CONSTRAINT fk_ent_user FOREIGN KEY (user_id) REFERENCES sys_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='企业档案表';

-- ------------------------------------------------------------
-- 4. job_info 岗位表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS job_info;
CREATE TABLE job_info (
    job_id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '岗位主键',
    ent_id       BIGINT       NOT NULL COMMENT '关联 enterprise_info.ent_id',
    title        VARCHAR(80)  NOT NULL COMMENT '岗位名称',
    category     VARCHAR(30)  DEFAULT NULL COMMENT '岗位类别',
    salary       DECIMAL(8,2) NOT NULL COMMENT '薪酬数值',
    salary_unit  TINYINT      NOT NULL DEFAULT 2 COMMENT '薪酬单位：1 元/小时，2 元/天，3 元/月',
    work_place   VARCHAR(100) DEFAULT NULL COMMENT '工作地点',
    work_time    VARCHAR(100) DEFAULT NULL COMMENT '工作时间描述',
    head_count   INT          NOT NULL DEFAULT 1 COMMENT '招聘人数',
    tag          VARCHAR(255) DEFAULT NULL COMMENT '岗位标签，英文逗号分隔',
    description  TEXT         DEFAULT NULL COMMENT '岗位描述',
    require_text TEXT         DEFAULT NULL COMMENT '任职要求',
    audit_status TINYINT      NOT NULL DEFAULT 0 COMMENT '审核状态：0 待审核，1 通过，2 驳回',
    audit_remark VARCHAR(255) DEFAULT NULL COMMENT '审核意见',
    status       TINYINT      NOT NULL DEFAULT 1 COMMENT '岗位状态：1 招聘中，0 已关闭',
    create_time  DATETIME     NOT NULL COMMENT '创建时间',
    update_time  DATETIME     NOT NULL COMMENT '更新时间',
    PRIMARY KEY (job_id),
    KEY idx_ent_id (ent_id),
    KEY idx_audit_status (audit_status),
    CONSTRAINT fk_job_ent FOREIGN KEY (ent_id) REFERENCES enterprise_info (ent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='岗位表';

-- ------------------------------------------------------------
-- 5. job_delivery 投递表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS job_delivery;
CREATE TABLE job_delivery (
    delivery_id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '投递主键',
    job_id        BIGINT       NOT NULL COMMENT '关联 job_info.job_id',
    student_id    BIGINT       NOT NULL COMMENT '关联 student_info.student_id',
    ent_id        BIGINT       NOT NULL COMMENT '冗余字段，便于企业端查询',
    status        TINYINT      NOT NULL DEFAULT 0 COMMENT '投递状态：0 待查看，1 已查看，2 已录用，3 已拒绝',
    apply_remark  VARCHAR(255) DEFAULT NULL COMMENT '学生投递留言',
    handle_remark VARCHAR(255) DEFAULT NULL COMMENT '企业处理反馈',
    apply_time    DATETIME     NOT NULL COMMENT '投递时间',
    handle_time   DATETIME     DEFAULT NULL COMMENT '处理时间',
    PRIMARY KEY (delivery_id),
    UNIQUE KEY uk_job_student (job_id, student_id),
    KEY idx_ent_status (ent_id, status),
    KEY idx_student_id (student_id),
    CONSTRAINT fk_delivery_job FOREIGN KEY (job_id) REFERENCES job_info (job_id),
    CONSTRAINT fk_delivery_stu FOREIGN KEY (student_id) REFERENCES student_info (student_id),
    CONSTRAINT fk_delivery_ent FOREIGN KEY (ent_id) REFERENCES enterprise_info (ent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='投递表';

-- ------------------------------------------------------------
-- 6. evaluation 评价表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS evaluation;
CREATE TABLE evaluation (
    eval_id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '评价主键',
    delivery_id  BIGINT       NOT NULL COMMENT '关联 job_delivery.delivery_id，一单一评',
    from_user_id BIGINT       NOT NULL COMMENT '评价人 sys_user.user_id',
    to_user_id   BIGINT       NOT NULL COMMENT '被评价人 sys_user.user_id',
    direction    TINYINT      NOT NULL COMMENT '方向：1 学生评企业，2 企业评学生',
    score        TINYINT      NOT NULL COMMENT '评分 1 至 5',
    content      VARCHAR(255) DEFAULT NULL COMMENT '评价内容',
    create_time  DATETIME     NOT NULL COMMENT '创建时间',
    PRIMARY KEY (eval_id),
    -- 双向评价：同一单投递在学生评企业、企业评学生两个方向各限一次
    -- 说明书 5.4 原写 delivery_id 单列唯一，会与 F12/F18 双向评价冲突，此处按业务闭环修正为 (delivery_id, direction) 联合唯一
    UNIQUE KEY uk_delivery_direction (delivery_id, direction),
    CONSTRAINT fk_eval_delivery FOREIGN KEY (delivery_id) REFERENCES job_delivery (delivery_id),
    CONSTRAINT fk_eval_from FOREIGN KEY (from_user_id) REFERENCES sys_user (user_id),
    CONSTRAINT fk_eval_to FOREIGN KEY (to_user_id) REFERENCES sys_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='评价表';

-- ------------------------------------------------------------
-- 7. sys_notice 公告表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS sys_notice;
CREATE TABLE sys_notice (
    notice_id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '公告主键',
    title        VARCHAR(100) NOT NULL COMMENT '公告标题',
    content      TEXT         NOT NULL COMMENT '公告正文',
    publisher_id BIGINT       NOT NULL COMMENT '发布管理员 sys_user.user_id',
    status       TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1 已发布，0 草稿',
    create_time  DATETIME     NOT NULL COMMENT '创建时间',
    update_time  DATETIME     NOT NULL COMMENT '更新时间',
    PRIMARY KEY (notice_id),
    CONSTRAINT fk_notice_publisher FOREIGN KEY (publisher_id) REFERENCES sys_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='公告表';

-- ------------------------------------------------------------
-- 8. sys_message 站内消息表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS sys_message;
CREATE TABLE sys_message (
    msg_id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '消息主键',
    receiver_id BIGINT       NOT NULL COMMENT '接收人 sys_user.user_id',
    sender_id   BIGINT       DEFAULT NULL COMMENT '发送人，系统消息置 0',
    title       VARCHAR(100) NOT NULL COMMENT '消息标题',
    content     VARCHAR(500) DEFAULT NULL COMMENT '消息内容',
    msg_type    TINYINT      NOT NULL COMMENT '类型：1 系统，2 投递，3 审核',
    is_read     TINYINT      NOT NULL DEFAULT 0 COMMENT '是否已读：0 未读，1 已读',
    create_time DATETIME     NOT NULL COMMENT '创建时间',
    PRIMARY KEY (msg_id),
    KEY idx_receiver (receiver_id, is_read),
    CONSTRAINT fk_msg_receiver FOREIGN KEY (receiver_id) REFERENCES sys_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='站内消息表';

-- ------------------------------------------------------------
-- 9. stat_data 统计表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS stat_data;
CREATE TABLE stat_data (
    stat_id               BIGINT   NOT NULL AUTO_INCREMENT COMMENT '统计主键',
    stat_date        DATE     NOT NULL COMMENT '统计日期，按天一行',
    student_count    INT      NOT NULL DEFAULT 0 COMMENT '累计学生数',
    enterprise_count INT      NOT NULL DEFAULT 0 COMMENT '累计企业数',
    job_count        INT      NOT NULL DEFAULT 0 COMMENT '累计岗位数',
    delivery_count   INT      NOT NULL DEFAULT 0 COMMENT '累计投递数',
    hire_count       INT      NOT NULL DEFAULT 0 COMMENT '累计录用数',
    create_time      DATETIME NOT NULL COMMENT '创建时间',
    PRIMARY KEY (stat_id),
    UNIQUE KEY uk_stat_date (stat_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='统计表';

SET FOREIGN_KEY_CHECKS = 1;
