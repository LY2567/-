# 爪伴 · 校园宠物假期寄养与代喂撮合平台

面向本校假期离校学生的宠物寄养 / 上门代喂撮合系统。把一次「QQ 群里喊人帮忙」的口头托付，变成一笔**有认证、有托管、有过程记录、可追溯**的交易。

核心闭环：

> 发布需求 → 寄养人申请 → 主人选定 → 托管付款 → 每日打卡 → 异常上报 → 交接确认 → 结算评价

![登录页](screenshots/01-login.png)

## 一、项目简介

| 痛点 | 平台的解法 |
| --- | --- |
| 假期宿舍不能养宠、公共交通带不走，宠物只能托付他人 | 用「寄养 / 上门代喂」两种模式撮合，起止日期、单价、特殊要求一次写清 |
| 托付发生在 QQ 群、闲鱼，靠一句「帮个忙」，没有资质也没有过程 | 寄养人实名认证 + 居住证明，服务期每天打卡留照片 |
| 真出状况（不吃、走失、生病）双方各执一词，没有证据链 | 异常上报即挂起订单，24 小时未处理自动升级管理员仲裁 |
| 先给钱怕跑路、后给钱怕赖账 | 托管付款：钱先冻结在平台，交接完成后按实际天数结算 |

**合规边界**：宿舍禁养是硬规定。平台把「寄养」定位为寄养人自有住处（多为校外租房）承担；「上门代喂」只发生在上门投喂、清理、遛狗，当天离开，不改变宠物饲养地点。

### 页面预览

| 工作台 | 需求大厅 |
| --- | --- |
| ![工作台](screenshots/02-owner-home.png) | ![需求大厅](screenshots/04-hall.png) |

| 需求详情（主人视角） | 订单详情（打卡 / 时间轴） |
| --- | --- |
| ![需求详情](screenshots/06-demand-detail.png) | ![订单详情](screenshots/08-order-detail.png) |

| 寄养人订单视角 | 管理端经营看板 |
| --- | --- |
| ![寄养人订单](screenshots/11-sitter-order-detail.png) | ![经营看板](screenshots/12-admin-dashboard.png) |

更多截图见 [`screenshots/`](screenshots/)。

## 二、角色与权限

| 角色 | 能做什么 | 数据边界（越权会被后端拦截） |
| --- | --- | --- |
| 宠物主人 `OWNER` | 宠物档案增删改查、发布需求、查看申请、选定寄养人、托管付款、查看打卡、处置异常、确认交接与结算、评价 | 只能看自己的宠物、自己发布的需求、自己名下的订单与打卡 |
| 寄养人 `SITTER` | 提交认证、浏览需求、提交申请、接单后每日打卡、上报异常、确认送宠、查看结算与评价 | 未接单前看不到联系方式；接单后只能看本单的宠物与打卡 |
| 管理员 `ADMIN` | 认证审核、异常仲裁、用户封禁、经营看板 | 审核与仲裁操作留痕（`handler_id` + 处理时间） |

权限不是靠前端隐藏按钮：`@RequireRole` 注解 + `JwtInterceptor` 在进入 Controller 前校验角色，Service 层再做数据归属校验，越权请求返回 `403`。

> 演示：用寄养人账号直接调 `POST /api/demands`，返回 `{"code":403,"message":"当前账号无权执行该操作"}`。

## 三、技术栈

| 层 | 选型 |
| --- | --- |
| 后端 | Spring Boot 4.1.1 · Java 21 · Spring Data JPA（Hibernate 7） · Jakarta Validation |
| 数据库 | MySQL 8.0（utf8mb4） · HikariCP |
| 认证 | 自实现 HS256 JWT（无三方 JWT 库） + `spring-security-crypto` 的 BCrypt |
| 前端 | Vue 3.5 · Vite 7 · Vue Router 4 · Pinia 3 · Element Plus 2 · Axios · ECharts 5 |
| 部署 | Maven 打包 · Nginx 静态托管 · Docker Compose（MySQL + 后端 + 前端） |

