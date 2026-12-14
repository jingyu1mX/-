# 露营地在线预约管理系统 — 需求文档 (PRD)

> 版本：v2.0（前端重设计 / 功能升级）
> 技术栈：Vue 3 + Spring Boot + **MyBatis-Plus** + MySQL 8.0
> 设计规范：Element Plus 露营风主题（米绿 / 原木色 / 星空蓝）
> 画布链接：https://www.calicat.cn/design/2114623414822281216?node-id=2114623414847447040&node-type=canvas

---

## 一、项目概述

本系统为**露营地在线预约管理平台**，面向三类用户（游客/普通用户、商户、平台管理员），提供营地浏览、在线预约、评论互动、商户管理、后台运营等功能。本次重设计目标是在保留 v1 核心能力的基础上，新增**营地收藏、营地评分评论、商户角色、Dashboard 统计**四大模块，并将后端从原生 MyBatis 升级为 **MyBatis-Plus**，前端采用 Element Plus 露营风主题重构。

---

## 二、角色定义与权限矩阵

| 能力 / 角色 | 游客 | 用户 (user) | 商户 (merchant) | 管理员 (admin) |
|---|---|---|---|---|
| 浏览营地列表 / 详情 | ✅ | ✅ | ✅ | ✅ |
| 查看公告 / 轮播图 | ✅ | ✅ | ✅ | ✅ |
| 注册 / 登录 | ✅ | ✅ | ✅（申请入驻） | ✅ |
| 收藏营地 | ❌ | ✅ | ❌ | ❌ |
| 评分评论（自己约过的） | ❌ | ✅ | ❌ | ❌ |
| 下单 / 支付 / 取消 | ❌ | ✅ | ❌ | ❌ |
| 个人中心（改资料/改密） | ❌ | ✅ | ✅ | ✅ |
| 我的收藏 | ❌ | ✅ | ❌ | ❌ |
| 我的订单 | ❌ | ✅ | ❌ | ❌ |
| 自己营地 CRUD / 上下架 | ❌ | ❌ | ✅ | ✅（全部） |
| 自己营地图片 / 相册 | ❌ | ❌ | ✅ | ✅ |
| 自己营地订单查看 | ❌ | ❌ | ✅ | ✅（全部） |
| 自己营地评论管理 | ❌ | ❌ | ✅ | ✅（全部） |
| 轮播图 CRUD | ❌ | ❌ | ❌ | ✅ |
| 公告 / 须知 CRUD | ❌ | ❌ | ❌ | ✅ |
| 营地分类 / 地区 CRUD | ❌ | ❌ | ❌ | ✅ |
| 用户管理（启用/禁用/重置密码） | ❌ | ❌ | ❌ | ✅ |
| 商户审核（通过/拒绝入驻申请） | ❌ | ❌ | ❌ | ✅ |
| 订单手动改状态 / 退款 | ❌ | ❌ | ❌ | ✅ |
| Dashboard 全量统计 | ❌ | ❌ | 仅自己营地数据 | ✅ 全平台 |

**角色表 `role`：**
```
admin     — 平台管理员
user      — 普通用户（注册默认）
merchant  — 商户（入驻审核通过后）
```

**商户入驻流程**：用户填写入驻申请 → admin 审核 → 通过后 role 改为 merchant 并激活商户面板，拒绝则留言原因。

---

## 三、功能清单

### 3.1 前台（游客 / 登录用户共用）

