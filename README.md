# 校园兼职招聘系统（campus-job）

按《校园兼职招聘系统 总体设计与小组分工规格说明书（开发契约版 V1.0）》实现：

- **前端**：Vue 3.4 + Vite 5 + Element Plus + Pinia + Axios + ECharts，21 个页面，开发端口 5173，`/api` 代理到后端 8080。
- **后端**：Spring Boot 3 + MyBatis-Plus + MySQL 8，端口 8080，接口前缀 `/api`，覆盖说明书第 7 章 IF01–IF38 全部契约接口（另扩展 IF39 仪表盘聚合、IF40 系列仅供旧单文件原型页面使用）。
- **数据库**：`campus_job` 库，按说明书 5.3 建 9 张表。

> 界面视觉沿用成员 B 原型的规范：主色墨绿 `#2F7A6B`、深色侧栏 `#12312B`、白卡片 + 8–10px 圆角、20px 页标题、KPI 指标卡、语义色状态徽章、灰底白卡片表格。**技术栈按说明书要求落地为 Vue3 + Element Plus**，不再用单文件 HTML 作为交付入口。

## 一、运行形态

```
浏览器  http://localhost:5173/            Vue3 前端（Vite dev server，路由守卫按角色拦截）
   │
   ├── /student/**  /enterprise/**  /admin/**     三端页面，共用 AppShell（深色侧栏 + 顶栏）
   │
   └── /api/**  ──Vite proxy──▶  http://localhost:8080/api/**
                                 Spring Boot 接口（JWT 鉴权，JwtInterceptor）
                                     ↓
                              MySQL campus_job（9 张表）
```

生产构建：`npm run build` 产出 `frontend/dist/`，任意静态服务器托管即可（需把 `/api` 反向代理到 8080，且 history 路由回退到 `index.html`）。

## 二、目录结构

```
campus-job/
├── backend/                          Spring Boot 工程（端口 8080，接口前缀 /api）
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/campusjob/
│       │   ├── common/                    统一返回体、分页、异常、常量枚举、登录上下文
│       │   ├── config/                    JWT、拦截器、跨域、MyBatis-Plus、静态资源
│       │   ├── entity/ mapper/            9 张表实体与 Mapper
│       │   ├── dto/ vo/                   请求与响应对象
│       │   ├── service/                   业务服务（推荐算法、审核、统计、投递等）
│       │   └── controller/                契约接口控制器（IF01–IF38 + IF39）
│       └── resources/
│           ├── application.yml            端口、数据库、JWT、上传目录
│           └── sql/
│               ├── init.sql               唯一建库建表脚本（9 张表，对应第 5 章）
│               └── demo_seed.sql          可重复执行的演示数据（6 学生 / 5 企业 / 16 岗位 / 19 投递 / 6 评价 / 消息 / 公告）
├── frontend/                         ★ 交付用前端（Vue3 + Vite + Element Plus）
│   ├── vite.config.js               5173 端口，/api、/upload 代理到 8080
│   └── src/
│       ├── api/                     auth / user / student / enterprise / job / delivery / evaluation / message / notice / admin
│       ├── assets/global.css        主题变量（#2F7A6B 等）、卡片、KPI、岗位卡、空态、Element Plus 覆写
│       ├── components/              JobCard / StatusTag / PageTable / SearchBar / UploadImage / EmptyBox / MessageCenter
│       ├── layout/                  AppShell（深色侧栏 + 顶栏）、AuthLayout（登录注册分栏）、FrontLayout、AdminLayout
│       ├── router/index.js          21 条路由 + 角色守卫
│       ├── store/user.js            Pinia：token、角色、姓名、头像
│       ├── utils/                   request（拦截器 / 401 处理）、format、rules（手机号 / 邮箱 / 正数）
│       └── views/                   auth(3) / student(7) / enterprise(6) / admin(5) / common(1)
└── docs/                             课程设计报告、测试用例与缺陷清单、差异清单、迭代记录
```

## 三、环境要求

| 项目 | 要求 | 本机现状 |
| --- | --- | --- |
| JDK | 17 | 已安装（D:\Spring Boot\jdk-17.0.20.1） |
| Maven | 3.6+ | 已安装 3.6.1 |
| MySQL | 8.0 | 已安装 8.0.24，服务运行中（3306，root/123456） |
| Node.js | 18+ | 已安装，`frontend/node_modules` 已就绪 |

## 四、启动步骤

### 1. 建库建表（首次）

```bash
mysql -u root -p123456 < backend/src/main/resources/sql/init.sql
```

`init.sql` 会删除并重建 `campus_job` 库，按 5.3、5.4 节创建 9 张表与全部索引。**会清空已有数据**，重跑前请确认。

### 2. 灌入演示数据

```bash
mysql -u root -p123456 --default-character-set=utf8mb4 campus_job < backend/src/main/resources/sql/demo_seed.sql
```