> 持久层说明：选题方案骨架里写的是 MyBatis-Plus，实际实现选择了 Spring Data JPA。原因是 MyBatis-Plus 3.5.x 依赖的 mybatis-spring 3.x 面向 Spring 6，与本项目使用的 Spring Boot 4 / Spring Framework 7 存在兼容风险；JPA 是 Boot 4 官方默认支持方案，同样能覆盖条件更新、悲观锁、唯一约束冲突等本项目的关键点。

## 四、目录结构

```
pet-boarding-platform/
├── backend/                     Spring Boot 后端
│   ├── src/main/java/com/campus/pet/
│   │   ├── common/              统一返回、异常、JWT、拦截器、状态常量
│   │   ├── controller/          REST 接口（10 个）
│   │   ├── dto/                 请求 / 响应对象
│   │   ├── entity/              11 张表的实体
│   │   ├── repository/          Spring Data JPA 仓储
│   │   └── service/             业务、撮合、结算、定时任务、演示数据
│   ├── src/main/resources/
│   │   ├── application.yml
│   │   └── application-docker.yml
│   ├── Dockerfile
│   └── pom.xml
├── frontend/                    Vue 3 前端
│   ├── src/
│   │   ├── api/                 Axios 封装与全部接口
│   │   ├── components/          PetAvatar / StatusPill / ImageUploader
│   │   ├── layouts/             侧边栏 + 顶栏布局
│   │   ├── router/              路由与角色守卫
│   │   ├── stores/              Pinia 登录态
│   │   ├── styles/              设计变量与全局样式
│   │   ├── utils/               枚举、格式化
│   │   └── views/               14 个页面（含管理端）
│   ├── Dockerfile
│   ├── nginx.conf
│   └── vite.config.js
├── sql/init.sql                 建库建表 + 演示数据（可直接执行）
├── screenshots/                 运行截图
├── docs/演示与答辩指引.md
├── docker-compose.yml
└── README.md
```

## 五、快速开始

### 1. 环境要求

- JDK 21、Maven 3.9+
- MySQL 8.0+
- Node.js 20.19+ / 22.12+（Vite 7 要求），推荐 pnpm 或 npm

### 2. 一键启动（Windows 本机，推荐）

如果不想每次敲命令，直接双击项目根目录的 **`start-local.cmd`**：

- 自动检查并启动 MySQL（3306）、后端（8080）、前端（5173），就绪后自动打开浏览器；
- 日志写在 `logs/` 目录，前端起不来时先看 `logs/frontend.out.log`；
- 停止服务双击 **`stop-local.cmd`**。

脚本里的 JDK / Maven / MySQL / Node 路径写在 `start-local.ps1` 顶部，换一台电脑使用时按实际情况修改。

### 3. 初始化数据库

```bash
mysql -uroot -p < sql/init.sql
```

脚本会创建 `pet_boarding` 库、11 张表，并写入演示数据（5 个账号、3 只宠物、4 条需求、1 条已完成订单、1 条服务中订单、打卡、评价与钱包流水）。

> 默认数据库账号是 `root / 123456`，如不同请修改 `backend/src/main/resources/application.yml` 中的 `spring.datasource.username/password`。
> 也可以只建库不导数据，后端首次启动会通过 `DemoDataSeeder` 自动写入同样的演示数据。

### 4. 启动后端

```bash
cd backend
mvn spring-boot:run
```

后端地址 `http://localhost:8080`，上传目录默认 `backend/uploads/`，通过 `/files/**` 静态映射访问。

### 5. 启动前端

```bash
cd frontend
npm install         # 推荐，开箱即用
npm run dev
```

访问 `http://localhost:5173`。开发服务器已把 `/api` 与 `/files` 代理到 `8080`。

> 注意：`8080` 是后端 API 端口，直接打开会看到「后端服务已启动」的说明页，点页面上的按钮即可跳到前端；真正的系统页面在 `5173`。
> 如果要在手机 / 平板上访问，请使用电脑的局域网 IP（如 `http://192.168.x.x:5173`），并确保防火墙放行 5173 端口。