| 编号 | 模块 | 功能 | 需求 |
|---|---|---|---|
| F-01 | 首页 | 轮播图展示 | 展示后台配置的轮播图，点击跳转 |
| F-02 | 首页 | 平台公告 | 最新 3 条公告摘要 |
| F-03 | 首页 | 热门营地推荐 | 按预约量 Top 6 |
| F-04 | 首页 | 分类 / 地区快捷入口 | 点击进入对应分类列表 |
| F-05 | 营地列表 | 分页展示 | 每页 12 条 |
| F-06 | 营地列表 | 综合筛选 | 地区、分类、价格区间、关键词、排序（推荐/评分/价格升/价格降） |
| F-07 | 营地列表 | 卡片组件 | 封面图、名称、地区、评分、价格/晚、收藏按钮（登录后）、状态徽章（下架不可订） |
| F-08 | 营地详情 | 基础信息 | 名称、封面、地区、分类、价格、设施（WiFi/卫生间/洗澡/可停车/宠物友好 等 tag）、描述 |
| F-09 | 营地详情 | 图集展示 | 多图轮播 + 点击放大 |
| F-10 | 营地详情 | 地图位置 | Leaflet + 高德瓦片，标记点 + 弹窗 |
| F-11 | 营地详情 | 收藏按钮 | 登录后可收藏 / 取消收藏，实时更新收藏数 |
| F-12 | 营地详情 | 评分评论列表 | 头像、昵称、评分星数、评论文字、创建时间、该用户是否已删除 |
| F-13 | 营地详情 | 发表评论 | 登录 + 已完成该营地订单且未评论过 → 可打分（1~5 星）+ 文字 |
| F-14 | 认证 | 登录 | 账号密码 + 角色选择（用户/商户申请/管理员入口） |
| F-15 | 认证 | 注册 | 账号、密码、姓名、性别、电话、短信验证码（占位） |
| F-16 | 认证 | 商户入驻申请 | 填写商户信息（营地名称、联系人、电话、所在地区、经营资质），提交后等待管理员审核 |
| F-17 | 订单 | 下单 | 选营地 → 选入住/离店日期 → 选营位数 → 自动算价 → 提交 |
| F-18 | 订单 | 支付 | 模拟支付（毕设可保留，后续接微信沙箱） |
| F-19 | 订单 | 取消 | 未支付或未入住可取消，已支付取消需管理员审核 |
| F-20 | 个人中心 | 个人资料 | 头像、昵称、性别、电话、邮箱、修改 |
| F-21 | 个人中心 | 修改密码 | 原密码 + 新密码 |
| F-22 | 个人中心 | 我的收藏 | 收藏营地列表，支持取消收藏、跳转详情 |
| F-23 | 个人中心 | 我的订单 | 按状态 tab 过滤（全部/待支付/已支付/已取消/已完成），查看详情、再下单 |
| F-24 | 公告 | 列表页 / 详情页 | 公开访问 |

### 3.2 后台（管理员 / 商户共用左侧菜单，按角色显示不同项）

| 编号 | 模块 | 功能 | 角色 |
|---|---|---|---|
| F-25 | Dashboard | 今日订单数、今日营收、用户总数、营地总数 | admin 全平台；merchant 仅自己营地 |
| F-26 | Dashboard | 近 7 天订单量折线图 | admin + merchant |
| F-27 | Dashboard | 热门营地 Top5 柱状图 | admin 全平台；merchant 仅自己 |
| F-28 | Dashboard | 待处理事项提示（商户入驻待审核、新评论提醒） | admin + merchant |
| F-29 | 营地管理 | 列表（分页、搜索、分类筛选、状态筛选） | admin 全部；merchant 仅自己 |
| F-30 | 营地管理 | 新建 / 编辑营地 | admin + merchant |
| F-31 | 营地管理 | 上下架 | admin + merchant |
| F-32 | 营地管理 | 删除（逻辑删除） | admin；merchant 只能删除自己的 |
| F-33 | 营地管理 | 图片 / 相册上传、排序、删除 | admin + merchant |
| F-34 | 订单管理 | 列表（分页、搜索、状态筛选、营地筛选、时间范围） | admin 全部；merchant 仅自己营地 |
| F-35 | 订单管理 | 详情（用户、营地、日期、人数、总价、状态、时间） | admin + merchant |
| F-36 | 订单管理 | 修改状态 / 标记退款 | admin |
| F-37 | 评论管理 | 列表（分页、营地筛选、关键词） | admin 全部；merchant 仅自己营地 |
| F-38 | 评论管理 | 删除评论 / 审核 | admin + merchant |
| F-39 | 用户管理 | 用户列表（分页、搜索、状态筛选） | admin |
| F-40 | 用户管理 | 启用 / 禁用用户 | admin |
| F-41 | 用户管理 | 重置密码 | admin |
| F-42 | 商户管理 | 入驻申请列表（待审核/已通过/已拒绝） | admin |
| F-43 | 商户管理 | 审核通过 / 拒绝（可填拒绝原因） | admin |
| F-44 | 分类管理 | 分类 CRUD | admin |
| F-45 | 地区管理 | 地区 CRUD | admin |
| F-46 | 公告管理 | CRUD + 发布 / 下线 | admin |
| F-47 | 轮播图管理 | CRUD + 排序 + 图片上传 | admin |

---

## 四、数据库设计

> 全部采用 **MySQL 8.0**，引擎 InnoDB，字符集 utf8mb4。MyBatis-Plus 自动填充 `create_time` / `update_time`。

### 4.1 现有表（v1 保留）

