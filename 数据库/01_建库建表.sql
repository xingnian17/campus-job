-- ============================================================
-- 校园兼职招聘系统 · 建库建表脚本
-- 数据库：MySQL 8.0    字符集：utf8mb4    库名：campus_job
-- 说明：本文件由实际运行库导出，包含 9 张表的结构与索引，可重复执行
--       （每张表前带 DROP TABLE IF EXISTS，重建会清空原有数据）
-- 执行：mysql -h 127.0.0.1 -P 3306 -u root -p < 01_建库建表.sql
-- ============================================================

CREATE DATABASE IF NOT EXISTS `campus_job`
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_general_ci;

USE `campus_job`;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ------------------------------------------------------------
-- 1. 账号层：sys_user 用户表
--    登录凭证、角色、账号状态，学生/企业业务属性拆到档案表
-- ------------------------------------------------------------

-- ------------------------------------------------------------
-- 3. 档案层：企业档案表：企业名称、联系人、资质图片、审核状态与意见
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `enterprise_info`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `enterprise_info` (
  `ent_id` bigint NOT NULL AUTO_INCREMENT COMMENT '企业主键',
  `user_id` bigint NOT NULL COMMENT '关联 sys_user.user_id',
  `ent_name` varchar(100) COLLATE utf8mb4_general_ci NOT NULL COMMENT '企业或店铺名称',
  `contact_name` varchar(30) COLLATE utf8mb4_general_ci NOT NULL COMMENT '联系人',
  `contact_phone` varchar(20) COLLATE utf8mb4_general_ci NOT NULL COMMENT '联系电话',
  `address` varchar(150) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '经营地址',
  `license_img` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '资质图片地址',
  `intro` text COLLATE utf8mb4_general_ci COMMENT '企业简介',
  `audit_status` tinyint NOT NULL DEFAULT '0' COMMENT '审核状态：0 待审核，1 通过，2 驳回',
  `audit_remark` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '审核意见',
  `audit_time` datetime DEFAULT NULL COMMENT '审核时间',
  `create_time` datetime NOT NULL COMMENT '创建时间',
  `update_time` datetime NOT NULL COMMENT '更新时间',
  PRIMARY KEY (`ent_id`),
  UNIQUE KEY `uk_ent_user_id` (`user_id`),
  CONSTRAINT `fk_ent_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='企业档案表';
/*!40101 SET character_set_client = @saved_cs_client */;
-- ------------------------------------------------------------
-- 6. 业务层：评价表：direction 1 学生评企业 / 2 企业评学生，delivery_id 唯一保证一单一评
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `evaluation`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `evaluation` (
  `eval_id` bigint NOT NULL AUTO_INCREMENT COMMENT '评价主键',
  `delivery_id` bigint NOT NULL COMMENT '关联 job_delivery.delivery_id，一单一评',
  `from_user_id` bigint NOT NULL COMMENT '评价人 sys_user.user_id',
  `to_user_id` bigint NOT NULL COMMENT '被评价人 sys_user.user_id',
  `direction` tinyint NOT NULL COMMENT '方向：1 学生评企业，2 企业评学生',
  `score` tinyint NOT NULL COMMENT '评分 1 至 5',
  `content` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '评价内容',
  `create_time` datetime NOT NULL COMMENT '创建时间',
  PRIMARY KEY (`eval_id`),
  UNIQUE KEY `uk_delivery_direction` (`delivery_id`,`direction`),
  CONSTRAINT `fk_eval_delivery` FOREIGN KEY (`delivery_id`) REFERENCES `job_delivery` (`delivery_id`),
  CONSTRAINT `fk_eval_from` FOREIGN KEY (`from_user_id`) REFERENCES `sys_user` (`user_id`),
  CONSTRAINT `fk_eval_to` FOREIGN KEY (`to_user_id`) REFERENCES `sys_user` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='评价表';
/*!40101 SET character_set_client = @saved_cs_client */;
-- ------------------------------------------------------------
-- 5. 业务层：投递表：投递记录、状态流转（0 待查看 1 已查看 2 已录用 3 已拒绝）、双方留言
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `job_delivery`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `job_delivery` (
  `delivery_id` bigint NOT NULL AUTO_INCREMENT COMMENT '投递主键',
  `job_id` bigint NOT NULL COMMENT '关联 job_info.job_id',
  `student_id` bigint NOT NULL COMMENT '关联 student_info.student_id',
  `ent_id` bigint NOT NULL COMMENT '冗余字段，便于企业端查询',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '投递状态：0 待查看，1 已查看，2 已录用，3 已拒绝',
  `apply_remark` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '学生投递留言',
  `handle_remark` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '企业处理反馈',
  `apply_time` datetime NOT NULL COMMENT '投递时间',
  `handle_time` datetime DEFAULT NULL COMMENT '处理时间',
  PRIMARY KEY (`delivery_id`),
  UNIQUE KEY `uk_job_student` (`job_id`,`student_id`),
  KEY `idx_ent_status` (`ent_id`,`status`),
  KEY `idx_student_id` (`student_id`),
  CONSTRAINT `fk_delivery_job` FOREIGN KEY (`job_id`) REFERENCES `job_info` (`job_id`),
  CONSTRAINT `fk_delivery_stu` FOREIGN KEY (`student_id`) REFERENCES `student_info` (`student_id`),
  CONSTRAINT `fk_delivery_ent` FOREIGN KEY (`ent_id`) REFERENCES `enterprise_info` (`ent_id`)
) ENGINE=InnoDB AUTO_INCREMENT=43 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='投递表';
/*!40101 SET character_set_client = @saved_cs_client */;
-- ------------------------------------------------------------
-- 4. 业务层：岗位表：名称、类别、薪酬与单位、地点、标签、审核状态、上架状态
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `job_info`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `job_info` (
  `job_id` bigint NOT NULL AUTO_INCREMENT COMMENT '岗位主键',
  `ent_id` bigint NOT NULL COMMENT '关联 enterprise_info.ent_id',
  `title` varchar(80) COLLATE utf8mb4_general_ci NOT NULL COMMENT '岗位名称',
  `category` varchar(30) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '岗位类别',
  `salary` decimal(8,2) NOT NULL COMMENT '薪酬数值',
  `salary_unit` tinyint NOT NULL DEFAULT '2' COMMENT '薪酬单位：1 元/小时，2 元/天，3 元/月',
  `work_place` varchar(100) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '工作地点',
  `work_time` varchar(100) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '工作时间描述',
  `head_count` int NOT NULL DEFAULT '1' COMMENT '招聘人数',
  `tag` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '岗位标签，英文逗号分隔',
  `description` text COLLATE utf8mb4_general_ci COMMENT '岗位描述',
  `require_text` text COLLATE utf8mb4_general_ci COMMENT '任职要求',
  `audit_status` tinyint NOT NULL DEFAULT '0' COMMENT '审核状态：0 待审核，1 通过，2 驳回',
  `audit_remark` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '审核意见',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '岗位状态：1 招聘中，0 已关闭',
  `create_time` datetime NOT NULL COMMENT '创建时间',
  `update_time` datetime NOT NULL COMMENT '更新时间',
  PRIMARY KEY (`job_id`),
  KEY `idx_ent_id` (`ent_id`),
  KEY `idx_audit_status` (`audit_status`),
  CONSTRAINT `fk_job_ent` FOREIGN KEY (`ent_id`) REFERENCES `enterprise_info` (`ent_id`)
) ENGINE=InnoDB AUTO_INCREMENT=38 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='岗位表';
/*!40101 SET character_set_client = @saved_cs_client */;
-- ------------------------------------------------------------
-- 9. 支撑层：统计表：按天一行存累计值，供近 7 日趋势折线使用
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `stat_data`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `stat_data` (
  `stat_id` bigint NOT NULL AUTO_INCREMENT COMMENT '统计主键',
  `stat_date` date NOT NULL COMMENT '统计日期，按天一行',
  `student_count` int NOT NULL DEFAULT '0' COMMENT '累计学生数',
  `enterprise_count` int NOT NULL DEFAULT '0' COMMENT '累计企业数',
  `job_count` int NOT NULL DEFAULT '0' COMMENT '累计岗位数',
  `delivery_count` int NOT NULL DEFAULT '0' COMMENT '累计投递数',
  `hire_count` int NOT NULL DEFAULT '0' COMMENT '累计录用数',
  `create_time` datetime NOT NULL COMMENT '创建时间',
  PRIMARY KEY (`stat_id`),
  UNIQUE KEY `uk_stat_date` (`stat_date`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='统计表';
/*!40101 SET character_set_client = @saved_cs_client */;
-- ------------------------------------------------------------
-- 2. 档案层：学生档案表：真实姓名、学号、院系、技能标签、意向岗位、期望日薪、简历
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `student_info`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `student_info` (
  `student_id` bigint NOT NULL AUTO_INCREMENT COMMENT '档案主键',
  `user_id` bigint NOT NULL COMMENT '关联 sys_user.user_id',
  `real_name` varchar(30) COLLATE utf8mb4_general_ci NOT NULL COMMENT '真实姓名',
  `student_no` varchar(20) COLLATE utf8mb4_general_ci NOT NULL COMMENT '学号',
  `college` varchar(50) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '学院',
  `major` varchar(50) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '专业',
  `grade` varchar(20) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '年级',
  `skill_tags` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '技能标签，英文逗号分隔',
  `expect_job` varchar(100) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '意向岗位',
  `expect_salary` decimal(8,2) DEFAULT NULL COMMENT '期望薪酬，元/天',
  `resume` text COLLATE utf8mb4_general_ci COMMENT '简历自述',
  `create_time` datetime NOT NULL COMMENT '创建时间',
  `update_time` datetime NOT NULL COMMENT '更新时间',
  PRIMARY KEY (`student_id`),
  UNIQUE KEY `uk_student_user_id` (`user_id`),
  UNIQUE KEY `uk_student_no` (`student_no`),
  CONSTRAINT `fk_student_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=17 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='学生档案表';
/*!40101 SET character_set_client = @saved_cs_client */;
-- ------------------------------------------------------------
-- 7. 支撑层：站内消息表：msg_type 1 系统 2 投递 3 审核，is_read 控制未读角标
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `sys_message`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_message` (
  `msg_id` bigint NOT NULL AUTO_INCREMENT COMMENT '消息主键',
  `receiver_id` bigint NOT NULL COMMENT '接收人 sys_user.user_id',
  `sender_id` bigint DEFAULT NULL COMMENT '发送人，系统消息置 0',
  `title` varchar(100) COLLATE utf8mb4_general_ci NOT NULL COMMENT '消息标题',
  `content` varchar(500) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '消息内容',
  `msg_type` tinyint NOT NULL COMMENT '类型：1 系统，2 投递，3 审核',
  `is_read` tinyint NOT NULL DEFAULT '0' COMMENT '是否已读：0 未读，1 已读',
  `create_time` datetime NOT NULL COMMENT '创建时间',
  PRIMARY KEY (`msg_id`),
  KEY `idx_receiver` (`receiver_id`,`is_read`),
  CONSTRAINT `fk_msg_receiver` FOREIGN KEY (`receiver_id`) REFERENCES `sys_user` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=27 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='站内消息表';
/*!40101 SET character_set_client = @saved_cs_client */;
-- ------------------------------------------------------------
-- 8. 支撑层：公告表：status 1 已发布 0 草稿，学生端只取已发布
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `sys_notice`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_notice` (
  `notice_id` bigint NOT NULL AUTO_INCREMENT COMMENT '公告主键',
  `title` varchar(100) COLLATE utf8mb4_general_ci NOT NULL COMMENT '公告标题',
  `content` text COLLATE utf8mb4_general_ci NOT NULL COMMENT '公告正文',
  `publisher_id` bigint NOT NULL COMMENT '发布管理员 sys_user.user_id',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态：1 已发布，0 草稿',
  `create_time` datetime NOT NULL COMMENT '创建时间',
  `update_time` datetime NOT NULL COMMENT '更新时间',
  PRIMARY KEY (`notice_id`),
  CONSTRAINT `fk_notice_publisher` FOREIGN KEY (`publisher_id`) REFERENCES `sys_user` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='公告表';
/*!40101 SET character_set_client = @saved_cs_client */;
-- ------------------------------------------------------------
-- 1. 账号层：用户表：登录账号、BCrypt 密码、角色（1 学生 2 企业 3 管理员）、账号状态
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `sys_user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_user` (
  `user_id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户主键',
  `username` varchar(50) COLLATE utf8mb4_general_ci NOT NULL COMMENT '登录账号',
  `password` varchar(100) COLLATE utf8mb4_general_ci NOT NULL COMMENT 'BCrypt 加密后的密文',
  `role` tinyint NOT NULL COMMENT '角色：1 学生，2 企业，3 管理员',
  `phone` varchar(20) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '手机号',
  `email` varchar(50) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '邮箱',
  `avatar` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '头像图片地址',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '账号状态：1 正常，0 禁用',
  `create_time` datetime NOT NULL COMMENT '创建时间',
  `update_time` datetime NOT NULL COMMENT '更新时间',
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=31 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='用户表';
/*!40101 SET character_set_client = @saved_cs_client */;

SET FOREIGN_KEY_CHECKS = 1;

-- ------------------------------------------------------------
-- 初始化说明
-- 1) 后端启动时 DataInitializer 会检查 sys_user 是否为空，
--    为空则自动写入演示数据（1 管理员 / 6 学生 / 5 企业 / 16 岗位 /
--    19 投递 / 6 评价 / 6 公告），无需手工执行 02 号脚本。
-- 2) 若要恢复导出时刻的数据快照，再执行 02_演示数据.sql。
-- 3) 演示账号密码统一为 123456（库中存 BCrypt 密文）。
-- ------------------------------------------------------------
