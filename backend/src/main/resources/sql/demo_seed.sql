-- ============================================================
-- 原型前端演示数据（可重复执行）
-- 说明：演示账号（13800000011–16 / 13900000001–05，密码均为 123456）
--       补齐学生、企业、岗位、投递、评价、消息、公告，便于直接演示 21 个页面。
-- 执行：mysql -h 127.0.0.1 -P 3306 -u root -p123456 campus_job < 本文件
-- ============================================================
SET NAMES utf8mb4;
# 密码取库内 admin 的 BCrypt 密文；空库（刚跑完 init.sql）时没有 admin，
# 回退到 123456 的固定密文，保证脚本在任何状态下都能一次跑通
SET @pwd := IFNULL((SELECT password FROM sys_user WHERE username = 'admin' LIMIT 1),
                   '$2a$10$mCGP090/ap5q147i/AaAhu6aJ/Hva.gbqfdq1JamLp7PLNQ236Tfi');
SET @now := NOW();
-- 确保存在管理员账号：全新库刚跑完 init.sql 时 sys_user 为空，
-- 公告/消息的 publisher_id、receiver_id 都取 role=3 的用户，缺了会插入失败
INSERT INTO sys_user (username, password, role, phone, email, status, create_time, update_time)
SELECT 'admin', @pwd, 3, '13800000000', 'admin@campus.edu.cn', 1, DATE_SUB(@now, INTERVAL 90 DAY), @now
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_user WHERE username = 'admin' AND role = 3);
-- 清理无主数据（用户已不存在时的残留档案）
DELETE FROM student_info WHERE user_id NOT IN (SELECT user_id FROM sys_user);
DELETE FROM enterprise_info WHERE user_id NOT IN (SELECT user_id FROM sys_user);
DELETE FROM job_info WHERE ent_id NOT IN (SELECT ent_id FROM enterprise_info);
DELETE FROM job_delivery WHERE job_id NOT IN (SELECT job_id FROM job_info) OR student_id NOT IN (SELECT student_id FROM student_info);
DELETE FROM evaluation WHERE delivery_id NOT IN (SELECT delivery_id FROM job_delivery);


-- ---------- 清理本脚本创建的演示账号数据（只删 138/139 号段） ----------
DELETE v FROM evaluation v
  JOIN sys_user u ON v.from_user_id = u.user_id OR v.to_user_id = u.user_id
  WHERE u.phone IN ('13800000011','13800000012','13800000013','13800000014','13800000015','13800000016','13900000001','13900000002','13900000003','13900000004','13900000005');
DELETE d FROM job_delivery d
  JOIN student_info s ON s.student_id = d.student_id
  JOIN sys_user u ON u.user_id = s.user_id
  WHERE u.phone IN ('13800000011','13800000012','13800000013','13800000014','13800000015','13800000016','13900000001','13900000002','13900000003','13900000004','13900000005');
DELETE d FROM job_delivery d
  JOIN enterprise_info e ON e.ent_id = d.ent_id
  JOIN sys_user u ON u.user_id = e.user_id
  WHERE u.phone IN ('13800000011','13800000012','13800000013','13800000014','13800000015','13800000016','13900000001','13900000002','13900000003','13900000004','13900000005');
DELETE j FROM job_info j
  JOIN enterprise_info e ON e.ent_id = j.ent_id
  JOIN sys_user u ON u.user_id = e.user_id
  WHERE u.phone IN ('13800000011','13800000012','13800000013','13800000014','13800000015','13800000016','13900000001','13900000002','13900000003','13900000004','13900000005');
DELETE m FROM sys_message m
  JOIN sys_user u ON u.user_id = m.receiver_id OR u.user_id = m.sender_id
  WHERE u.phone IN ('13800000011','13800000012','13800000013','13800000014','13800000015','13800000016','13900000001','13900000002','13900000003','13900000004','13900000005');
DELETE n FROM sys_notice n
  JOIN sys_user u ON u.user_id = n.publisher_id
  WHERE u.phone IN ('13800000011','13800000012','13800000013','13800000014','13800000015','13800000016','13900000001','13900000002','13900000003','13900000004','13900000005');
DELETE s FROM student_info s
  JOIN sys_user u ON u.user_id = s.user_id
  WHERE u.phone IN ('13800000011','13800000012','13800000013','13800000014','13800000015','13800000016','13900000001','13900000002','13900000003','13900000004','13900000005');
DELETE e FROM enterprise_info e
  JOIN sys_user u ON u.user_id = e.user_id
  WHERE u.phone IN ('13800000011','13800000012','13800000013','13800000014','13800000015','13800000016','13900000001','13900000002','13900000003','13900000004','13900000005');