> 也可以使用 pnpm：`pnpm install && pnpm dev`。若 pnpm 提示 `Ignored build scripts: esbuild`，执行 `pnpm approve-builds` 并选中 esbuild（或直接用 npm）。

### 6. 测试账号

| 角色 | 用户名 | 密码 | 说明 |
| --- | --- | --- | --- |
| 宠物主人 | `owner` | `123456` | 林小满，3 只宠物、4 条需求、2 笔订单 |
| 寄养人 | `sitter` | `123456` | 陈屿，已认证，信用分 96，有 1 条服务中订单 |
| 寄养人 | `sitter2` | `123456` | 周晴，已认证，已申请「布丁」的寄养需求 |
| 寄养人 | `sitter3` | `123456` | 苏禾，认证待审核（用于管理员审核演示） |
| 管理员 | `admin` | `123456` | 平台管理员 |

## 六、Docker 一键启动

```bash
docker compose up -d --build
```

| 服务 | 地址 |
| --- | --- |
| 前端 | http://localhost:8081 |
| 后端 API | http://localhost:8080 |
| MySQL | localhost:3306（pet / pet123456） |

`sql/init.sql` 会挂载到 MySQL 的 `/docker-entrypoint-initdb.d/`，首次启动自动建表与写入演示数据；上传图片保存在 `upload-data` 卷。

## 七、业务状态机

订单是主流程，状态流转全部写在 Service 层（不靠前端隐藏按钮）：

```
PENDING_PAY 待付款
   │ 主人托管支付（冻结钱包余额）
   ▼
  PAID 已托管
   │ 到达开始日 / 主人手动开始
   ▼
BOARDING 服务中 ──寄养人上报异常──▶ ABNORMAL 异常挂起
   │                                   │ 主人 / 管理员处置
   │                                   ├─ 继续服务 → BOARDING
   │                                   └─ 提前结束 → HANDOVER（按实际天数）
   │ 寄养人送宠 + 主人接宠（各附现状照片）
   ▼
HANDOVER 待交接
   │ 主人确认完成（解冻、退款、入账、抽成）
   ▼
COMPLETED 已完成 / EARLY_ENDED 提前结束
```

需求单：`PUBLISHED → MATCHED`（选定后锁定），未选定前可 `CANCELLED`。

| 关键动作 | 后端校验 |
| --- | --- |
| 选定寄养人 | 条件更新 `UPDATE demand SET status='MATCHED' WHERE status='PUBLISHED' AND expire_at > NOW()`；`uk(demand_id)` 兜底；其余申请置 `REJECTED` |
| 托管支付 | 行锁订单；钱包余额校验；冻结金额并写 `FREEZE` 流水 |
| 每日打卡 | 必须本人、订单处于 `BOARDING`、日期在服务期内；`uk(order_id, log_date)`；重复提交走补卡，每单限 1 次 |
| 异常上报 | 只有本单寄养人；订单转 `ABNORMAL`，此时打卡 / 交接等写操作全部拒绝 |
| 交接 | 先寄养人 `SEND`、再主人 `RECEIVE`，两次都必须上传现状照片 |
| 结算 | 行锁 + 幂等流水：按实际天数计算，多退少补，平台抽成 8%，状态改为 `COMPLETED` 或 `EARLY_ENDED` |
| 评价 | 仅订单双方、结算后、每单每人一次（`uk(order_id, from_user_id)`） |

## 八、数据库设计

统一约定：主键 `BIGINT` 自增，金额 `DECIMAL(10,2)`，时间 `DATETIME(6)`，状态存英文枚举字符串，字符集 `utf8mb4`。

