# 星阅 StarRead · AI 资讯雷达（ai-news-radar）

JavaWeb + Vue 课程设计：后台定时从多个 RSS 源和 GitHub 抓取最新资讯存入 MySQL，前台提供浏览搜索、订阅收藏、热词趋势，以及「规则哨兵」自动通知。

> 设计文档（架构图 / 用例图 / ER 图 / 接口清单）见 `docs/`（注意：文档还是 v0.1 旧版，v0.2 待更新）

## 目录结构

```
ai-news-radar/
├── backend/          Spring Boot 4.2 后端（端口 8080）
├── frontend/         Vue 3 + Vite 前端（端口 5173）
├── db/
│   ├── schema.sql    9 张表的建表语句（对照 ER 图）
│   └── seed.sql      默认资讯源 + 5 条示例资讯（可选执行）
└── docs/             设计说明文档 + 三张图
```

## 技术栈

| 层 | 选型 |
| --- | --- |
| 后端 | Java 17 · Spring Boot 4.2.0 · Spring Web MVC · Spring Data JPA · Spring Security · MySQL 8 |
| 认证 | JWT（HS256，手写在 `security/JwtService.java`，24 小时过期）+ BCrypt |
| 前端 | Vue 3 · Vite 7 · Vue Router 4 · Pinia 3 · Element Plus 2 · Axios · ECharts 6（热词趋势图） |
| 抓取 | @Scheduled 定时任务 · RestClient · ROME 2.x（RSS 解析）· 按源代理（app-proxy） |

## 快速开始

环境要求：JDK 17、Maven 3.9+（IDEA 自带即可）、MySQL 8、Node.js 20.19+ / 22+。

**1. 建库**（二选一）

```bash
# 方式 A：执行建表脚本
mysql -u root -p < db/schema.sql
# 方式 B：只建库，后端启动时 ddl-auto=update 会自动建表
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS ai_news_radar DEFAULT CHARACTER SET utf8mb4;"
```

可选：`mysql -u root -p < db/seed.sql` 灌入默认资讯源和示例资讯（只跑一次，重复执行会重复插入源）。

**2. 配置数据库密码（用环境变量，不写进仓库）**

`application.yml` 里没有明文密码，读的是环境变量：

| 变量 | 是否必填 | 说明 |
| --- | --- | --- |
| `DB_PASSWORD` | 必填 | 你的 MySQL 密码 |
| `DB_USERNAME` | 可选 | 默认 root |

IDEA：右上角 Run 配置 → Edit Configurations → Environment variables 里填 `DB_PASSWORD=你的MySQL密码`。
命令行（PowerShell）：

```powershell
$env:DB_PASSWORD = "你的MySQL密码"
mvn spring-boot:run
```

**3. 启动后端**

IDEA 打开 `backend` 目录，运行 `com.newsradar.AiNewsRadarApplication`；或命令行：

```bash
cd backend
mvn spring-boot:run
```

浏览器打开 <http://localhost:8080/api/ping>，看到 `{"code":0,"message":"ok","data":"pong"}` 即成功。

**4. 启动前端**

```bash
cd frontend
npm install
npm run dev
```

打开 <http://localhost:5173>，先用管理员登录：**admin / admin123**（后端首次启动时自动创建，可在 application.yml 的 `app.admin` 修改），或点「去注册」注册一个普通用户。

## 已实现（v0.2：热词雷达 + 规则哨兵）

- **9 张表**：`user` / `source` / `article` / `subscription` / `favorite` / `fetch_log` + `keyword_stat`（热词统计）/ `rule`（规则哨兵）/ `notification`（站内通知）
- **抓取器**：`@Scheduled` 每天 08:00 抓启用的源（RSS 用 ROME 解析、GitHub 用 JSON 解析），按 `article.url` 去重，单源失败只写 `fetch_log`；管理员可手动触发
- **资讯**：列表（关键词 / 分类 / 来源 / 分页）、详情（浏览量 +1）、公开资讯源列表
- **用户功能**：订阅关键词、收藏、规则哨兵（条件命中 → 自动收藏 + 站内通知）、通知已读
- **热词雷达**：每天按标题统计关键词（中文走词典命中：内置热词表 + 订阅词；英文按单词），提供热词飙升榜（Top10 + 环比）和关键词 7 天趋势
- **管理端**：资讯源管理、手动触发抓取、抓取记录、用户列表 / 禁用启用、热词重算
- **前端**：资讯首页（筛选 + 列表 + 热词榜 + ECharts 趋势图）、资讯详情、我的（订阅 / 收藏 / 规则 / 通知）、管理后台（资讯源 / 抓取记录 / 用户）
- 统一响应 `{ code, message, data }` + 全局异常处理（400 / 401 / 403 / 404 / 409 / 500）；JWT 无状态鉴权