DELETE FROM sys_user WHERE phone IN ('13800000011','13800000012','13800000013','13800000014','13800000015','13800000016','13900000001','13900000002','13900000003','13900000004','13900000005');

-- ---------- 学生账号 6 人（1 人被禁用，用于演示封禁） ----------
INSERT INTO sys_user (username, password, role, phone, email, status, create_time, update_time)
VALUES ('13800000011', @pwd, 1, '13800000011', 'u0011@campus.edu.cn', 1, DATE_SUB(@now, INTERVAL 60 DAY), @now);
SET @s1 := LAST_INSERT_ID();
INSERT INTO sys_user (username, password, role, phone, email, status, create_time, update_time)
VALUES ('13800000012', @pwd, 1, '13800000012', 'u0012@campus.edu.cn', 1, DATE_SUB(@now, INTERVAL 52 DAY), @now);
SET @s2 := LAST_INSERT_ID();
INSERT INTO sys_user (username, password, role, phone, email, status, create_time, update_time)
VALUES ('13800000013', @pwd, 1, '13800000013', 'u0013@campus.edu.cn', 1, DATE_SUB(@now, INTERVAL 44 DAY), @now);
SET @s3 := LAST_INSERT_ID();
INSERT INTO sys_user (username, password, role, phone, email, status, create_time, update_time)
VALUES ('13800000014', @pwd, 1, '13800000014', 'u0014@campus.edu.cn', 1, DATE_SUB(@now, INTERVAL 31 DAY), @now);
SET @s4 := LAST_INSERT_ID();
INSERT INTO sys_user (username, password, role, phone, email, status, create_time, update_time)
VALUES ('13800000015', @pwd, 1, '13800000015', 'u0015@campus.edu.cn', 1, DATE_SUB(@now, INTERVAL 20 DAY), @now);
SET @s5 := LAST_INSERT_ID();
INSERT INTO sys_user (username, password, role, phone, email, status, create_time, update_time)
VALUES ('13800000016', @pwd, 1, '13800000016', 'u0016@campus.edu.cn', 0, DATE_SUB(@now, INTERVAL 18 DAY), @now);
SET @s6 := LAST_INSERT_ID();

INSERT INTO student_info (user_id, real_name, student_no, college, major, grade, skill_tags, expect_job, expect_salary, resume, create_time, update_time) VALUES
 (@s1, '林小满', 'SD0001', '湖北理工学院', '数学与应用数学', '大二', '数学,英语,沟通表达,文案写作', '家教辅导', 300, '连续两学期专业前 10%，带过 3 份家教，擅长把难题拆成小步骤讲清楚。周末与工作日晚间均可安排。', DATE_SUB(@now, INTERVAL 60 DAY), DATE_SUB(@now, INTERVAL 2 DAY));
INSERT INTO student_info (user_id, real_name, student_no, college, major, grade, skill_tags, expect_job, expect_salary, resume, create_time, update_time) VALUES
 (@s2, '陈宇', 'SD0002', '湖北理工学院', '计算机科学与技术', '大三', '编程,Python,前端,Excel', '程序开发', 480, '做过 2 个校园项目的前端开发，会 Vue 和原生 JS，能接小程序页面、数据清洗类的活。', DATE_SUB(@now, INTERVAL 52 DAY), DATE_SUB(@now, INTERVAL 5 DAY));
INSERT INTO student_info (user_id, real_name, student_no, college, major, grade, skill_tags, expect_job, expect_salary, resume, create_time, update_time) VALUES
 (@s3, '赵一诺', 'SD0003', '湖北理工学院', '视觉传达设计', '大二', 'UI设计,PS,视频剪辑,摄影', '文案设计', 420, '负责过学院迎新晚会视觉物料，能做海报、短视频剪辑，作品集可现场看。', DATE_SUB(@now, INTERVAL 44 DAY), DATE_SUB(@now, INTERVAL 8 DAY));
INSERT INTO student_info (user_id, real_name, student_no, college, major, grade, skill_tags, expect_job, expect_salary, resume, create_time, update_time) VALUES
 (@s4, '孙浩然', 'SD0004', '湖北理工学院', '工商管理', '大一', '沟通表达,客户服务,数据录入,Excel', '促销导购', 200, '性格外向，做过超市促销，能吃苦，想找周末的兼职补贴生活费。', DATE_SUB(@now, INTERVAL 31 DAY), DATE_SUB(@now, INTERVAL 12 DAY));
INSERT INTO student_info (user_id, real_name, student_no, college, major, grade, skill_tags, expect_job, expect_salary, resume, create_time, update_time) VALUES
 (@s5, '周雨桐', 'SD0005', '湖北理工学院', '英语', '大三', '英语,沟通表达,文案写作,直播出镜', '家教辅导', 360, '英语专业四级优秀，做过校史馆讲解员，普通话二甲。', DATE_SUB(@now, INTERVAL 20 DAY), DATE_SUB(@now, INTERVAL 3 DAY));