| 表 | 作用 | 关键约束 |
| --- | --- | --- |
| `user` | 账号 | `username`、`phone` 唯一；BCrypt 密码；`role`、`status` |
| `sitter_profile` | 寄养人认证 | `user_id` 唯一；居住情况、可接宠物、经验、审核状态、信用分、接单数 |
| `pet` | 宠物档案 | 归属主人；品种、生日、体重、疫苗、绝育、过敏、用药、性格标签 |
| `demand` | 需求单 | `demand_no` 唯一；模式、宠物、起止日期、单价、状态、申请截止时间 |
| `application` | 申请 | `uk(demand_id, sitter_id)` 防重复申请 |
| `boarding_order` | 托管订单 | `uk(demand_id)` 一需求一单；`uk(order_no)`；三个主体 id；金额与状态；`@Version` 乐观锁 |
| `daily_log` | 每日打卡 | `uk(order_id, log_date)` 一天一条；`is_makeup` 标记补卡 |
| `abnormal_report` | 异常上报 | 类型、描述、照片、状态（PENDING / HANDLED / ESCALATED）、处理人与时间 |
| `wallet` / `wallet_txn` | 钱包与流水 | `wallet.user_id` 唯一；流水类型 FREEZE / UNFREEZE / REFUND / INCOME / SERVICE_FEE / RECHARGE / WITHDRAW |
| `review` | 双向评价 | `uk(order_id, from_user_id)` 防重复评价 |

`sql/init.sql` 中的建表语句即真实运行后的 schema（由数据库反向导出），可直接对照。

## 九、接口清单

统一返回体 `{ code, message, data }`，分页返回 `{ total, list, page, size }`；除注册登录外都需要 `Authorization: Bearer <token>`。

| 方法 | 路径 | 说明 | 角色 |
| --- | --- | --- | --- |
| POST | `/api/auth/register` · `/api/auth/login` | 注册（学生）、登录发 JWT | 公开 |
| GET / PUT | `/api/auth/me` | 当前用户与资料 | 登录 |
| POST | `/api/sitter/apply` | 提交 / 修改寄养人认证 | 寄养人 |
| GET | `/api/sitter/me` | 我的认证资料 | 寄养人 |
| GET / POST | `/api/pets` | 我的宠物列表 / 新增 | 主人 |
| GET / PUT / DELETE | `/api/pets/{id}` | 宠物档案详情 / 修改 / 删除 | 主人 |
| POST | `/api/demands` | 发布需求 | 主人 |
| GET | `/api/demands` | 需求大厅：模式、宠物类型、日期、价格、分页 | 登录 |
| GET | `/api/demands/mine` | 我的发布 | 主人 |
| GET | `/api/demands/{id}` | 需求详情（主人可见申请人列表） | 登录 |
| POST | `/api/demands/{id}/applications` | 提交申请 | 寄养人 |
| POST | `/api/demands/{id}/cancel` | 取消需求 | 主人 |
| GET | `/api/applications/mine` | 我的申请 | 寄养人 |
| POST | `/api/applications/{id}/select` | 选定并生成订单（事务） | 主人 |
| GET | `/api/orders` | 我的订单分页（按角色） | 登录 |
| GET | `/api/orders/{id}` | 订单详情：时间轴、打卡、异常、评价、可执行动作 | 双方 / 管理员 |
| POST | `/api/orders/{id}/pay` | 托管支付（冻结） | 主人 |
| POST | `/api/orders/{id}/start` | 开始服务 | 主人 |
| POST | `/api/orders/{id}/logs` | 提交打卡 / 补卡 | 寄养人 |
| POST | `/api/orders/{id}/abnormal` | 上报异常 | 寄养人 |
| POST | `/api/orders/{id}/abnormal/handle` | 处置异常：继续 / 提前结束 | 主人 |
| POST | `/api/orders/{id}/handover` | 送宠 / 接宠交接 | 双方 |
| POST | `/api/orders/{id}/finish` | 确认完成并结算 | 主人 |
| POST | `/api/orders/{id}/review` | 双向评价 | 双方 |
| GET | `/api/wallet` · `/api/wallet/txns` | 钱包、流水分页 | 登录 |
| POST | `/api/wallet/recharge` · `/withdraw` | 模拟充值 / 提现 | 登录 |
| GET | `/api/reviews/received` | 我收到的评价 | 登录 |
| GET | `/api/admin/sitters` | 认证列表（按状态） | 管理员 |
| POST | `/api/admin/sitters/{userId}/audit` | 认证通过 / 驳回 | 管理员 |
| GET | `/api/admin/stats/overview` | 看板：订单量、托管额、打卡及时率、异常率、趋势 | 管理员 |
| GET | `/api/admin/users` · POST `/api/admin/users/{id}/status` | 用户列表 / 封禁解封 | 管理员 |
| GET | `/api/admin/abnormals` | 异常仲裁队列 | 管理员 |
| GET | `/api/admin/orders` | 全量订单 | 管理员 |
| POST | `/api/admin/orders/{id}/arbitrate` | 管理员仲裁 | 管理员 |
| POST | `/api/files/upload` | 图片上传（jpg/png/webp/gif，≤5MB） | 登录 |

