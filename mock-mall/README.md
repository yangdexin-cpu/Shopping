# 星云优选 · Mock Mall（Vue 3 + Spring Boot，无数据库）

前后端分离的仿商城演示：商品与分类为后端内存种子数据；购物车与订单保存在 JVM 内存中，通过请求头 `X-Mall-Session`（前端 `localStorage` 中的 UUID）关联会话。收藏夹仅保存在浏览器本地。

## 目录结构

- `backend`：Spring Boot 3.2，Java 17，REST API
- `frontend`：Vite + Vue 3 + Vue Router + Pinia + Element Plus

## 运行方式

### 1. 启动后端

要求：已安装 JDK 17+ 与 Maven，并可在终端执行 `mvn`。

```bash
cd backend
mvn spring-boot:run
```

服务默认：`http://localhost:8080`

### 2. 启动前端

要求：已安装 Node.js 18+。

```bash
cd frontend
npm install
npm run dev
```

浏览器访问：`http://localhost:5173`（Vite 已将 `/api` 代理到 8080）

## 功能一览

- 首页：轮播、快捷入口、分类色块、推荐商品
- 分类列表、搜索筛选（关键词 / 分类 / 价格区间）
- 商品详情（富文本描述为演示 HTML）
- 购物车（改数量、删除、优惠券试算 `MALL-88`）
- 结算与订单列表、订单详情
- 领券中心、帮助中心、收藏（本地）

## 说明

商品图片来自 Unsplash；若网络受限可改为本地 `public` 资源。重启后端会清空所有购物车与订单数据。