INSERT INTO student_info (user_id, real_name, student_no, college, major, grade, skill_tags, expect_job, expect_salary, resume, create_time, update_time) VALUES
 (@s6, '吴可', 'SD0006', '湖北理工学院', '电子商务', '大二', '数据录入,沟通表达', '校内勤工', 220, '多次投递后失联，账号已被限制。', DATE_SUB(@now, INTERVAL 18 DAY), DATE_SUB(@now, INTERVAL 7 DAY));

SELECT student_id INTO @sid1 FROM student_info WHERE user_id = @s1;
SELECT student_id INTO @sid2 FROM student_info WHERE user_id = @s2;
SELECT student_id INTO @sid3 FROM student_info WHERE user_id = @s3;
SELECT student_id INTO @sid4 FROM student_info WHERE user_id = @s4;
SELECT student_id INTO @sid5 FROM student_info WHERE user_id = @s5;
SELECT student_id INTO @sid6 FROM student_info WHERE user_id = @s6;

-- ---------- 企业账号 5 家（1 家待认证） ----------
INSERT INTO sys_user (username, password, role, phone, email, status, create_time, update_time)
VALUES ('13900000001', @pwd, 2, '13900000001', 'e0001@campus.edu.cn', 1, DATE_SUB(@now, INTERVAL 90 DAY), @now);
SET @c1 := LAST_INSERT_ID();
INSERT INTO sys_user (username, password, role, phone, email, status, create_time, update_time)
VALUES ('13900000002', @pwd, 2, '13900000002', 'e0002@campus.edu.cn', 1, DATE_SUB(@now, INTERVAL 80 DAY), @now);
SET @c2 := LAST_INSERT_ID();
INSERT INTO sys_user (username, password, role, phone, email, status, create_time, update_time)
VALUES ('13900000003', @pwd, 2, '13900000003', 'e0003@campus.edu.cn', 1, DATE_SUB(@now, INTERVAL 70 DAY), @now);
SET @c3 := LAST_INSERT_ID();
INSERT INTO sys_user (username, password, role, phone, email, status, create_time, update_time)
VALUES ('13900000004', @pwd, 2, '13900000004', 'e0004@campus.edu.cn', 1, DATE_SUB(@now, INTERVAL 50 DAY), @now);
SET @c4 := LAST_INSERT_ID();
INSERT INTO sys_user (username, password, role, phone, email, status, create_time, update_time)
VALUES ('13900000005', @pwd, 2, '13900000005', 'e0005@campus.edu.cn', 1, DATE_SUB(@now, INTERVAL 40 DAY), @now);
SET @c5 := LAST_INSERT_ID();

INSERT INTO enterprise_info (user_id, ent_name, contact_name, contact_phone, address, license_img, intro, audit_status, audit_remark, audit_time, create_time, update_time) VALUES
 (@c1, '星火教育', '王敏', '13900000001', '黄石市下陆区杭州东路 12 号', '/upload/demo/xinghuo.png', '专注中小学课外辅导 8 年，校区稳定，兼职教师有完整带教流程。', 1, '管理员审核通过', DATE_SUB(@now, INTERVAL 88 DAY), DATE_SUB(@now, INTERVAL 90 DAY), @now);
INSERT INTO enterprise_info (user_id, ent_name, contact_name, contact_phone, address, license_img, intro, audit_status, audit_remark, audit_time, create_time, update_time) VALUES
 (@c2, '美团优选黄石站', '李强', '13900000002', '黄石市黄石港区物流园 B3', '/upload/demo/meituan.png', '社区团购履约站点，长期招聘分拣、理货、地推兼职。', 1, '管理员审核通过', DATE_SUB(@now, INTERVAL 78 DAY), DATE_SUB(@now, INTERVAL 80 DAY), @now);
INSERT INTO enterprise_info (user_id, ent_name, contact_name, contact_phone, address, license_img, intro, audit_status, audit_remark, audit_time, create_time, update_time) VALUES
 (@c3, '校园驿站服务中心', '陈静', '13900000003', '湖北理工学院东区快递中心', '/upload/demo/yizhan.png', '校内快递代收代发，排班灵活，适合课多的同学。', 1, '管理员审核通过', DATE_SUB(@now, INTERVAL 68 DAY), DATE_SUB(@now, INTERVAL 70 DAY), @now);
