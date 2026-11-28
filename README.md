# 中南民族大学 ICPC 协会实验室管理系统

依据《ICPC实验室管理系统需求分析说明书》V1.0 实现的 Web 管理系统，覆盖协会管理、知识题库、训练打卡、寒暑假集训、校赛与 XCPC 赛事、组队、公告消息、统计报表和系统管理。系统为前后端一体的单体应用：Spring Boot 提供 REST API，内置原生单页前端（无 CDN、无 Node 构建依赖），MySQL 作为持久化数据库。

## 技术栈

| 层 | 选型 |
| --- | --- |
| 语言/构建 | Java 17、Maven 3.9+ |
| 框架 | Spring Boot 3.5.16、Spring MVC、Spring Data JPA |
| 数据库 | MySQL 8.0（Hibernate 自动建表，首次启动自动初始化演示数据） |
| 鉴权 | 自建 Session 认证 + PBKDF2 密码哈希 + RBAC 模块权限 |
| 报表 | Apache POI 导出 Excel |
| 前端 | 原生 HTML/CSS/JavaScript 单页应用（hash 路由、动态表单） |

## 快速开始

### 1. 准备环境

- JDK 17 及以上
- Maven 3.9 及以上
- MySQL 8.0（本机即可，无需手工建库；JDBC URL 已带 `createDatabaseIfNotExist=true`）

### 2. 配置数据库

默认连接 `127.0.0.1:3306`、用户 `root`、密码 `xyw0509xyw`、数据库 `icpc_lab`（可随环境变量覆盖）。

| 变量 | 默认值 | 说明 |
| --- | --- | --- |
| `DB_HOST` | 127.0.0.1 | MySQL 地址 |
| `DB_PORT` | 3306 | MySQL 端口 |
| `DB_NAME` | icpc_lab | 数据库名（不存在会自动创建） |
| `DB_USER` | root | 用户名 |
| `DB_PASSWORD` | xyw0509xyw | 密码 |
| `SERVER_PORT` | 8080 | 应用端口 |

例如：`DB_PASSWORD=其他密码 mvn spring-boot:run`

### 3. 构建与启动

```bash
mvn clean package -DskipTests
java -jar target/icpc-lab.jar
```

Windows 可直接双击 `start.bat`，Linux/macOS 运行 `./start.sh`。

启动后访问 <http://localhost:8080>，使用下方演示账号登录。首次启动会自动建表并写入演示数据（12 名会员、4 个部门、4 支队伍、5 场赛事、题库、训练任务、财务与公告等）。

### 4. 演示账号（密码均为 `123456`）

| 账号 | 角色 | 说明 |
| --- | --- | --- |
| admin | 系统管理员 | 全部权限，仅管理员可进入系统管理 |
| president | 会长 | 全业务管理，含财务双审批、换届选举 |
| vice_president | 副会长 | 协助会长管理 |
| minister | 部长 | 本部门业务与审批 |
| deputy_minister | 副部长 | 本部门业务 |
| staff | 干事 | 录入、统计、上传、发布 |
| lab01 | 竞赛实验室成员 | 本人训练、打卡、组队、报名 |
| member01/02/03 | 正式会员 | 公开资源与本人数据 |
| observer01 | 观察会员 | 观察期训练与考核 |
| advisor | 指导老师 | 全局查看、财务与赛事审批 |

## 功能范围

- **协会管理**：入会申请与面试审核、会员档案、转部/退会/除名、学期注册与自动考核（完成率 ≥60% 且出勤率 ≥50% 合格，不合格转观察名单）、出勤预警、组织架构树、换届选举（候选人、投票、得票率 >50% 当选）、章程版本、奖惩、财务（单笔 >500 元会长 + 指导老师双审批、学期汇总、公示）、资产、活动（策划→审批→报名→签到→总结）。
- **知识与题库**：知识点树（4 档难度）、题目（6 级难度、外部 OJ 链接）、题解、题单组卷。
- **训练**：基础/强化/冲刺计划、周/日任务、打卡（完成/请假/缺勤，记录时长与题数）、个人统计、观察会员资格判定（≥8 次且每次 ≥90 分钟）、模拟赛记录（每周 <3 次预警）。
- **集训与赛事**：寒假/暑假集训名单与日程；校赛；蓝桥杯等非 XCPC 赛事；XCPC 三场网络预选赛成绩、ICPC 交叉排名、综合排名与赛站名额分配；成绩归档。
- **组队**：三人一队、能力五维评估、互补组队推荐、队伍档案公示、调整留痕。
- **公告与消息**：置顶、定时发布、按全体/部门/队伍/角色/个人定向、已读未读、待办汇总。
- **统计报表**：首页看板（会员结构、部门分布、财务、近 7 日打卡、待审批、公告）、个人/部门统计、Excel 导出（会员、财务、训练、成绩、队伍、考勤）。
- **系统管理**：账号 CRUD、重置密码、启停、RBAC 权限、数据字典、系统参数、操作审计日志、数据库备份。

## 目录结构

```
src/main/java/cn/scuec/icpc/
├── common/        统一响应、分页、异常、审计基类
├── config/        Web 配置、演示数据初始化
├── controller/    REST 接口（认证、通用 CRUD、各业务流程、报表、系统管理）
├── dto/           请求/响应对象
├── entity/        41 个 JPA 实体（数据库表）
├── repository/    Spring Data JPA 仓库
├── security/      会话认证、RBAC、密码哈希、审计拦截器
└── service/       业务服务（通用 CRUD 引擎、会员流转、财务、训练、组队、选举等）
src/main/resources/
├── application.yml
└── static/        内置单页前端（index.html + assets/app.js + assets/style.css）
```

## 接口约定

- 统一响应：`{ "code": 0, "message": "ok", "data": ... }`；业务异常返回 HTTP 400 与 `{ code, message }`；未登录 401；无权限 403。
- 通用 CRUD：`GET/POST /api/crud/{entity}`、`GET/PUT/DELETE /api/crud/{entity}/{id}`，支持 `page`、`size`、`keyword` 及等值过滤参数。
- 元数据：`GET /api/meta/entities`、`GET /api/meta/schema/{entity}`，前端据此动态渲染表格与表单。
- 认证：`POST /api/auth/login`、`POST /api/auth/logout`、`GET /api/auth/me`、`POST /api/auth/change-password`。
- 业务接口前缀：`/api/member-flow`、`/api/finance`、`/api/activities`、`/api/training`、`/api/elections`、`/api/teams`、`/api/contests`、`/api/announcements`、`/api/notifications`、`/api/todos`、`/api/dashboard`、`/api/reports`、`/api/system`。

## 部署与运维

- 上传文件保存在运行目录 `./uploads`，通过 `/uploads/**` 访问。
- 备份：系统管理 → 数据备份调用本机 `mysqldump` 生成 `./backups/icpc_lab_时间戳.sql`；需保证 `mysqldump` 在 PATH 或默认安装路径。
- 修改表结构由 JPA `ddl-auto=update` 自动同步；生产环境建议改为 `validate` 并配合 SQL 迁移。
- 重置演示数据：删除数据库 `icpc_lab` 后重启应用即可重新初始化。

## 说明

- 需求中 MBTI（3.14）与个性化推荐（3.15）标注为 P2 后续能力，本版本未实现。
- 页面为桌面/移动自适应布局，主要流程操作不超过 3 步；报表与看板均走分页/索引查询。