```sql
admin         -- 管理员（保留，role 字段可能并入 user 表，见下方统一角色方案）
category      -- 营地分类
camp          -- 营地（新增 merchant_id、avg_rating、favorite_count、comment_count、逻辑删除字段）
banner        -- 轮播图
notice        -- 公告 / 须知
order         -- 订单（新增逻辑删除字段）
user          -- 普通用户（新增 role 字段统一角色；merchant 角色也存在这张表）
```

### 4.2 新增表

```sql
-- 地区表（原 SQL 写死，现做成可维护）
region (
  id          INT AUTO_INCREMENT PRIMARY KEY,
  name        VARCHAR(64) NOT NULL COMMENT '地区名，如 北京·密云',
  parent_id   INT DEFAULT 0   COMMENT '上级地区，0 表示顶级',
  sort        INT DEFAULT 0,
  create_time DATETIME,
  update_time DATETIME
)

-- 收藏表
favorite (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id     INT NOT NULL,
  camp_id     INT NOT NULL,
  create_time DATETIME,
  UNIQUE KEY uk_user_camp (user_id, camp_id)
)

-- 评论表
comment (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id     INT NOT NULL,
  camp_id     INT NOT NULL,
  order_id    INT NOT NULL            COMMENT '关联订单，确保只有订过的才能评',
  rating      TINYINT NOT NULL        COMMENT '1-5 星',
  content     VARCHAR(1000) NOT NULL,
  status      TINYINT DEFAULT 1       COMMENT '1 正常 0 已删除 / 审核中',
  create_time DATETIME,
  update_time DATETIME
)

-- 商户入驻申请表（admin 审核通过后把 user.role 改为 merchant）
merchant_apply (
  id            INT AUTO_INCREMENT PRIMARY KEY,
  user_id       INT NOT NULL,
  camp_name     VARCHAR(100) NOT NULL COMMENT '计划经营的营地名',
  contact_name  VARCHAR(50)  NOT NULL COMMENT '联系人',
  contact_phone VARCHAR(20)  NOT NULL,
  region_id     INT,
  license_no    VARCHAR(64)            COMMENT '经营资质号（选填）',
  license_img   VARCHAR(500)           COMMENT '资质图片 URL',
  reason        VARCHAR(500)           COMMENT '申请理由',
  status        TINYINT DEFAULT 0      COMMENT '0 待审核 1 通过 2 拒绝',
  reject_reason VARCHAR(500),
  audit_user_id INT,
  audit_time    DATETIME,
  create_time   DATETIME,
  update_time   DATETIME
)
```

### 4.3 `user` 表调整（统一角色）

```sql
ALTER TABLE user
  ADD COLUMN role ENUM('user','merchant') NOT NULL DEFAULT 'user' COMMENT '角色',
  ADD COLUMN avatar VARCHAR(500),
  ADD COLUMN email  VARCHAR(100);

-- admin 表保留（独立管理员），也可后续将 admin 合并进 user + role='admin'，
-- v2 先保留两张表以减少迁移风险
```

### 4.4 `camp` 表新增字段

```sql
ALTER TABLE camp
  ADD COLUMN merchant_id    INT        COMMENT '所属商户（user.id），admin 创建的营地为 NULL',
  ADD COLUMN avg_rating     DECIMAL(3,2) DEFAULT 0.00 COMMENT '平均评分，由评论表聚合',
  ADD COLUMN favorite_count INT        DEFAULT 0,
  ADD COLUMN comment_count  INT        DEFAULT 0,
  ADD COLUMN facilities    VARCHAR(500) COMMENT '设施 tag，逗号分隔：WiFi,卫生间,洗澡,停车,宠物友好',
  ADD COLUMN deleted        TINYINT    DEFAULT 0 COMMENT '逻辑删除标记';
```

### 4.5 `order` 表状态机

```
待支付(0) → 已支付(1) → 已完成(3)
     ↓
已取消(2)
```

---

## 五、页面清单（前端路由）

### 5.1 前台（/）

| 路由 | 页面文件 | 说明 |
|---|---|---|
| `/` | Home.vue | 首页：轮播 + 公告 + 热门营地 + 分类入口 |
| `/login` | Login.vue | 登录页（露营风） |
| `/register` | Register.vue | 用户注册 |
| `/merchant/apply` | MerchantApply.vue | 商户入驻申请 |
| `/camp/list` | CampList.vue | 营地列表 + 筛选 + 排序 |
| `/camp/detail/:id` | CampDetail.vue | 营地详情（信息 / 图集 / 地图 / 收藏 / 评论 / 下单） |
| `/notice` | NoticeList.vue | 公告列表 |
| `/notice/:id` | NoticeDetail.vue | 公告详情 |
| `/my/favorites` | MyFavorites.vue | 我的收藏 |
| `/my/orders` | MyOrders.vue | 我的订单（Tab 切换状态） |
| `/profile` | Profile.vue | 个人中心（改资料 / 改密） |