INSERT INTO enterprise_info (user_id, ent_name, contact_name, contact_phone, address, license_img, intro, audit_status, audit_remark, audit_time, create_time, update_time) VALUES
 (@c4, '蓝鲸设计工作室', '赵蕾', '13900000004', '黄石市团城山创业园 3 栋 401', '/upload/demo/lanjing.png', '做品牌视觉与短视频，接受远程协作，按项目结算。', 0, NULL, NULL, DATE_SUB(@now, INTERVAL 50 DAY), @now);
INSERT INTO enterprise_info (user_id, ent_name, contact_name, contact_phone, address, license_img, intro, audit_status, audit_remark, audit_time, create_time, update_time) VALUES
 (@c5, '极客软件', '周凯', '13900000005', '黄石市开发区科技城 A 座 8 楼', '/upload/demo/geek.png', '企业级管理系统外包团队，欢迎会写代码的同学做实习兼职。', 1, '管理员审核通过', DATE_SUB(@now, INTERVAL 38 DAY), DATE_SUB(@now, INTERVAL 40 DAY), @now);

SELECT ent_id INTO @e1 FROM enterprise_info WHERE user_id = @c1;
SELECT ent_id INTO @e2 FROM enterprise_info WHERE user_id = @c2;
SELECT ent_id INTO @e3 FROM enterprise_info WHERE user_id = @c3;
SELECT ent_id INTO @e4 FROM enterprise_info WHERE user_id = @c4;
SELECT ent_id INTO @e5 FROM enterprise_info WHERE user_id = @c5;

-- ---------- 岗位 16 条（13 在招 / 1 下架 / 3 待审 / 1 驳回） ----------
INSERT INTO job_info (ent_id, title, category, salary, salary_unit, work_place, work_time, head_count, tag, description, require_text, audit_status, audit_remark, status, create_time, update_time) VALUES
 (@e1, '初中数学一对一辅导老师', '家教辅导', 80, 1, '下陆区杭州东路校区', '周末 9:00-12:00', 3, '数学,沟通表达,英语', '负责初二学生数学一对一辅导，每周 2 次课，按课时结算，可长期。需要有耐心，能独立备课。', '数学基础扎实，有家教经验优先；普通话标准。', 1, '管理员审核通过', 1, DATE_SUB(@now, INTERVAL 3 DAY), @now);
SET @j1 := LAST_INSERT_ID();
INSERT INTO job_info (ent_id, title, category, salary, salary_unit, work_place, work_time, head_count, tag, description, require_text, audit_status, audit_remark, status, create_time, update_time) VALUES
 (@e1, '小学英语晚辅老师', '家教辅导', 55, 1, '下陆区杭州东路校区', '工作日晚间', 2, '英语,沟通表达', '周一至周五 18:30-20:30 作业辅导，管理 6-8 人小班。', '英语四级以上，有耐心，能坚持一学期。', 1, '管理员审核通过', 1, DATE_SUB(@now, INTERVAL 8 DAY), @now);
SET @j2 := LAST_INSERT_ID();
INSERT INTO job_info (ent_id, title, category, salary, salary_unit, work_place, work_time, head_count, tag, description, require_text, audit_status, audit_remark, status, create_time, update_time) VALUES
 (@e2, '社区团购分拣员', '快递配送', 22, 1, '黄石港区物流园', '每日 5:00-9:00', 10, '搬运,客户服务', '按订单分拣打包，站点提供手套与早餐，多劳多得。', '能早起，身体健康，可连续做一周以上。', 1, '管理员审核通过', 1, DATE_SUB(@now, INTERVAL 2 DAY), @now);
SET @j3 := LAST_INSERT_ID();
INSERT INTO job_info (ent_id, title, category, salary, salary_unit, work_place, work_time, head_count, tag, description, require_text, audit_status, audit_remark, status, create_time, update_time) VALUES
 (@e2, '地推拉新专员', '促销导购', 30, 1, '黄石港区各社区', '周末 10:00-18:00', 6, '沟通表达,客户服务,直播出镜', '在社区摆点引导居民下单，有提成，日均 150-220 元。', '性格外向，抗压能力好，有地推经验优先。', 1, '管理员审核通过', 1, DATE_SUB(@now, INTERVAL 4 DAY), @now);
SET @j4 := LAST_INSERT_ID();
INSERT INTO job_info (ent_id, title, category, salary, salary_unit, work_place, work_time, head_count, tag, description, require_text, audit_status, audit_remark, status, create_time, update_time) VALUES
 (@e3, '快递代收点值班员', '校内勤工', 18, 1, '东区快递中心', '每日 12:00-14:00 / 17:00-19:00', 4, '客户服务,数据录入', '扫码入库、通知取件、处理退件，排班可协商。', '在校生，细心，会用手机扫码系统。', 1, '管理员审核通过', 1, DATE_SUB(@now, INTERVAL 1 DAY), @now);
