-- ============================================================
-- 校园兼职招聘系统 · 常用查询与分析脚本
-- 说明：与后端 service 层实际执行的逻辑对应，可用于课程报告取数、
--       答辩演示和日常核对。所有语句均基于 01/02 脚本建好的 campus_job 库。
-- 使用：mysql -h 127.0.0.1 -P 3306 -u root -p campus_job < 03_常用查询.sql
-- ============================================================

USE `campus_job`;
SET NAMES utf8mb4;

-- ------------------------------------------------------------
-- 一、基础统计（管理端数据看板的数据来源）
-- ------------------------------------------------------------

-- 1. 注册学生数：只统计角色为 1 且账号正常的用户
SELECT COUNT(*) AS 注册学生数
FROM sys_user
WHERE role = 1 AND status = 1;

-- 2. 在招岗位数：已过审（audit_status=1）且处于招聘中（status=1）
SELECT COUNT(*) AS 在招岗位数
FROM job_info
WHERE audit_status = 1 AND status = 1;

-- 3. 岗位总数与按状态分布
SELECT audit_status AS 审核状态, status AS 上架状态, COUNT(*) AS 数量
FROM job_info
GROUP BY audit_status, status
ORDER BY audit_status, status;

-- 4. 投递漏斗：各状态条数与占比
SELECT
  CASE status WHEN 0 THEN '待查看' WHEN 1 THEN '已查看'
              WHEN 2 THEN '已录用' WHEN 3 THEN '已拒绝' END AS 状态,
  COUNT(*) AS 条数,
  CONCAT(ROUND(COUNT(*) * 100 / (SELECT COUNT(*) FROM job_delivery), 1), '%') AS 占比
FROM job_delivery
GROUP BY status
ORDER BY status;

-- 5. 评价总数与平均分（正负分开看）
SELECT COUNT(*) AS 评价总数, ROUND(AVG(score), 2) AS 平均分
FROM evaluation;

SELECT CASE direction WHEN 1 THEN '学生评企业' WHEN 2 THEN '企业评学生' END AS 方向,
       COUNT(*) AS 条数, ROUND(AVG(score), 2) AS 平均分
FROM evaluation
GROUP BY direction;

-- 6. 今日新增投递
SELECT COUNT(*) AS 今日投递数
FROM job_delivery
WHERE DATE(apply_time) = CURDATE();

-- ------------------------------------------------------------
-- 二、审核与待办（管理端 / 企业端工作台）
-- ------------------------------------------------------------

-- 7. 待审核企业队列（含资质图片地址）
SELECT e.ent_id, e.ent_name AS 企业名称, u.username AS 登录账号,
       e.contact_name AS 联系人, e.contact_phone AS 联系电话,
       e.license_img AS 资质图片, e.create_time AS 提交时间
FROM enterprise_info e
JOIN sys_user u ON u.user_id = e.user_id
WHERE e.audit_status = 0
ORDER BY e.create_time;

-- 8. 待审核岗位队列（连出企业名，便于管理员核对）
SELECT j.job_id, j.title AS 岗位名称, e.ent_name AS 发布企业, j.category AS 类别,
       CONCAT(j.salary, CASE j.salary_unit WHEN 1 THEN ' 元/小时'
                                           WHEN 2 THEN ' 元/天'
                                           ELSE ' 元/月' END) AS 薪酬,
       j.create_time AS 提交时间
FROM job_info j
JOIN enterprise_info e ON e.ent_id = j.ent_id
WHERE j.audit_status = 0
ORDER BY j.create_time;

-- 9. 企业端工作台：某企业（示例 id=8）的岗位数、投递数、待处理数
SELECT
  (SELECT COUNT(*) FROM job_info WHERE ent_id = 8) AS 岗位数,
  (SELECT COUNT(*) FROM job_delivery WHERE ent_id = 8) AS 收到投递,
  (SELECT COUNT(*) FROM job_delivery WHERE ent_id = 8 AND status = 0) AS 待处理;

-- ------------------------------------------------------------
-- 三、业务明细（列表页的数据来源）
-- ------------------------------------------------------------