脚本可重复执行：先删掉 13800000011–16 / 13900000001–05 这一批账号及其关联数据，再重新写入。

### 3. 启动后端（8080）

```bash
cd backend
mvn clean package -DskipTests
java -jar target/campus-job-backend-1.0.0.jar
```

约 20 秒就绪，看到 `Started CampusJobApplication` 即可。

### 4. 启动前端（5173）

```bash
cd frontend
npm install      # 首次
npm run dev
```

浏览器访问 **http://localhost:5173/** ，登录页提供三个「一键体验」按钮（学生 / 企业 / 管理员），密码均为 `123456`。

## 五、演示账号（密码均为 123456）

| 角色 | 账号 | 说明 |
| --- | --- | --- |
| 管理员 | admin | 预置账号，不开放注册 |
| 学生 | 13800000011 | 林小满（数学家教方向，简历完整，1 条录用记录） |
| 学生 | 13800000012 ~ 13800000015 | 陈宇 / 赵一诺 / 孙浩然 / 周雨桐，技能标签各异，用于推荐与投递演示 |
| 学生 | 13800000016 | 吴可，账号已被限制，用于演示封禁拦截 |
| 企业 | 13900000001 | 星火教育（已认证，3 个在招岗位） |
| 企业 | 13900000002 ~ 13900000003 | 美团优选黄石站 / 校园驿站服务中心（已认证，用于投递与评价演示） |
| 企业 | 13900000004 | 蓝鲸设计工作室（待认证，其 2 个岗位也在待审，用于演示企业审核） |
| 企业 | 13900000005 | 极客软件（已认证，1 个待审岗位） |

顺手可用的数据：16 个岗位（10 在招、3 待审核、1 已下架、2 已驳回）、19 条投递（四态齐全）、6 条评价、站内消息与 6 条公告。用脚本重灌后总数一致，个别状态条数可能与当前演示库相差 1–2 条。

> 工程内置的 `DataInitializer`（空库首次启动时触发）与本表是**同一套账号**：管理员 `admin`、学生 `13800000011/13800000016`、企业 `13900000001/13900000004`，密码均为 `123456`。不论用 SQL 脚本导入还是直接空库启动，登录名都一样。

## 六、页面清单（路由 ↔ 说明书页面编号）

| 端 | 路由 | 页面 |
| --- | --- | --- |
| 公共 | `/login`、`/register`、`/forget` | 登录（分栏品牌页）、注册、找回密码 |
| 学生 | `/student/home` | 首页：4 张 KPI + 推荐岗位（IF24）+ 平台公告 |
| 学生 | `/student/jobs`、`/student/job/:id` | 岗位广场（搜索 / 类别 / 薪酬排序 / 分页）、岗位详情 |
| 学生 | `/student/resume`、`/student/profile` | 我的简历（两列表单网格）、个人中心（改资料 / 改密码） |
| 学生 | `/student/delivery`、`/student/message` | 我的投递（状态筛选）、消息中心（列表式 + 未读标记） |
| 企业 | `/enterprise/home`、`/enterprise/jobs`、`/enterprise/job/edit` | 工作台（KPI + 最新投递）、岗位管理、发布 / 编辑岗位 |
| 企业 | `/enterprise/delivery`、`/enterprise/info`、`/enterprise/message` | 投递管理（查看 / 录用 / 驳回）、企业资料（资质重审）、消息中心 |
| 管理员 | `/admin/dashboard` | 仪表盘：KPI + 待办 + 近 7 日趋势 + 分布与排行 |
| 管理员 | `/admin/enterprise`、`/admin/job` | 企业资质审核、岗位审核（通过 / 驳回并填原因） |
| 管理员 | `/admin/user`、`/admin/notice` | 用户管理（限制 / 解除）、公告管理（草稿 / 发布） |
| 公共 | `/:pathMatch(.*)*` | 404 兜底 |

角色越权访问由 `router.beforeEach` 拦截并提示后跳回本角色首页；状态文字统一走 `StatusTag`（投递、审核、岗位、公告、消息类型、角色），避免各处自造颜色。

## 七、前端主题与样式约定

| 项 | 取值 / 约定 |
| --- | --- |
| 主色 | `#2F7A6B`（hover `#3A8B7A`，浅底 `#E8F3F0`），同时覆写 `--el-color-primary` 系列 |
| 侧栏 | 宽 220px，底色 `#12312B`，选中项墨绿渐变 + 浅绿描边，底部「数据来自 MySQL · 实时落库」 |
| 顶栏 | 56px，半透明白 + 毛玻璃，左侧「页面标题 · 副标题」，右侧消息按钮（未读角标）+ 用户胶囊 |
| 卡片 | 白底、1px `#E5E8EB` 描边、10px 圆角、`0 2px 8px rgba(31,35,41,.06)` 阴影 |
| 表格 | 表头灰底 `#F7F8FA`、行 hover `#F8FBFA`、无竖线 |
| 语义色 | 成功 `#2E9E6B`、警告 `#E6A23C`、危险 `#D9534F`、信息 `#3A7CA5`、紫 `#5B7BD5`（均配浅底） |
| 表单 | 页头 + 卡片内两列网格（`el-row/el-col :span="12"`），标签在输入框上方 |