SET @j5 := LAST_INSERT_ID();
INSERT INTO job_info (ent_id, title, category, salary, salary_unit, work_place, work_time, head_count, tag, description, require_text, audit_status, audit_remark, status, create_time, update_time) VALUES
 (@e3, '驿站理货小时工', '校内勤工', 20, 1, '东区快递中心', '每日 19:00-21:00', 3, '搬运,数据录入', '晚间高峰理货、上架，2 小时一班。', '能搬动 15kg 以内包裹。', 1, '管理员审核通过', 1, DATE_SUB(@now, INTERVAL 6 DAY), @now);
SET @j6 := LAST_INSERT_ID();
INSERT INTO job_info (ent_id, title, category, salary, salary_unit, work_place, work_time, head_count, tag, description, require_text, audit_status, audit_remark, status, create_time, update_time) VALUES
 (@e4, '海报 / 物料设计', '文案设计', 120, 2, '远程 + 团城山工作室', '时间自由', 2, 'UI设计,PS,摄影', '按需求出海报、易拉宝、朋友圈长图，一单 120-300 元。', '会 PS/AI，有作品集，能按修改意见迭代 2 轮。', 1, '管理员审核通过', 1, DATE_SUB(@now, INTERVAL 5 DAY), @now);
SET @j7 := LAST_INSERT_ID();
INSERT INTO job_info (ent_id, title, category, salary, salary_unit, work_place, work_time, head_count, tag, description, require_text, audit_status, audit_remark, status, create_time, update_time) VALUES
 (@e4, '短视频剪辑（探店类）', '文案设计', 100, 2, '远程', '每周交付 3 条', 3, '视频剪辑,摄影,文案写作', '剪 60-90 秒探店短视频，含字幕、卡点、调色。', '会用剪映/PR，节奏感好。', 1, '管理员审核通过', 1, DATE_SUB(@now, INTERVAL 9 DAY), @now);
SET @j8 := LAST_INSERT_ID();
INSERT INTO job_info (ent_id, title, category, salary, salary_unit, work_place, work_time, head_count, tag, description, require_text, audit_status, audit_remark, status, create_time, update_time) VALUES
 (@e5, '前端页面开发（实习兼职）', '程序开发', 150, 2, '科技城 A 座 / 远程', '每周到岗 3 天', 2, '前端,编程,Python', '参与企业后台管理系统的页面开发，React 技术栈，有人带。', '会 HTML/CSS/JS，了解 Git；计算机相关专业。', 1, '管理员审核通过', 1, DATE_SUB(@now, INTERVAL 7 DAY), @now);
SET @j9 := LAST_INSERT_ID();
INSERT INTO job_info (ent_id, title, category, salary, salary_unit, work_place, work_time, head_count, tag, description, require_text, audit_status, audit_remark, status, create_time, update_time) VALUES
 (@e5, '数据录入与清洗', '程序开发', 28, 1, '远程', '时间自由', 4, '数据录入,Excel,Python', '整理客户资料、去重、格式统一，按批次验收。', 'Excel 熟练，做事细致，可远程。', 1, '管理员审核通过', 1, DATE_SUB(@now, INTERVAL 12 DAY), @now);
SET @j10 := LAST_INSERT_ID();
INSERT INTO job_info (ent_id, title, category, salary, salary_unit, work_place, work_time, head_count, tag, description, require_text, audit_status, audit_remark, status, create_time, update_time) VALUES
 (@e1, '活动执行助理', '活动执行', 25, 1, '下陆区 / 各校区', '周末全天', 5, '活动策划,沟通表达,搬运', '校区招生活动的物料准备、现场引导、登记。', '能站一天，服从安排。', 1, '管理员审核通过', 1, DATE_SUB(@now, INTERVAL 6 DAY), @now);
SET @j11 := LAST_INSERT_ID();
INSERT INTO job_info (ent_id, title, category, salary, salary_unit, work_place, work_time, head_count, tag, description, require_text, audit_status, audit_remark, status, create_time, update_time) VALUES
 (@e2, '仓库盘点临时工', '快递配送', 24, 1, '黄石港区物流园', '每月末 2 天', 8, '数据录入,搬运', '配合盘点，扫码核对数量。', '细心，能接受夜班。', 1, '管理员审核通过', 0, DATE_SUB(@now, INTERVAL 15 DAY), @now);
SET @j12 := LAST_INSERT_ID();
INSERT INTO job_info (ent_id, title, category, salary, salary_unit, work_place, work_time, head_count, tag, description, require_text, audit_status, audit_remark, status, create_time, update_time) VALUES
 (@e4, '品牌文案撰稿', '文案设计', 90, 2, '远程', '时间自由', 2, '文案写作,UI设计', '写品牌故事、产品推文，一篇 90-200 元。', '文字功底好，能提供过往作品。', 0, NULL, 1, DATE_SUB(@now, INTERVAL 1 DAY), @now);