-- 10. 学生「我的投递」：岗位、企业、状态一站式查询
SELECT d.delivery_id, j.title AS 岗位名称, e.ent_name AS 企业, j.work_place AS 工作地点,
       CASE d.status WHEN 0 THEN '待查看' WHEN 1 THEN '已查看'
                     WHEN 2 THEN '已录用' WHEN 3 THEN '已拒绝' END AS 状态,
       d.apply_time AS 投递时间, d.handle_time AS 处理时间, d.handle_remark AS 企业反馈
FROM job_delivery d
JOIN job_info j ON j.job_id = d.job_id
JOIN enterprise_info e ON e.ent_id = d.ent_id
JOIN student_info s ON s.student_id = d.student_id
WHERE s.user_id = 18          -- 示例：学生 林小满
ORDER BY d.apply_time DESC;

-- 11. 企业「收到的投递」：带学生档案摘要，供查看与录用判断
SELECT d.delivery_id, j.title AS 岗位, s.real_name AS 学生, s.college AS 学院,
       s.major AS 专业, s.skill_tags AS 技能标签, s.expect_job AS 意向岗位,
       CASE d.status WHEN 0 THEN '待查看' WHEN 1 THEN '已查看'
                     WHEN 2 THEN '已录用' WHEN 3 THEN '已拒绝' END AS 状态,
       d.apply_remark AS 学生留言
FROM job_delivery d
JOIN job_info j ON j.job_id = d.job_id
JOIN student_info s ON s.student_id = d.student_id
WHERE d.ent_id = 8            -- 示例：星火教育
ORDER BY d.apply_time DESC;

-- 12. 未读消息与未读角标
SELECT msg_type AS 类型, COUNT(*) AS 未读条数
FROM sys_message
WHERE receiver_id = 18 AND is_read = 0
GROUP BY msg_type;

-- 13. 双向评价明细（管理端「评价查看」弹窗的数据来源）
SELECT ev.eval_id, j.title AS 岗位,
       fu.username AS 评价人, tu.username AS 被评价人,
       CASE ev.direction WHEN 1 THEN '学生评企业' ELSE '企业评学生' END AS 方向,
       ev.score AS 评分, ev.content AS 内容, ev.create_time AS 时间
FROM evaluation ev
JOIN job_delivery d ON d.delivery_id = ev.delivery_id
JOIN job_info j ON j.job_id = d.job_id
JOIN sys_user fu ON fu.user_id = ev.from_user_id
JOIN sys_user tu ON tu.user_id = ev.to_user_id
ORDER BY ev.create_time DESC;

-- ------------------------------------------------------------
-- 四、统计图表（仪表盘的三张图）
-- ------------------------------------------------------------

-- 14. 近 7 日趋势：stat_data 按天一行，缺失日期在 Java 侧沿用最近累计值
SELECT stat_date AS 日期, student_count AS 学生数, enterprise_count AS 企业数,
       job_count AS 岗位数, delivery_count AS 投递数, hire_count AS 录用数
FROM stat_data
WHERE stat_date BETWEEN DATE_SUB(CURDATE(), INTERVAL 6 DAY) AND CURDATE()
ORDER BY stat_date;

-- 15. 投递状态分布（环形图四个扇区）
SELECT
  CASE status WHEN 0 THEN '待查看' WHEN 1 THEN '已查看'
              WHEN 2 THEN '已录用' WHEN 3 THEN '已拒绝' END AS 状态,
  COUNT(*) AS 数量
FROM job_delivery
GROUP BY status
ORDER BY FIELD(status, 0, 1, 2, 3);

-- 16. 各分类在招岗位（条形图：宽度 = 当前值 / 最大值 × 100%）
SELECT IFNULL(category, '未分类') AS 类别, COUNT(*) AS 在招数量
FROM job_info
WHERE audit_status = 1 AND status = 1
GROUP BY IFNULL(category, '未分类')
ORDER BY 在招数量 DESC;