### 5.2 后台（/admin/*）

| 路由 | 页面文件 | 可见角色 |
|---|---|---|
| `/admin/login` | AdminLogin.vue | 公共 |
| `/admin/home` | Dashboard.vue | admin + merchant（内容按角色不同） |
| `/admin/users` | UserManage.vue | admin |
| `/admin/merchants` | MerchantManage.vue | admin（审核列表） |
| `/admin/camps` | CampManage.vue | admin + merchant |
| `/admin/orders` | OrderManage.vue | admin + merchant |
| `/admin/comments` | CommentManage.vue | admin + merchant |
| `/admin/categories` | CategoryManage.vue | admin |
| `/admin/regions` | RegionManage.vue | admin |
| `/admin/notices` | NoticeManage.vue | admin |
| `/admin/banners` | BannerManage.vue | admin |

### 5.3 公共组件

```
components/
  AppHeader.vue       — 前台顶部导航（Logo、搜索、分类、用户菜单）
  AppFooter.vue       — 前台底部
  CampCard.vue        — 营地卡片（列表用）
  CampGallery.vue     — 营地图集（详情用）
  CampMap.vue         — Leaflet 地图
  StarRating.vue      — 评分星星
  CommentItem.vue     — 单条评论
  PriceRangeFilter.vue— 价格区间滑块
  Sidebar.vue         — 后台侧边栏（按角色菜单项不同）
  StatCard.vue        — 统计卡片
  OrderStatusBadge.vue— 订单状态标签
```

---

## 六、后端 API 设计（RESTful + JWT）

### 6.1 认证 `/auth`
| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/api/auth/login` | 登录（username + password + role），返回 token |
| POST | `/api/auth/register` | 用户注册 |
| POST | `/api/auth/merchant-apply` | 商户入驻申请 |

### 6.2 营地（公开）`/camp`
| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/camp/list` | 分页列表（支持 regionId/categoryId/keyword/minPrice/maxPrice/orderBy） |
| GET | `/api/camp/detail/{id}` | 详情（含图集、评分聚合） |
| GET | `/api/camp/hot?limit=6` | 热门推荐 |
| GET | `/api/camp/categories` | 分类列表 |
| GET | `/api/camp/regions` | 地区列表（树形） |

### 6.3 收藏 `/favorite`（需登录）
| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/api/favorite/{campId}` | 收藏 |
| DELETE | `/api/favorite/{campId}` | 取消收藏 |
| GET | `/api/favorite/my` | 我的收藏列表 |
| GET | `/api/favorite/check/{campId}` | 是否已收藏 |

### 6.4 评论 `/comment`
| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/comment/list?campId=&page=&pageSize=` | 公开评论列表 |
| POST | `/api/comment` | 发表评论（需登录 + 订过该营地） |

### 6.5 订单 `/order`（需登录）
| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/api/order` | 下单 |
| POST | `/api/order/{id}/pay` | 模拟支付 |
| POST | `/api/order/{id}/cancel` | 取消 |
| GET | `/api/order/my` | 我的订单（可按 status 过滤） |
| GET | `/api/order/{id}` | 订单详情 |

### 6.6 用户 `/user`（需登录）
| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/user/profile` | 个人资料 |
| PUT | `/api/user/profile` | 改资料 |
| PUT | `/api/user/password` | 改密 |

### 6.7 公告 / 轮播图（公开）
| GET | `/api/notice/list` | 公告列表 |
| GET | `/api/notice/{id}` | 公告详情 |
| GET | `/api/banner/list` | 轮播图列表 |