SET @j13 := LAST_INSERT_ID();
INSERT INTO job_info (ent_id, title, category, salary, salary_unit, work_place, work_time, head_count, tag, description, require_text, audit_status, audit_remark, status, create_time, update_time) VALUES
 (@e3, '迎新季引导志愿者（有偿）', '活动执行', 20, 1, '校内', '开学第一周', 12, '沟通表达,活动策划', '车站接站、校内引导、行李搬运协助。', '在校生，形象整洁，能连续 3 天。', 0, NULL, 1, NOW(), @now);
SET @j14 := LAST_INSERT_ID();
INSERT INTO job_info (ent_id, title, category, salary, salary_unit, work_place, work_time, head_count, tag, description, require_text, audit_status, audit_remark, status, create_time, update_time) VALUES
 (@e5, '小程序测试员', '程序开发', 35, 1, '远程', '每周 10 小时', 3, '编程,数据录入', '按用例点测小程序，记录 bug 到表格。', '细心，能复现问题并描述清楚。', 0, NULL, 1, DATE_SUB(@now, INTERVAL 2 DAY), @now);
SET @j15 := LAST_INSERT_ID();
INSERT INTO job_info (ent_id, title, category, salary, salary_unit, work_place, work_time, head_count, tag, description, require_text, audit_status, audit_remark, status, create_time, update_time) VALUES
 (@e2, '传单派发（虚假薪资）', '促销导购', 500, 1, '不限', '随时', 20, '沟通表达', '日结高薪，轻松自由。', '无。', 2, '薪资明显高于市场且描述模糊，判定为疑似虚假招聘，已驳回。', 1, DATE_SUB(@now, INTERVAL 4 DAY), @now);
SET @j16 := LAST_INSERT_ID();

-- ---------- 投递 16 条 ----------
INSERT INTO job_delivery (job_id, student_id, ent_id, status, apply_remark, handle_remark, apply_time, handle_time) VALUES
 (@j1, @sid1, @e1, 2, '已试讲一次，家长反馈不错', '已录用，排课每周三、周六', DATE_SUB(@now, INTERVAL 9 DAY), DATE_SUB(@now, INTERVAL 3 DAY)),
 (@j5, @sid1, @e3, 1, '', '请按排班表到岗', DATE_SUB(@now, INTERVAL 6 DAY), DATE_SUB(@now, INTERVAL 4 DAY)),
 (@j2, @sid5, @e1, 1, '约定周三 18:30 到校区面谈', '面谈通过', DATE_SUB(@now, INTERVAL 3 DAY), DATE_SUB(@now, INTERVAL 1 DAY)),
 (@j9, @sid2, @e5, 1, '技术面已过，等 HR 确认排班', '等待排班', DATE_SUB(@now, INTERVAL 5 DAY), DATE_SUB(@now, INTERVAL 1 DAY)),
 (@j10, @sid2, @e5, 1, '', '', DATE_SUB(@now, INTERVAL 7 DAY), DATE_SUB(@now, INTERVAL 5 DAY)),
 (@j7, @sid3, @e4, 3, '作品风格与本期需求不完全匹配', '本期需求偏品牌视觉，后续再合作', DATE_SUB(@now, INTERVAL 8 DAY), DATE_SUB(@now, INTERVAL 6 DAY)),
 (@j8, @sid3, @e4, 2, '', '签订兼职协议', DATE_SUB(@now, INTERVAL 4 DAY), DATE_SUB(@now, INTERVAL 2 DAY)),
 (@j5, @sid4, @e3, 0, '', NULL, DATE_SUB(@now, INTERVAL 1 DAY), NULL),
 (@j4, @sid4, @e2, 3, '地推需要连续两个周末，时间不合适', '时间不合适', DATE_SUB(@now, INTERVAL 6 DAY), DATE_SUB(@now, INTERVAL 5 DAY)),
 (@j6, @sid4, @e3, 2, '', '晚间班已排', DATE_SUB(@now, INTERVAL 5 DAY), DATE_SUB(@now, INTERVAL 3 DAY)),
 (@j11, @sid4, @e1, 0, '', NULL, NOW(), NULL),
 (@j7, @sid5, @e4, 0, '', NULL, NOW(), NULL),
 (@j3, @sid6, @e2, 0, '', NULL, DATE_SUB(@now, INTERVAL 2 DAY), NULL),
 (@j1, @sid5, @e1, 3, '数学科目不匹配', '需要数学专业背景', DATE_SUB(@now, INTERVAL 10 DAY), DATE_SUB(@now, INTERVAL 9 DAY)),
 (@j8, @sid2, @e4, 2, '项目已结项，评价已提交', '已结项', DATE_SUB(@now, INTERVAL 20 DAY), DATE_SUB(@now, INTERVAL 15 DAY)),
 (@j12, @sid2, @e2, 2, '盘点结束，已结算', '已结算', DATE_SUB(@now, INTERVAL 18 DAY), DATE_SUB(@now, INTERVAL 14 DAY)),
 (@j5, @sid5, @e3, 2, '排班已定，周二周四晚间', '已排班', DATE_SUB(@now, INTERVAL 12 DAY), DATE_SUB(@now, INTERVAL 8 DAY)),
 (@j11, @sid1, @e1, 1, '', '', DATE_SUB(@now, INTERVAL 7 DAY), DATE_SUB(@now, INTERVAL 5 DAY)),
 (@j3, @sid2, @e2, 3, '凌晨班次与课程冲突', '时间冲突', DATE_SUB(@now, INTERVAL 9 DAY), DATE_SUB(@now, INTERVAL 8 DAY));