## 十、三个关键实现

### 1. 撮合选定：一个事务里「锁需求 + 拒他人 + 建订单」

```java
@Transactional
public OrderVO.Item select(Long applicationId) {
    // 1) 条件更新推进需求状态，天然防重复选定与并发重复提交
    int matched = demandRepository.match(demand.getId(), ownerId, LocalDateTime.now());
    if (matched == 0) throw new BizException(409, "该需求已被选定、已过期或已关闭");

    // 2) 当前申请置为已选定，其余申请统一拒绝
    int selected = applicationRepository.markSelected(applicationId);
    if (selected == 0) throw new BizException(409, "该申请已被处理，请刷新后重试");
    applicationRepository.rejectOthers(demand.getId(), applicationId);

    // 3) 生成订单：boarding_order 上 uk(demand_id) 兜底，重复插入直接失败
    return assembler.orderItem(orderService.createByApplication(application, demand));
}
```

### 2. 每日打卡：唯一键实现「当天一条 + 限次补卡」

```java
DailyLog existing = dailyLogRepository.findByOrderIdAndLogDate(orderId, date).orElse(null);
if (existing != null) {
    if (Boolean.TRUE.equals(existing.getMakeup())) throw new BizException(409, "该日期已补卡过");
    if (dailyLogRepository.countByOrderIdAndMakeupTrue(orderId) >= 1)
        throw new BizException(409, "每单只能补卡 1 次");
    fillLog(existing, req, date);
    existing.setMakeup(true);   // 补卡标记
    return assembler.logItem(dailyLogRepository.save(existing));
}
// 新打卡依赖 uk(order_id, log_date)，并发重复提交会抛 DuplicateKeyException
```

另有定时任务每天 21:00 扫描服务中但当天未打卡的订单并输出提醒日志。

### 3. 结算：一个事务里解冻、退款、入账、抽成、改状态

```java
BigDecimal pay = unitPrice × actualDays + extraFee;
BigDecimal fee = pay × 8%;
walletService.releaseFrozen(ownerId, amount);            // 释放托管冻结
walletService.refund(ownerId, amount - pay);             // 提前结束退回差额
walletService.income(sitterId, pay);                     // 寄养人收入
walletService.serviceFee(sitterId, fee);                 // 平台服务费
order.setStatus(actualDays < days ? EARLY_ENDED : COMPLETED);
```

订单行使用 `@Lock(PESSIMISTIC_WRITE)`，避免双方同时点「确认完成」造成重复结算；流水配合 `uk(order_id, type)` 之类幂等约束与状态门禁。

## 十一、加分项对照