-- 17. 企业投递量 TOP5
SELECT e.ent_name AS 企业, COUNT(*) AS 收到投递数
FROM job_delivery d
JOIN enterprise_info e ON e.ent_id = d.ent_id
GROUP BY e.ent_id, e.ent_name
ORDER BY 收到投递数 DESC
LIMIT 5;

-- ------------------------------------------------------------
-- 五、检索与推荐（对应 RecommendService 的 SQL 侧预筛思路）
-- ------------------------------------------------------------

-- 18. 岗位检索：关键词命中标题 / 描述 / 标签，可叠加类别筛选
--     （示例关键词「活动」，示例类别空表示不限；参数为空时对应条件整段不拼进 SQL）
SELECT j.job_id, j.title, e.ent_name, j.salary, j.salary_unit, j.work_place, j.tag
FROM job_info j
JOIN enterprise_info e ON e.ent_id = j.ent_id
WHERE j.audit_status = 1 AND j.status = 1
  AND (j.title LIKE '%活动%' OR j.description LIKE '%活动%' OR j.tag LIKE '%活动%')
ORDER BY j.create_time DESC
LIMIT 20;

-- 19. 推荐候选集：先用标签 LIKE 预筛（等价于 Java 侧 St > 0 的岗位），
--     再在应用层按 0.7×标签 + 0.2×意向 + 0.1×薪酬 精确打分。
--     标签在库里是英文逗号分隔的字符串，这里的匹配是粗筛，最终以应用层集合运算为准。
SELECT j.job_id, j.title, j.tag, j.salary, j.salary_unit
FROM job_info j
WHERE j.audit_status = 1 AND j.status = 1
  AND EXISTS (
    SELECT 1 FROM student_info s
    WHERE s.user_id = 18
      AND j.tag REGEXP CONCAT('(^|,)(', REPLACE(s.skill_tags, ',', '|'), ')(,|$)')
  )
ORDER BY j.create_time DESC;

-- 20. 日薪折算校验：元/小时 ×6，元/天 不变，元/月 ÷22
SELECT job_id, title, salary, salary_unit,
       ROUND(CASE salary_unit WHEN 1 THEN salary * 6
                              WHEN 2 THEN salary
                              ELSE salary / 22 END, 2) AS 折算日薪
FROM job_info
WHERE audit_status = 1 AND status = 1
ORDER BY 折算日薪 DESC;

-- ------------------------------------------------------------
-- 六、数据一致性自查（交付前跑一遍）
-- ------------------------------------------------------------

-- 21. 有账号但没有档案的学生 / 企业
SELECT u.user_id, u.username, u.role
FROM sys_user u
LEFT JOIN student_info s ON s.user_id = u.user_id AND u.role = 1
LEFT JOIN enterprise_info e ON e.user_id = u.user_id AND u.role = 2
WHERE (u.role = 1 AND s.student_id IS NULL) OR (u.role = 2 AND e.ent_id IS NULL);

-- 22. 投递指向的岗位与学生必须存在
SELECT d.delivery_id
FROM job_delivery d
LEFT JOIN job_info j ON j.job_id = d.job_id
LEFT JOIN student_info s ON s.student_id = d.student_id
WHERE j.job_id IS NULL OR s.student_id IS NULL;

-- 23. 已录用但还没有评价的投递（用于核对评价入口是否漏掉）
SELECT d.delivery_id, d.job_id, d.student_id, d.handle_time
FROM job_delivery d
LEFT JOIN evaluation ev ON ev.delivery_id = d.delivery_id
WHERE d.status = 2 AND ev.eval_id IS NULL;

-- 24. 重复投递检查（同一学生对同一岗位应只有一条）
SELECT job_id, student_id, COUNT(*) AS 条数
FROM job_delivery
GROUP BY job_id, student_id
HAVING COUNT(*) > 1;

-- 25. 学生的重复学号 / 重复账号（唯一索引应保证查不到结果）
SELECT student_no, COUNT(*) FROM student_info GROUP BY student_no HAVING COUNT(*) > 1;
SELECT username, COUNT(*) FROM sys_user GROUP BY username HAVING COUNT(*) > 1;