-- ---------- 评价 6 条 ----------
INSERT INTO evaluation (delivery_id, from_user_id, to_user_id, direction, score, content, create_time)
SELECT d.delivery_id, @s1, @c1, 1, 5, '课时安排清楚，家长很配合，结算准时。', DATE_SUB(@now, INTERVAL 3 DAY)
  FROM job_delivery d WHERE d.job_id = @j1 AND d.student_id = @sid1 LIMIT 1;
INSERT INTO evaluation (delivery_id, from_user_id, to_user_id, direction, score, content, create_time)
SELECT d.delivery_id, @c1, @s1, 2, 5, '备课认真，第二次课就能独立带，家长续课了。', DATE_SUB(@now, INTERVAL 2 DAY)
  FROM job_delivery d WHERE d.job_id = @j1 AND d.student_id = @sid1 LIMIT 1;
INSERT INTO evaluation (delivery_id, from_user_id, to_user_id, direction, score, content, create_time)
SELECT d.delivery_id, @s3, @c4, 1, 4, '需求沟通顺畅，改稿意见明确，就是排期有点赶。', DATE_SUB(@now, INTERVAL 2 DAY)
  FROM job_delivery d WHERE d.job_id = @j8 AND d.student_id = @sid3 LIMIT 1;
INSERT INTO evaluation (delivery_id, from_user_id, to_user_id, direction, score, content, create_time)
SELECT d.delivery_id, @s2, @c5, 1, 5, '远程协作，验收标准清晰，当天就结款了。', DATE_SUB(@now, INTERVAL 5 DAY)
  FROM job_delivery d WHERE d.job_id = @j10 AND d.student_id = @sid2 LIMIT 1;
INSERT INTO evaluation (delivery_id, from_user_id, to_user_id, direction, score, content, create_time)
SELECT d.delivery_id, @s1, @c3, 1, 4, '班次灵活，包裹高峰期略累，但同事都好相处。', DATE_SUB(@now, INTERVAL 4 DAY)
  FROM job_delivery d WHERE d.job_id = @j5 AND d.student_id = @sid1 LIMIT 1;
INSERT INTO evaluation (delivery_id, from_user_id, to_user_id, direction, score, content, create_time)
SELECT d.delivery_id, @s4, @c3, 1, 5, '离宿舍近，两小时一班很适合我。', DATE_SUB(@now, INTERVAL 3 DAY)
  FROM job_delivery d WHERE d.job_id = @j6 AND d.student_id = @sid4 LIMIT 1;