| 加分项 | 本项目落点 | 演示动作 |
| --- | --- | --- |
| ① RBAC 权限鉴权 | 三角色 + JWT 拦截器 + `@RequireRole` + 数据归属校验 | 用寄养人账号调主人接口，返回 403 |
| ② 多条件搜索分页 | 模式 + 宠物类型 + 日期区间 + 价格区间 + MySQL 分页 | 组合筛选后翻页看结果变化 |
| ③ 图片上传预览 | 宠物照、打卡照、交接照、认证凭证，UUID 重命名 + 日期目录 + 静态映射 | 上传后刷新仍可预览；打卡照片时间轴展示 |
| ④ 数据可视化看板 | 近 7 天订单趋势、托管额、宠物类型占比、状态分布、打卡及时率、异常率 | 图表数值与订单列表对账 |
| ⑤ 特色业务创新 | 托管资金 + 每日打卡 + 异常挂起与超时升级仲裁 | 现场打卡、上报异常，看订单挂起与处置 |
| ⑥ 容器化部署 | docker compose 起 MySQL + 后端 + Nginx 前端 | 一条命令启动，打开页面 |

## 十二、答辩演示脚本（5 分钟）

1. **管理员**登录 → 认证审核 → 通过「苏禾」的待审认证。
2. **主人**登录 → 需求大厅 → 打开「布丁」需求，看到周晴的申请与信用分；再发布一条新需求（实时算总价）。
3. **寄养人**登录 → 大厅 → 申请刚发布的需求 → 我的申请里看到「待选定」。
4. 切回**主人** → 我的发布 → 选定寄养人 → 自动生成订单 → 托管支付（钱包余额减少、冻结增加）。
5. 切**寄养人** → 订单 → 今日打卡（勾选喂食/遛狗、上传照片）；再上报一次异常。
6. 切**主人** → 订单显示「异常挂起」→ 处置为继续服务。
7. **寄养人**送宠交接（上传照片）→ **主人**接宠确认 → 确认完成并结算 → 双方评价。
8. **管理员**看板 → 订单量、托管额、打卡及时率、异常率与刚才的操作对得上。

详细问答见 [`docs/演示与答辩指引.md`](docs/演示与答辩指引.md)。

## 十三、实现说明与边界

- **图片存储**：本地 `uploads/` 按 `yyyy/MM/dd` 分目录、UUID 重命名，静态映射 `/files/**`；限制类型与 5MB 大小。生产环境应替换为对象存储 + 签名 URL。
- **打卡照片防作弊**：无法完全保证，只能提高成本：服务端时间戳、限制当日上传、管理员抽查、异常率高的账号降权。这是真实边界，答辩时主动说明比硬吹更加分。
- **JWT**：HS256 自实现，载荷含 `sub/username/role/exp`；密钥在 `application.yml`，生产环境应改为环境变量。
- **密码**：BCrypt（`spring-security-crypto`），数据库只存哈希。
- **演示支付**：钱包余额与充值 / 提现均为模拟，不对接真实支付渠道。
- **管理端留痕**：认证审核记录 `auditedAt / auditRemark`，异常处置记录 `handlerId / handledAt / handleAction`。

## 十四、常见问题

| 问题 | 处理 |
| --- | --- |
| 昨天还能打开，今天打不开了 | 后台服务被关闭或电脑重启了。双击 `start-local.cmd` 重新启动，等待浏览器自动打开 |
| 页面能打开，但登录提示网络错误 / 一直转圈 | 后端（8080）没有启动。双击 `start-local.cmd` 等它显示 Ready；仍失败查看 `logs\backend.err.log` |
| 启动报 `Unknown database 'pet_boarding'` | 先执行 `sql/init.sql`，或手动 `CREATE DATABASE pet_boarding` |
| 启动报 schema 校验失败 | 确认已导入 `sql/init.sql`；或把 `application.yml` 的 `ddl-auto` 改为 `update` 让 Hibernate 自动建表 |
| 登录提示用户名或密码错误 | 演示账号密码均为 `123456`；若改过数据库请重新导入 init.sql |
| 前端 401 后不断跳登录 | 清理浏览器 `localStorage` 中的 `pet_token` / `pet_user` |
| 上传图片 404 | 确认后端工作目录下有 `uploads/`（首次上传会自动创建），并检查 `/files/**` 映射 |
| 端口冲突 | 后端改 `server.port`，前端改 `vite.config.js` 的 `server.port` 与代理目标 |

## 十五、许可

本项目为《JavaEE 企业级开发》期末考查作业，仅供课程学习与演示使用。
