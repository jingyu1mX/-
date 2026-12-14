# 露营地在线预约管理系统

基于 Spring Boot + Vue3 前后端分离的露营地 B2C 预约平台。

## 技术栈

| 层 | 技术 |
|----|------|
| 后端 | Spring Boot 2.7.18 / Java 8 / MyBatis / MySQL 8 / JWT(jjwt) |
| 前端 | Vue3 / Vite / Vue Router / Pinia / Element Plus / ECharts / 百度地图 JS API |

## 目录结构

```
e:\shuju\B S\
├── backend\        # Spring Boot 后端
│   ├── pom.xml
│   ├── camp_system.sql
│   └── src\main\...
└── frontend\       # Vue3 前端
    ├── vite.config.js
    └── src\...
```

## 快速启动

### 1. 数据库准备
```sql
-- 用 MySQL 客户端执行 backend\camp_system.sql
```
脚本会自动创建 `camp_system` 库、7 张表及测试数据。

### 2. 后端启动
```bash
cd "e:\shuju\B S\backend"
mvn spring-boot:run
```
- 数据源配置见 [application.yml](backend/src/main/resources/application.yml)，默认 `root/131730`，如不同请修改。
- 启动后接口地址：http://localhost:8080/api

### 3. 前端启动
```bash
cd "e:\shuju\B S\frontend"
npm install
npm run dev
```
- 访问 http://localhost:5173
- Vite 已配置代理，`/api` 与 `/uploads` 转发到后端 8080 端口。

## 默认账号

| 角色 | 账号 | 密码 |
|------|------|------|
| 管理员 | admin | admin123 |
| 普通用户 | user1 / user2 | user123 |

（user3 为已禁用账号，可测试禁用登录拦截）

## 地图说明

营地详情页使用 **百度地图 JS API**，AK 已配置在 [frontend/index.html](frontend/index.html) 的 script 标签中。百度地图国内精度与中文地名体验最佳，开箱即用。

## 功能清单

### 前台（普通用户）
- 用户注册/登录/退出（JWT）
- 首页：轮播图、平台公告、营地分类入口、热门营地推荐
- 营地列表：分页、按地区/分类筛选、关键词搜索
- 营地详情：多图轮播、介绍、配套设施、注意事项、价格说明、百度地图定位、在线预约
- 下单校验：入住日期≥今天、离店>入住、人数≥1、自动算价
- 模拟支付、订单取消
- 我的订单：按 待支付/已预约/已完成/已取消 分类
- 个人中心：资料修改、密码修改
- 平台公告、露营须知查看

### 后台（管理员）
- 管理员登录
- 数据统计：月度预约趋势折线图、热门营地排行柱状图（ECharts）
- 用户管理：查询、启用/禁用
- 营地管理：CRUD、图片上传、上下架管控
- 订单管理：全量查询、手动改状态
- 公告管理：公告/须知 CRUD
- 轮播图管理：CRUD、图片上传

## 订单状态流转

```
待支付 ──支付──> 已预约 ──管理员标记──> 已完成
   │              │
   └──取消──> 已取消 <──取消──┘
```

## 关键接口

| 接口 | 方法 | 路径 | 权限 |
|------|------|------|------|
| 登录 | POST | /api/auth/login | 公开 |
| 注册 | POST | /api/auth/register | 公开 |
| 营地列表 | GET | /api/camp/list | 公开 |
| 营地详情 | GET | /api/camp/detail/{id} | 公开 |
| 下单 | POST | /api/order | 登录用户 |
| 支付 | POST | /api/order/{id}/pay | 登录用户 |
| 取消 | POST | /api/order/{id}/cancel | 登录用户 |
| 我的订单 | GET | /api/order/my | 登录用户 |
| 用户管理 | GET | /api/admin/user/list | 管理员 |
| 营地管理 | - | /api/admin/camp/** | 管理员 |
| 订单管理 | GET | /api/admin/order/list | 管理员 |
| 统计 | GET | /api/admin/stats/** | 管理员 |
```