-- ---------- 站内消息 10 条 ----------
INSERT INTO sys_message (receiver_id, sender_id, title, content, msg_type, is_read, create_time) VALUES
 (@s1, @c1, '面试邀请：初中数学一对一辅导老师', '星火教育邀请你周三 19:00 到下陆区校区试讲 20 分钟，请提前准备一道初二函数题。', 2, 0, DATE_SUB(@now, INTERVAL 1 DAY)),
 (@s1, @c3, '投递已通过：快递代收点值班员', '你的投递已通过审核，请按排班表周一、周三 12:00-14:00 到东区快递中心报到。', 2, 0, DATE_SUB(@now, INTERVAL 2 DAY)),
 (@s2, @c5, '面试邀请：前端页面开发（实习兼职）', '请于周四 15:00 到科技城 A 座 8 楼参加技术面，可远程。', 2, 0, DATE_SUB(@now, INTERVAL 1 DAY)),
 (@s2, @c5, '投递已通过：数据录入与清洗', '已通过，第一批数据今晚发你邮箱，按模板清洗后回传。', 2, 1, DATE_SUB(@now, INTERVAL 5 DAY)),
 (@s3, @c4, '投递未通过：海报 / 物料设计', '本期需求偏品牌视觉，你的作品偏插画，先加个好友后续合作。', 2, 1, DATE_SUB(@now, INTERVAL 6 DAY)),
 (@c1, @s1, '收到新投递：初中数学一对一辅导老师', '林小满 投递了你的岗位，建议优先查看。', 2, 0, DATE_SUB(@now, INTERVAL 3 DAY)),
 (@c2, @s2, '收到新投递：社区团购分拣员', '陈宇 投递了你的岗位，请及时处理。', 2, 1, DATE_SUB(@now, INTERVAL 5 DAY)),
 (@c4, @s3, '收到新投递：短视频剪辑（探店类）', '赵一诺 投递了你的岗位。', 2, 1, DATE_SUB(@now, INTERVAL 6 DAY)),
 (@c2, (SELECT user_id FROM sys_user WHERE role = 3 LIMIT 1), '岗位被驳回：传单派发（虚假薪资）', '驳回原因：薪资明显高于市场且描述模糊。请补充真实薪资与工作内容后重新提交。', 3, 0, DATE_SUB(@now, INTERVAL 4 DAY)),
 (@c4, (SELECT user_id FROM sys_user WHERE role = 3 LIMIT 1), '企业资质待补充', '你的企业认证资料缺少营业执照，认证通过后岗位排序会更靠前。', 3, 0, DATE_SUB(@now, INTERVAL 2 DAY));

-- ---------- 公告 4 条 ----------
INSERT INTO sys_notice (title, content, publisher_id, status, create_time, update_time) VALUES
 ('关于寒假兼职专场开放的通知', '1 月 5 日起平台开放寒假兼职专场，已通过企业认证的岗位将优先展示。请同学们投递前确认工作地点与结算方式，遇到要求缴纳押金、培训费的岗位请及时向管理员反馈。', (SELECT user_id FROM sys_user WHERE role = 3 LIMIT 1), 1, DATE_SUB(@now, INTERVAL 4 DAY), @now),
 ('求职安全提醒：三类岗位请谨慎', '一、要求先交押金/服装费/体检费的；二、薪资明显高于同类的“日结高薪”；三、不写具体工作地点只留个人微信的。以上情况可通过消息中心反馈给管理员，管理员会在 24 小时内处理。', (SELECT user_id FROM sys_user WHERE role = 3 LIMIT 1), 1, DATE_SUB(@now, INTERVAL 9 DAY), @now),
 ('企业认证流程调整说明', '自本月起，企业认证需上传营业执照与经办人身份信息，审核时效为 1 个工作日。未认证企业发布的岗位仍可展示，但不会进入推荐位。', (SELECT user_id FROM sys_user WHERE role = 3 LIMIT 1), 1, DATE_SUB(@now, INTERVAL 16 DAY), @now),
 ('系统维护公告（已完成）', '平台于上周日凌晨完成数据库索引优化，岗位列表加载速度提升约 40%。', (SELECT user_id FROM sys_user WHERE role = 3 LIMIT 1), 1, DATE_SUB(@now, INTERVAL 23 DAY), @now);

-- ============================================================
-- 数据一致性校正（幂等，与 数据库/02_演示数据.sql 末尾一致）
-- 1. 已按反馈到岗/面谈通过的投递统一为“已录用”；
-- 2. 待审核企业的岗位不保留“已通过”；
-- 3. 已驳回岗位不再保留“招聘中”标记。
-- ============================================================
UPDATE `job_delivery` d SET d.`status` = 2
WHERE d.`status` <> 2 AND EXISTS (SELECT 1 FROM `evaluation` e WHERE e.`delivery_id` = d.`delivery_id`);

UPDATE `job_delivery` SET `status` = 2
WHERE `status` = 1 AND `handle_remark` IS NOT NULL
  AND (`handle_remark` LIKE '%到岗%' OR `handle_remark` LIKE '%面谈通过%' OR `handle_remark` LIKE '%排班%');

UPDATE `job_info` j JOIN `enterprise_info` e ON j.`ent_id` = e.`ent_id`
SET j.`audit_status` = 0, j.`audit_remark` = NULL
WHERE j.`audit_status` = 1 AND e.`audit_status` <> 1;

UPDATE `job_info` SET `status` = 0 WHERE `audit_status` = 2;

SELECT '演示数据导入完成' AS result;
SELECT role, COUNT(*) AS cnt FROM sys_user GROUP BY role;
SELECT COUNT(*) AS jobs FROM job_info;
SELECT COUNT(*) AS deliveries FROM job_delivery;