## 八、接口覆盖

- 契约接口 IF01–IF38：全部实现（认证、用户、简历、岗位、企业资料、上传、消息、公告、投递、评价、推荐、各类审核、用户管理、统计），前端 `src/api/*.js` 一一对应。
- 扩展 IF39 `GET /api/admin/stat/dashboard`：仪表盘 KPI、待办、投递四态分布、分类在招计数、企业投递 TOP5。
- IF40 系列（`/api/proto/**`）：曾为早期单文件原型页提供数据适配层，**已于 2026-12-21 连同 8080 的单文件原型页一并移除**（原因：`bootstrap` 全量快照对任意登录用户开放、行级增删改缺少归属校验，属于越权风险）。契约接口 IF01–IF38 与 IF39 不受影响。

## 九、推荐算法说明

前端展示的匹配度**由后端计算**：学生首页调用 `GET /api/job/recommend?limit=8`（IF24），页面只渲染返回的 `matchScore`（0–1 小数，前端 ×100 展示为百分比）与 `matchTags`。算法与第 8 章一致：

- 标签相似度 `St`：学生 `skill_tags` 与岗位 `tag` 的杰卡德系数。
- 意向匹配度 `Si`：学生 `expect_job` 出现在岗位 `title` 或 `category` 中取 1，否则 0。
- 薪酬匹配度 `Ss = 1 − min(|期望日薪 − 岗位日薪| ÷ 期望日薪, 1)`；岗位日薪按 `salary_unit` 折算（元/小时 ×6、元/天 不变、元/月 ÷22）。
- 综合分 `Score = 0.7 × St + 0.2 × Si + 0.1 × Ss`，降序取前 N 条。

## 十、已知约定与注意事项

1. 不建物理外键，关联关系由 Service 校验；删除以状态位为主，唯一硬删除是管理员删除公告、企业删除岗位。
2. 验证码固定 `123456`，仅用于课程演示；密码在库里统一 BCrypt，接口不回传密码。
3. 图片存后端启动目录 `upload/`，通过 `/upload/**` 静态映射访问；单张不超过 5MB，类型白名单 jpg/jpeg/png/gif/webp。
4. 令牌有效期 24 小时，过期后前端提示「登录已过期」并回到登录页；`/api/admin/**` 额外校验 `role = 3`。
5. `evaluation` 唯一索引为 `uk_delivery_direction(delivery_id, direction)`，学生评企业、企业评学生各一次。
6. 文档没有的功能未在界面出现，避免「有按钮无表列」：收藏、浏览量、评价屏蔽、投递撤回、公告置顶、企业行业/规模/Logo、可出勤时段、岗位详情举报。
7. 公告分草稿 / 发布（`sys_notice.status`），草稿只有管理员可见；岗位状态由 `audit_status` + `status` 两列推导。
8. 前端页面由 Vite 开发服务器托管、`/api` 代理到 8080，因此不存在跨域问题；换后端端口只需改 `vite.config.js` 的 proxy。

## 十一、验收路径（5 分钟演示）

1. 打开 http://localhost:5173/ →「学生 13800000011」一键登录 → 首页 4 张 KPI 与推荐岗位（含匹配度徽章）→ 点开岗位详情 → 立即投递。
2. 「我的投递」核对状态（待查看 / 已查看 / 已录用 / 不合适）→「我的简历」核对姓名、学号、学院、技能标签、期望日薪 →「消息中心」查看并标记已读。
3. 退出 →「企业 13900000001」登录 → 工作台 KPI → 发布岗位（进入待审核）→ 投递管理「录用」并「评价学生」。
4. 退出 →「管理员 admin」登录 → 仪表盘 KPI / 趋势 → 岗位审核（通过一个、驳回一个并填原因）→ 用户管理限制账号 → 公告管理「存草稿」再「发布」。
5. 回到学生账号：消息中心收到审核结果与驳回原因，首页公告只有已发布的那条；草稿公告不可见。

## 十二、交付文档

| 文件 | 内容 |
| --- | --- |
| `docs/校园兼职招聘系统-课程设计报告.docx` | 需求分析、系统设计（架构/数据库/接口/页面）、推荐算法设计与实测、测试结论、部署与总结 |
| `docs/校园兼职招聘系统-测试用例与缺陷清单.xlsx` | 「测试用例」71 条、「缺陷清单」7 条、「表单校验规则」16 条 |
| `docs/界面与接口迭代记录.md` | 三轮迭代记录（Vue 初版 → 单文件原型对接 → 按说明书回归 Vue3 + Element Plus） |
| `docs/原型与规格说明书差异清单.md` | 成员 B 原型与说明书的 C01–C35 差异表及整改结果 |