### 6.8 管理员 `/admin/**`（需 admin token）
| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/admin/stat/overview` | Dashboard 总览（订单数/营收/用户数/营地数） |
| GET | `/api/admin/stat/orders-trend?days=7` | 近 N 天订单量 |
| GET | `/api/admin/stat/top-camps?limit=5` | 热门营地 Top N |
| GET | `/api/admin/user/list` | 用户列表 |
| PUT | `/api/admin/user/{id}/status` | 启用/禁用 |
| PUT | `/api/admin/user/{id}/reset-password` | 重置密码 |
| GET | `/api/admin/merchant/list` | 商户入驻申请列表 |
| PUT | `/api/admin/merchant/{id}/audit` | 审核（body: { status, rejectReason? }） |
| CRUD | `/api/admin/camp/**` | 营地增删改查（admin 全部 / merchant 仅自己） |
| CRUD | `/api/admin/order/**` | 订单管理 |
| CRUD | `/api/admin/comment/**` | 评论管理 |
| CRUD | `/api/admin/category/**` | 分类管理 |
| CRUD | `/api/admin/region/**` | 地区管理 |
| CRUD | `/api/admin/notice/**` | 公告管理 |
| CRUD | `/api/admin/banner/**` | 轮播图管理 |
| POST | `/api/admin/upload` | 通用文件上传 |

### 6.9 商户 `/merchant/**`（需 merchant token，可选：与 admin 共用 `/admin/**` 靠拦截器校验 role）
**简化方案**：商户与管理员共用 `/admin/**` 一套路由，靠 `userId + role` 做数据权限过滤（MyBatis-Plus `TenantLineInnerInterceptor` 或自定义拦截器注入 where 条件）。这样后端接口一套，前端按角色隐藏菜单即可。

---

## 七、技术规范

### 7.1 后端升级要点（原生 MyBatis → MyBatis-Plus）
1. `pom.xml` 替换 mybatis 依赖为 `mybatis-plus-boot-starter`（v3.5.5 兼容 Spring Boot 2.7.x）
2. Entity 类加 `@TableName("表名")`、`@TableId(type=IdType.AUTO)`、`@TableField("列名")`；逻辑删除字段加 `@TableLogic`
3. Mapper 接口继承 `BaseMapper<T>`，简单 CRUD 一行注解搞定，旧 XML 可保留或逐步删除
4. Service 继承 `IService<T>` / `ServiceImpl<Mapper, Entity>`
5. 分页用 `IPage` + `Page`，MP 自动生成 `LIMIT`
6. 自动填充 `MetaObjectHandler` 注入 create_time / update_time
7. 数据权限（商户只看自己的）：用 MP 的 `DataPermissionInterceptor` 或在 Service 层封装

### 7.2 前端规范
- Vue3 `<script setup>` + Composition API + TypeScript 可选（v2 先 JS，后续 TS）
- Pinia 管理全局状态：userStore（token/role/信息）、appStore（分类/地区字典）
- Axios 拦截器统一加 `Authorization: Bearer xxx`，401 跳登录
- Element Plus 主题定制：`--el-color-primary: #5B8C5A`（露营米绿） / `--el-color-success: #7FA87A` / `--el-color-info: #D4C9B0`（原木色）
- 路由守卫：未登录跳 `/login`；admin 路径校验 role=admin；merchant 可访问部分 admin 页面
- 图片上传用 `el-upload`，后端 `/api/admin/upload` 返回 URL

### 7.3 鉴权规范
- JWT HS256，payload: `{ userId, username, role }`，默认 7 天过期
- JwtInterceptor 拦截所有非放行路径（放行：`/auth/**`、`/camp/**`、`/banner/**`、`/notice/**`、`/uploads/**`）
- admin 路径额外校验 `role=admin`
- merchant 可访问的 admin 路径：营地/订单/评论管理（但 Service 层数据权限只取自己的）

### 7.4 统一响应体
```json
{ "code": 200, "message": "操作成功", "data": ... }
// 错误码：401 未登录 / 403 无权限 / 400 参数错误 / 500 服务器异常
```

---

## 八、迭代计划

| 阶段 | 内容 |
|---|---|
| **P0 — 原型设计** | Calicat 输出完整 UI 原型 + 页面交互稿 |
| **P1 — 后端基础** | Spring Boot + MyBatis-Plus 骨架、Entity/Mapper/Service 迁移、新增表 SQL、JWT 拦截器修复 |
| **P2 — 前台核心** | 登录/注册/商户入驻、营地列表/详情/收藏/评论、下单/支付/取消 |
| **P3 — 前台个人中心** | 我的收藏、我的订单、资料修改 |
| **P4 — 后台核心** | Dashboard 统计、商户审核、营地分类地区管理、轮播图公告管理、用户管理 |
| **P5 — 商户面板** | 商户专属菜单（自己的营地/订单/评论） |
| **P6 — 完善** | 权限矩阵校验、UI 细节、测试用例、毕设论文配套 |