### 主要接口

| 方法 | 路径 | 说明 | 权限 |
| --- | --- | --- | --- |
| GET | `/api/articles` | 资讯列表（page / size / keyword / category / sourceId） | 公开 |
| GET | `/api/articles/{id}` | 资讯详情（浏览量 +1） | 公开 |
| GET | `/api/stats/hot?days=7` | 热词飙升榜 | 公开 |
| GET | `/api/stats/trend?keyword=AI&days=7` | 关键词趋势 | 公开 |
| GET | `/api/sources` | 启用的资讯源（筛选下拉） | 公开 |
| POST | `/api/auth/register` · `/api/auth/login` | 注册 / 登录 | 公开 |
| GET | `/api/auth/me` | 当前用户 | 登录 |
| GET / POST / DELETE | `/api/subscriptions` … | 我的订阅 | 登录 |
| GET / POST / DELETE | `/api/favorites` … | 我的收藏 | 登录 |
| GET / POST / PUT / DELETE | `/api/rules` … | 规则哨兵 | 登录 |
| GET / PUT | `/api/notifications` … | 站内通知 + 未读数 | 登录 |
| GET / POST / PUT | `/api/admin/sources` … | 资讯源管理 | 管理员 |
| POST | `/api/admin/fetch/run?sourceId=` | 手动触发抓取（不带参数抓全部） | 管理员 |
| GET | `/api/admin/fetch/logs` | 抓取记录（分页） | 管理员 |
| GET / PUT | `/api/admin/users` … | 用户管理（禁用 / 启用） | 管理员 |
| POST | `/api/admin/stats/recompute` | 重算今日热词（演示用） | 管理员 |

### 用 curl 自测

```bash
# 注册
curl -X POST http://localhost:8080/api/auth/register -H "Content-Type: application/json" -d "{\"username\":\"demo\",\"password\":\"123456\"}"
# 登录（返回里的 data.token 就是 JWT）
curl -X POST http://localhost:8080/api/auth/login -H "Content-Type: application/json" -d "{\"username\":\"demo\",\"password\":\"123456\"}"
# 带 token 访问
curl http://localhost:8080/api/auth/me -H "Authorization: Bearer <上一步的 token>"
# 管理员手动触发抓取（先登录 admin / admin123 拿 token）
curl -X POST http://localhost:8080/api/admin/fetch/run -H "Authorization: Bearer <admin 的 token>"
# 热词榜（公开）
curl http://localhost:8080/api/stats/hot?days=7
```

### 接口约定

- 统一返回：`{ "code": 0, "message": "ok", "data": ... }`，`code = 0` 表示成功
- 错误码：400 参数校验失败 / 401 未登录或密码错 / 403 无权限 / 404 接口不存在 / 409 冲突（如用户名已存在）/ 500 服务器错误
- 登录后：请求头带 `Authorization: Bearer <token>`

## 后端目录

```
backend/src/main/java/com/newsradar/
├── AiNewsRadarApplication.java   启动类（@EnableScheduling）
├── common/ApiResponse.java       统一响应体
├── config/                       SecurityConfig、DataInitializer
├── controller/                   Auth / Article / Subscription / Favorite / Rule / Notification / Stats / Source / Ping + Admin 4 个
├── dto/                          请求/响应对象
├── exception/                    BusinessException + 全局异常处理
├── model/                        9 个实体
├── repository/                   9 个 JPA Repository
├── security/                     JwtService（手写 HS256）, JwtAuthFilter
└── service/                      Auth / Article / Subscription / Favorite / Rule / Notification / Source / Fetch / KeywordStat
```

## 下一步

- 收尾：补充演示数据、答辩演示脚本、课程报告（对照 docs 设计文档）
- 可选加分：方向 3「GitHub 涨星雷达」（关注仓库 → 每日记录 star → 涨星榜 + 曲线）
- 文档：`docs/` 里的设计说明还是 v0.1（AI 摘要版），要按 v0.2 更新（热词雷达、规则哨兵、9 张表、新接口）

## 常见问题

- 启动报 `Access denied for user 'root'@'localhost'`：环境变量 `DB_PASSWORD` 没设或设错了（见「2. 配置数据库密码」）
- 表不存在：确认 `spring.jpa.hibernate.ddl-auto=update`，或先执行 `db/schema.sql`
- 前端一直 401：浏览器控制台清掉 `localStorage` 的 `token` / `user` 再重新登录
- 抓取 GitHub 源超时/失败：检查 `application.yml` 里 `app-proxy.port` 是不是你梯子的端口；国内 RSS 源不需要代理
- 热词榜是空的：热词在抓取完成后自动统计；也可以管理员调 `POST /api/admin/stats/recompute` 重算今天
