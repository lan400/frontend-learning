# 小沈的网页项目文档

更新时间：2026-03-18

## 1. 项目概述

### 1.1 项目定位

这是一个围绕“生活内容记录、公开展示、个人管理、后台治理”展开的全栈 Web 项目。

项目提供四类核心能力：

1. 公开站点：首页、内容列表页、内容详情页。
2. 用户系统：注册、登录、JWT 鉴权、个人资料维护。
3. 内容系统：富文本写作、图片/视频上传、草稿/私密/公开状态管理。
4. 管理后台：用户、内容、评论、分类管理。

整体架构为前后端分离：

- 前端：Vue 3 + Vite
- 后端：Spring Boot 3 + Spring Security + JPA
- 数据库：MySQL 8
- 上线：Nginx + systemd + Certbot + GitHub Actions

当前生产域名为 `https://mistdawn1008.com`，生产服务器 IP 为 `106.54.165.69`。

### 1.2 用户角色

项目目前有两类业务角色：

- 普通用户：浏览公开内容、注册登录、管理自己的内容、互动评论、点赞收藏。
- 管理员：具备普通用户能力，并额外拥有后台管理权限。

## 2. 技术栈与仓库结构

### 2.1 技术栈

| 层级 | 技术 |
| --- | --- |
| 前端框架 | Vue 3、Vue Router 4、Pinia |
| 前端请求 | Axios |
| 前端类型 | TypeScript、`vue-tsc` |
| 前端构建 | Vite 6 |
| 富文本编辑 | wangEditor |
| 时间处理 | Day.js |
| e2e 测试 | Playwright |
| 后端框架 | Spring Boot 3.4.3 |
| 后端安全 | Spring Security、JWT (`jjwt`) |
| ORM | Spring Data JPA / Hibernate |
| 参数校验 | Jakarta Validation |
| 文本处理 | Jsoup |
| 数据库 | MySQL 8 |
| 部署 | Nginx、systemd、Certbot |
| CI/CD | GitHub Actions |

### 2.2 仓库结构

```text
/home/exercises/exercises
├── frontend/                      # Vue 前端
│   ├── src/
│   │   ├── api/                   # 请求封装
│   │   ├── components/            # 通用组件
│   │   ├── layouts/               # 布局层
│   │   ├── pages/                 # 页面层
│   │   ├── router/                # 路由与守卫
│   │   ├── stores/                # Pinia 状态
│   │   ├── types/                 # 类型定义
│   │   └── utils/                 # 工具与埋点
│   ├── tests/e2e/                 # Playwright 验收测试
│   └── vite.config.js
├── backend/                       # Spring Boot 后端
│   ├── src/main/java/com/xiaoshen/site/
│   │   ├── config/
│   │   ├── controller/
│   │   ├── dto/
│   │   ├── entity/
│   │   ├── exception/
│   │   ├── repository/
│   │   ├── security/
│   │   └── service/
│   └── src/main/resources/application.yml
├── deploy/                        # 部署、Nginx、systemd、数据库脚本
└── .github/workflows/             # CI/CD 工作流
```

## 3. 系统整体架构

### 3.1 请求路径

```text
浏览器
  ↓
Vue 3 单页应用
  ↓  Axios 请求 /api
Nginx
  ├── /           -> 前端 dist 静态资源
  ├── /api/       -> Spring Boot 8080
  └── /uploads/   -> Spring Boot 暴露的上传文件
                    ↓
                Spring Boot
                    ↓
                  MySQL
```

### 3.2 模块划分

- 前端负责：页面渲染、路由切换、状态维护、交互逻辑、接口调用、埋点采集、e2e 验收。
- 后端负责：鉴权授权、业务处理、文件上传、数据持久化、异常处理、后台日志。
- Nginx 负责：静态资源分发、HTTPS、反向代理、history 路由兜底。

## 4. 前端部分

这一部分是项目文档的重点。

### 4.1 前端启动链路

前端入口在 `frontend/src/main.js`，启动顺序如下：

1. `createApp(App)`
2. 注册 `Pinia`
3. 注册 `Vue Router`
4. 初始化 `Telemetry`
5. 挂载到 `#app`

对应关系：

```text
main.js
  -> App.vue
  -> router/index.js
  -> stores/auth.ts
  -> utils/telemetry.ts
```

### 4.2 前端分层设计

#### 4.2.1 布局层

- `PublicLayout.vue`
  - 负责公共页面外壳
  - 包含头部导航、正文区、底部
- `DashboardLayout.vue`
  - 负责个人中心与后台的统一外壳
  - 根据路由 meta 区分“个人中心”或“后台管理”导航

布局层的意义是把“页面骨架”与“页面业务”解耦，避免重复写导航和整体结构。

#### 4.2.2 页面层

主要页面如下：

| 页面 | 路由 | 说明 |
| --- | --- | --- |
| `HomePage.vue` | `/` | 首页，聚合展示精选内容、最近内容、分类入口 |
| `ContentListPage.vue` | `/contents` | 公开内容列表与筛选 |
| `ContentDetailPage.vue` | `/contents/:id` | 内容详情、点赞收藏评论 |
| `LoginPage.vue` | `/login` | 登录 |
| `RegisterPage.vue` | `/register` | 注册 |
| `ProfilePage.vue` | `/me` | 个人中心，资料/内容/收藏/评论 |
| `EditorPage.vue` | `/me/editor`、`/me/editor/:id` | 内容创建与编辑 |
| `AdminUsersPage.vue` | `/admin/users` | 用户管理 |
| `AdminContentsPage.vue` | `/admin/contents` | 内容管理 |
| `AdminCommentsPage.vue` | `/admin/comments` | 评论管理 |
| `AdminCategoriesPage.vue` | `/admin/categories` | 分类管理 |
| `NotFoundPage.vue` | `*` | 404 页面 |

#### 4.2.3 组件层

通用组件包括：

- `AppHeader.vue`
- `AppFooter.vue`
- `ContentCard.vue`
- `CommentList.vue`
- `CommentThreadItem.vue`
- `PaginationControls.vue`
- `RichTextEditor.vue`

这些组件承担了页面复用能力，其中最关键的是：

- `ContentCard`：内容卡片统一展示。
- `CommentList` / `CommentThreadItem`：评论树展示与回复交互。
- `RichTextEditor`：富文本编辑能力封装。

#### 4.2.4 API 层

API 层分为两层：

- `api/client.ts`
  - Axios 实例
  - 自动注入 `Authorization`
  - 统一错误处理
  - 统一响应解包
- `api/site.ts`
  - 按业务域导出语义化函数
  - 如 `getHomeData()`、`createContent()`、`updateProfile()`

这种设计让页面只关心“调用哪个业务函数”，而不直接拼接 URL 和 Header。

#### 4.2.5 状态层

当前核心全局状态集中在 `stores/auth.ts`。

它负责：

- token 持久化
- 用户信息持久化
- `isLoggedIn`、`isAdmin` 计算状态
- 登录、注册、拉取当前用户、退出登录

这保证了顶部导航、路由守卫、页面权限展示依赖同一份认证状态。

#### 4.2.6 类型层

`frontend/src/types/site.ts` 定义了主要前端业务模型：

- `ApiEnvelope<T>`
- `UserProfile`
- `ContentListItem`
- `ContentDetail`
- `CommentItem`
- `Category`
- `MediaFile`
- `PaginationResult<T>`

当前项目不是“所有页面都改成 TS”，而是把接口层、状态层、模型层优先 TypeScript 化，这是一种投入产出比很高的前端工程化方式。

### 4.3 路由与权限控制

路由定义在 `frontend/src/router/index.js`。

#### 4.3.1 路由分区

- 公共路由：`/`
- 用户路由：`/me`
- 管理员路由：`/admin`

#### 4.3.2 路由守卫逻辑

进入路由前会执行：

1. 如果本地有 token 但还没有 user，则先调用 `/api/auth/me` 同步身份。
2. 如果访问需要登录的页面但未登录，则跳到 `/login`。
3. 如果访问管理员页面但当前用户不是管理员，则跳回首页。

这是一个标准但完整的 SPA 前端权限控制链路。

### 4.4 关键页面设计说明

#### 4.4.1 首页

首页使用 `GET /api/public/home` 一次性拿到：

- 站长信息
- 统计数据
- 分类列表
- 最近公开内容
- 精选内容

页面结构不是简单瀑布流，而是偏杂志式分区：

- 首屏主叙事区
- 主理人信息区
- 统计区
- 编辑精选区
- 最近公开内容拼贴区
- 分类入口区

这样设计有两个收益：

1. 首页接口调用次数少，首屏加载更集中。
2. 视觉上更有 editorial / magazine 的风格。

#### 4.4.2 内容列表页

内容列表页采用“左侧筛选 + 右侧内容栅格”的结构。

支持：

- 关键词搜索
- 分类筛选
- URL query 与筛选条件联动

这里比较重要的一点是筛选条件写入 URL，因此页面：

- 可刷新恢复状态
- 可直接分享筛选结果地址
- 可以从顶部搜索框直达筛选页

#### 4.4.3 内容详情页

内容详情页使用连续的 editorial layout，包含：

- 封面 Hero 区
- 阅读侧栏
- 导读区
- 正文区
- 附件影像区
- 评论区

交互能力包括：

- 点赞 / 取消点赞
- 收藏 / 取消收藏
- 发表评论
- 回复评论
- 删除评论

详情页里有一个值得写进项目说明的工程点：乐观更新。

例如点赞和收藏时，前端会先更新本地计数，再请求后端；如果失败则回滚。这样可以提升操作反馈速度和交互流畅度。

#### 4.4.4 编辑页

编辑页是前端复杂度最高的页面之一，支持：

- 标题、摘要、分类、可见性
- 标签编辑
- 富文本正文
- 封面图上传
- 多图片、多视频附件上传
- 删除媒体

工程细节：

- 富文本编辑器通过 `defineAsyncComponent` 懒加载。
- 使用 `Suspense` 提供加载骨架。
- 媒体上传前先做前端类型和大小校验。
- 删除媒体时会同步移除正文和封面中的引用，避免残留脏链接。

#### 4.4.5 个人中心

个人中心 `ProfilePage.vue` 当前是一个聚合页，内含三个 Tab：

- 我的内容
- 我的收藏
- 我的评论

同时还负责：

- 个人资料编辑
- 我的内容筛选与分页
- 内容可见性切换
- 删除内容

页面内部不仅是列表展示，还接入了页面级业务事件同步，能在内容保存、收藏变化、评论变化后做局部刷新。

#### 4.4.6 后台管理

后台当前主入口为：

- 用户管理
- 内容管理
- 评论管理
- 分类管理

界面上已经做过减法，避免堆砌没有实际价值的展示模块。后台从视觉风格上和个人中心统一，共享同一个 `DashboardLayout`。

### 4.5 前端数据流

#### 4.5.1 认证数据流

```text
登录 / 注册
  -> 后端返回 token + user
  -> auth store 持久化 localStorage
  -> Axios 请求头自动带 Bearer Token
  -> 路由守卫根据登录状态放行或拦截
```

#### 4.5.2 页面请求数据流

```text
页面组件
  -> api/site.ts 业务函数
  -> api/client.ts Axios 实例
  -> /api/xxx
  -> 后端返回 ApiResponse<T>
  -> 页面读取 response.data
```

#### 4.5.3 页面间状态同步

项目实现了一个轻量的业务事件总线 `utils/siteEvents.ts`，核心方法包括：

- `emitSiteEvent`
- `subscribeSiteEvent`
- `patchContentItem`
- `patchContentList`

适用场景：

- 编辑页保存后通知个人中心刷新
- 详情页互动后同步修补列表里的内容卡片
- 评论变化后更新相关统计

这是一个很适合中小型前端项目的轻量同步方案。

### 4.6 前端样式系统

全局样式位于 `frontend/src/styles.css`，已经沉淀出统一设计变量：

- 背景色、纸张色、面板色
- 文本色、强调色、危险色
- 阴影体系
- 圆角体系
- 容器宽度

当前页面视觉风格偏古典、纸感、编辑部质感，主要实现方式包括：

- CSS Variables 统一色板
- `card` / `panel` 统一圆角和层次
- 页面区块入场动画
- 卡片 hover 动效
- 半透明悬浮导航
- 背景渐变和极浅纹理层

### 4.7 性能优化

已经落地的性能优化包括：

1. `vite.config.js` 中的手动分包：
   - `vue-vendor`
   - `app-vendor`
   - `editor-vendor`
   - `admin-pages`
   - `dashboard-shell`
   - `editor-pages`
2. 富文本编辑器按需加载，避免进入首页首包。
3. 首页部分大区块使用 `content-visibility`。
4. 图片大量使用 `loading="lazy"`、`decoding="async"`。
5. 视频预加载限制为 `metadata`。

### 4.8 可访问性与响应式

项目已加入一轮基础无障碍增强：

- `skip-link`
- `main` 锚点
- 导航 `aria-label`
- 搜索输入辅助标签
- 评论列表 `aria-live`
- 焦点可见态
- 移动端折叠菜单
- 兼容 `prefers-reduced-motion`

响应式处理覆盖：

- 首页多栏在小屏下折叠
- 列表页侧栏在窄屏改为顶部
- Dashboard 侧边栏在窄屏变单列
- 评论树在手机端减少缩进

### 4.9 监控与埋点基础

`frontend/src/utils/telemetry.ts` 已经建立了前端监控基础。

当前采集内容包括：

- 页面浏览
- Web Vitals
  - FCP
  - LCP
  - CLS
- 运行时错误
- Promise 未处理异常
- 业务事件

当前数据先写入 `localStorage`，后续可以平滑替换为服务端埋点接口或第三方监控平台。

### 4.10 前端测试

前端当前具备三层基础质量保障：

1. `npm run typecheck`
2. `npm run build`
3. `npm run e2e`

Playwright e2e 已覆盖核心主链路：

- 首页访问
- 搜索与路由守卫
- 注册、登录
- 资料编辑
- 发布内容
- 图片/视频上传
- 点赞、收藏、评论、回复
- 个人中心查看内容/收藏/评论
- 管理员后台相关接口链路

## 5. 前后端接口

### 5.1 接口通用约定

#### 5.1.1 基础前缀

- 前端请求基础路径：`/api`
- 生产环境由 Nginx 转发到后端服务

#### 5.1.2 响应结构

后端统一响应包为：

```json
{
  "success": true,
  "message": "ok",
  "data": {}
}
```

对应 DTO：

```java
public record ApiResponse<T>(boolean success, String message, T data)
```

分页结构：

```json
{
  "items": [],
  "total": 0,
  "page": 0,
  "size": 10
}
```

#### 5.1.3 鉴权方式

- 登录成功返回 JWT。
- 前端把 token 存到 `localStorage`。
- 请求时在 `Authorization` 头中带上 `Bearer <token>`。

#### 5.1.4 错误处理

后端通过 `GlobalExceptionHandler` 统一处理：

- 业务异常
- 参数校验异常
- 权限异常
- 上传超限
- 未捕获异常

前端 Axios 拦截器把这些错误统一转换成用户可读的中文提示。

### 5.2 核心数据对象

#### 5.2.1 用户对象

| 字段 | 说明 |
| --- | --- |
| `id` | 用户 ID |
| `username` | 用户名 |
| `nickname` | 昵称 |
| `avatarUrl` | 头像 |
| `bio` | 简介 |
| `role` | `USER` / `ADMIN` |
| `status` | `ACTIVE` / `BLOCKED` |
| `createdAt` | 创建时间 |

#### 5.2.2 内容对象

| 字段 | 说明 |
| --- | --- |
| `id` | 内容 ID |
| `title` | 标题 |
| `summary` | 摘要 |
| `htmlContent` | 富文本 HTML |
| `plainText` | 纯文本内容 |
| `coverImage` | 封面图 |
| `visibility` | `PUBLIC` / `PRIVATE` / `DRAFT` |
| `visibilityLabel` | 中文状态 |
| `viewCount` | 浏览数 |
| `likeCount` | 点赞数 |
| `favoriteCount` | 收藏数 |
| `commentCount` | 评论数 |
| `authorNickname` | 作者昵称 |
| `category` | 分类 |
| `tags` | 标签数组 |
| `mediaFiles` | 图片/视频附件数组 |
| `liked` | 当前用户是否已点赞 |
| `favorited` | 当前用户是否已收藏 |

#### 5.2.3 评论对象

| 字段 | 说明 |
| --- | --- |
| `id` | 评论 ID |
| `authorId` | 评论作者 ID |
| `authorNickname` | 评论作者昵称 |
| `replyToNickname` | 被回复对象昵称 |
| `body` | 评论内容 |
| `status` | `APPROVED` / `HIDDEN` |
| `createdAt` | 创建时间 |
| `replies` | 子评论数组 |

### 5.3 接口清单

#### 5.3.1 公共接口

| 方法 | 路径 | 鉴权 | 说明 |
| --- | --- | --- | --- |
| GET | `/api/public/home` | 否 | 首页聚合数据 |
| GET | `/api/public/categories` | 否 | 启用分类列表 |
| GET | `/api/public/contents` | 否 | 公开内容分页列表 |
| GET | `/api/public/contents/{id}` | 否 | 公开内容详情 |

`GET /api/public/contents` 支持参数：

- `keyword`
- `categoryId`
- `page`
- `size`

#### 5.3.2 认证接口

| 方法 | 路径 | 鉴权 | 说明 |
| --- | --- | --- | --- |
| POST | `/api/auth/register` | 否 | 注册 |
| POST | `/api/auth/login` | 否 | 登录 |
| GET | `/api/auth/me` | 是 | 获取当前登录用户 |

注册请求体：

```json
{
  "username": "test_user",
  "nickname": "测试用户",
  "password": "User@123"
}
```

登录请求体：

```json
{
  "username": "test_user",
  "password": "User@123"
}
```

#### 5.3.3 用户接口

| 方法 | 路径 | 鉴权 | 说明 |
| --- | --- | --- | --- |
| GET | `/api/user/profile` | 是 | 获取个人资料 |
| PUT | `/api/user/profile` | 是 | 更新个人资料 |
| GET | `/api/user/contents` | 是 | 我的内容分页列表 |
| GET | `/api/user/contents/{id}` | 是 | 我的内容详情 |
| POST | `/api/user/contents` | 是 | 创建内容 |
| PUT | `/api/user/contents/{id}` | 是 | 更新内容 |
| PUT | `/api/user/contents/{id}/visibility` | 是 | 更新可见性 |
| DELETE | `/api/user/contents/{id}` | 是 | 删除自己的内容 |
| GET | `/api/user/favorites` | 是 | 我的收藏 |
| GET | `/api/user/comments` | 是 | 我的评论 |

创建 / 更新内容请求体：

```json
{
  "title": "标题",
  "summary": "摘要",
  "htmlContent": "<p>正文</p>",
  "coverImage": "/uploads/example.png",
  "categoryId": 1,
  "visibility": "PUBLIC",
  "tagNames": ["旅行", "影像"],
  "mediaIds": [1, 2, 3]
}
```

#### 5.3.4 评论接口

| 方法 | 路径 | 鉴权 | 说明 |
| --- | --- | --- | --- |
| POST | `/api/comments` | 是 | 发表评论或回复 |
| DELETE | `/api/comments/{id}` | 是 | 删除评论 |

请求体：

```json
{
  "contentId": 1,
  "parentId": 10,
  "body": "这是一条回复"
}
```

#### 5.3.5 互动接口

| 方法 | 路径 | 鉴权 | 说明 |
| --- | --- | --- | --- |
| POST | `/api/interactions/contents/{id}/like` | 是 | 点赞 |
| DELETE | `/api/interactions/contents/{id}/like` | 是 | 取消点赞 |
| POST | `/api/interactions/contents/{id}/favorite` | 是 | 收藏 |
| DELETE | `/api/interactions/contents/{id}/favorite` | 是 | 取消收藏 |

#### 5.3.6 媒体接口

| 方法 | 路径 | 鉴权 | 说明 |
| --- | --- | --- | --- |
| POST | `/api/media/upload` | 是 | 上传图片或视频 |
| DELETE | `/api/media/{id}` | 是 | 删除媒体文件 |

上传方式为 `multipart/form-data`：

- `file`
- `type`（可选）

限制：

- 图片最大 10MB
- 视频最大 50MB
- 总请求体最大 150MB

#### 5.3.7 后台接口

| 方法 | 路径 | 鉴权 | 说明 |
| --- | --- | --- | --- |
| GET | `/api/admin/dashboard` | 管理员 | 后台统计聚合数据 |
| GET | `/api/admin/users` | 管理员 | 用户分页列表 |
| PUT | `/api/admin/users/{id}/status` | 管理员 | 修改用户状态 |
| PUT | `/api/admin/users/{id}/role` | 管理员 | 修改用户角色 |
| GET | `/api/admin/contents` | 管理员 | 内容分页列表 |
| DELETE | `/api/admin/contents/{id}` | 管理员 | 删除内容 |
| GET | `/api/admin/comments` | 管理员 | 评论分页列表 |
| PUT | `/api/admin/comments/{id}/status` | 管理员 | 修改评论状态 |
| DELETE | `/api/admin/comments/{id}` | 管理员 | 删除评论 |
| GET | `/api/admin/categories` | 管理员 | 分类分页列表 |
| POST | `/api/admin/categories` | 管理员 | 新建分类 |
| PUT | `/api/admin/categories/{id}` | 管理员 | 更新分类 |
| DELETE | `/api/admin/categories/{id}` | 管理员 | 删除分类 |

## 6. 后端部分

### 6.1 后端目录职责

| 目录 | 职责 |
| --- | --- |
| `controller` | 接收请求、参数绑定、返回 DTO |
| `service` | 核心业务逻辑 |
| `repository` | JPA 仓储查询 |
| `entity` | 数据表映射 |
| `dto` | 请求体/响应体定义 |
| `security` | JWT 鉴权过滤与用户加载 |
| `config` | 安全配置、CORS、静态资源映射 |
| `exception` | 全局异常处理 |

### 6.2 控制器划分

当前控制器包括：

- `PublicController`
- `AuthController`
- `UserController`
- `CommentController`
- `InteractionController`
- `MediaController`
- `AdminController`

这种拆分方式比较清晰，基本按业务域组织。

### 6.3 Service 层职责

| Service | 主要职责 |
| --- | --- |
| `AuthService` | 注册、登录、JWT 签发、当前用户获取 |
| `UserService` | 个人资料、当前用户解析、我的评论 |
| `ContentService` | 首页数据、内容列表、详情、创建、编辑、删除、状态流转 |
| `CommentService` | 评论树构建、评论创建、递归删除、评论状态更新 |
| `InteractionService` | 点赞、收藏、计数维护 |
| `CategoryService` | 分类查询和后台管理 |
| `MediaService` | 文件上传、权限校验、删除、媒体关联 |
| `AdminService` | 用户管理、评论管理、后台日志、后台概览 |
| `DtoMapperService` | Entity -> DTO 转换 |
| `DataInitializer` | 初始化默认账号、分类和示例内容 |

其中 `DtoMapperService` 的存在很关键，它把 DTO 组装统一收口，避免 Service 到处重复拼接返回结构。

### 6.4 安全与权限

#### 6.4.1 Security 规则

`SecurityConfig` 当前配置为：

- `/api/auth/**` 公开
- `/api/public/**` 公开
- `/uploads/**` 公开
- `/api/admin/**` 仅管理员
- 其他接口均要求登录

#### 6.4.2 JWT 流程

JWT 认证流程：

1. 注册或登录成功后生成 token。
2. 前端请求时带 `Authorization: Bearer <token>`。
3. `JwtAuthenticationFilter` 从请求头解析 token。
4. 校验通过后把用户写入 Spring Security 上下文。

配置项来自：

- `app.jwt-secret`
- `app.jwt-expiration-hours`

当前默认 token 有效期是 72 小时。

#### 6.4.3 角色与状态

角色枚举：

- `USER`
- `ADMIN`

用户状态：

- `ACTIVE`
- `BLOCKED`

后台有两个保护逻辑：

- 当前管理员不能封禁自己。
- 当前管理员不能把自己降级成非管理员。

### 6.5 数据模型

#### 6.5.1 公共基类

所有实体都继承 `BaseEntity`，统一包含：

- `id`
- `createdAt`
- `updatedAt`

#### 6.5.2 核心实体

| 实体 | 说明 |
| --- | --- |
| `UserAccount` | 用户 |
| `Content` | 内容主表 |
| `Category` | 分类 |
| `Tag` | 标签 |
| `MediaFile` | 上传媒体 |
| `Comment` | 评论 |
| `LikeRecord` | 点赞关系 |
| `FavoriteRecord` | 收藏关系 |
| `AdminLog` | 后台操作日志 |

#### 6.5.3 关系说明

```text
UserAccount 1 - N Content
UserAccount 1 - N Comment
UserAccount 1 - N MediaFile

Category 1 - N Content
Content N - N Tag
Content 1 - N MediaFile
Content 1 - N Comment

Comment 1 - N Comment   # 父子回复树

UserAccount N - N Content  # 通过 likes
UserAccount N - N Content  # 通过 favorites
```

#### 6.5.4 内容模型亮点

`Content` 同时保存：

- `htmlContent`
- `plainText`

处理方式是保存内容时通过 `Jsoup` 抽取纯文本。这样可以：

- 详情页直接渲染富文本 HTML
- 列表和搜索使用纯文本摘要
- 减少前端每次再去解析 HTML 的成本

### 6.6 评论树实现

评论采用单表 + `parent_id` 的结构。

后端 `CommentService` 会：

1. 查询评论列表。
2. 按 `parent_id` 组织 `childrenMap`。
3. 组装成树形 DTO。

删除评论时使用递归删除，更新评论状态时也会递归传递到子评论。

### 6.7 媒体上传与资源访问

#### 6.7.1 上传流程

```text
前端选中文件
  -> 前端校验类型与大小
  -> POST /api/media/upload
  -> 后端再次校验
  -> 使用 UUID 生成文件名
  -> 文件落盘到 upload-dir
  -> 写入 media_files 表
  -> 返回 /uploads/xxx.xxx
```

#### 6.7.2 上传目录

后端配置：

- `app.upload-dir`
- `app.image-max-size`
- `app.video-max-size`

生产环境 `systemd` 里设置：

- `APP_UPLOAD_DIR=/home/exercises/exercises/backend/uploads`

#### 6.7.3 资源暴露

`WebConfig` 通过资源映射把：

- URL：`/uploads/**`
- 本地目录：`upload-dir`

对应起来，因此前端直接访问 `/uploads/xxx.png` 即可。

### 6.8 数据初始化

`DataInitializer` 会在启动时初始化：

- 管理员账号 `admin / Admin@123`
- 普通示例账号 `xiaoshen / User@123`
- 默认分类
- 默认欢迎内容

这对本地开发和自动化测试很方便，但生产环境应及时修改默认密码和 JWT 密钥。

## 7. 数据库与建表

项目提供了完整建表脚本 `deploy/mysql/schema.sql`。

特点：

- 使用 `utf8mb4`
- 为内容、评论、媒体建立必要索引
- 点赞和收藏表有唯一约束，防止重复记录
- 评论支持父子级联删除
- 分类删除后内容分类置空

后端还启用了：

```yaml
spring:
  jpa:
    hibernate:
      ddl-auto: update
```

推荐方式：

1. 初次部署先执行 `schema.sql`。
2. 后续字段小改动由 Hibernate 自动 `update`。

## 8. 部署与上线

### 8.1 生产拓扑

当前采用宿主机部署，而不是容器部署。

生产环境结构：

- 域名：`mistdawn1008.com`
- 服务器：`106.54.165.69`
- 前端静态目录：`/var/www/mistdawn1008.com/current`
- 后端服务端口：`127.0.0.1:8080`
- 上传目录：`/home/exercises/exercises/backend/uploads`
- 反向代理：Nginx
- 进程托管：systemd
- HTTPS：Certbot

### 8.2 Nginx 配置职责

`deploy/nginx/site.conf` 负责：

1. `/` 指向前端 `dist` 静态文件。
2. `try_files ... /index.html` 兼容 Vue Router history 模式。
3. `/api/` 反代到后端。
4. `/uploads/` 反代到后端的静态资源映射。
5. `client_max_body_size 150m` 允许大文件请求。

### 8.3 systemd 服务

后端服务文件为：

- `deploy/systemd/xiaoshen-backend.service`

关键配置：

- `WorkingDirectory=/home/exercises/exercises/backend`
- `ExecStart=/home/exercises/exercises/deploy/scripts/run-backend.sh`
- `Restart=always`
- `APP_UPLOAD_DIR=/home/exercises/exercises/backend/uploads`

这样后端会作为长期服务运行，不依赖手工 SSH 挂着窗口。

### 8.4 部署脚本

生产部署脚本：

- `deploy/scripts/deploy-host.sh`

脚本做的事情：

1. 前端 `npm run build`
2. 把 `dist/` 发布到 `/var/www/mistdawn1008.com/current`
3. 后端 `mvn -q -DskipTests package`
4. 如果 systemd 服务已安装，则重启后端

这意味着平时更新业务代码，通常只需要重新执行这一条脚本。

### 8.5 首次上线步骤

#### 8.5.1 安装 Nginx 和 Certbot

```bash
sudo apt update
sudo apt install -y nginx certbot python3-certbot-nginx
```

#### 8.5.2 安装后端 systemd 服务

```bash
cd /home/exercises/exercises
chmod +x deploy/scripts/deploy-host.sh deploy/scripts/run-backend.sh
sudo cp deploy/systemd/xiaoshen-backend.service /etc/systemd/system/xiaoshen-backend.service
sudo systemctl daemon-reload
sudo systemctl enable xiaoshen-backend
```

#### 8.5.3 构建并发布

```bash
cd /home/exercises/exercises
sudo bash deploy/scripts/deploy-host.sh
```

#### 8.5.4 安装站点配置

```bash
sudo cp /home/exercises/exercises/deploy/nginx/site.conf /etc/nginx/sites-available/mistdawn1008.com
sudo ln -sf /etc/nginx/sites-available/mistdawn1008.com /etc/nginx/sites-enabled/mistdawn1008.com
sudo nginx -t
sudo systemctl reload nginx
```

#### 8.5.5 签发 HTTPS

```bash
sudo certbot --nginx -d mistdawn1008.com -d www.mistdawn1008.com
```

### 8.6 日常更新是否复杂

不复杂。

当前部署方式下，日常更新通常只需要：

```bash
cd /home/exercises/exercises
sudo bash deploy/scripts/deploy-host.sh
```

一般不需要重复修改：

- DNS
- 域名配置
- HTTPS 证书
- Nginx 站点配置
- systemd 服务

只有这些场景才需要额外处理：

- 更换域名
- 更换服务器
- 更换反向代理方案
- 改成 Docker / 容器化部署

### 8.7 CI/CD

项目当前有两条 GitHub Actions。

#### 8.7.1 `frontend-quality.yml`

触发时机：

- push 到 `main` / `master`
- pull request

执行内容：

1. 启动 MySQL 服务
2. 导入 `deploy/mysql/schema.sql`
3. 安装前端依赖
4. 安装 Java 17
5. 执行 `npm run typecheck`
6. 执行 `npm run build`
7. 安装 Playwright 浏览器
8. 执行 `npm run e2e`

#### 8.7.2 `deploy-production.yml`

触发方式：

- 手动 `workflow_dispatch`

执行内容：

1. 通过 SSH 登录生产机
2. `git pull --ff-only`
3. `sudo bash deploy/scripts/deploy-host.sh`

## 9. 本地开发与联调

### 9.1 数据库准备

推荐先执行：

```bash
mysql -uroot -p < deploy/mysql/schema.sql
```

然后准备一个名为 `xiaoshen_site` 的 MySQL 数据库。

### 9.2 启动后端

```bash
cd backend
mvn spring-boot:run
```

默认端口：

- `8080`

### 9.3 启动前端

```bash
cd frontend
npm install
npm run dev
```

默认前端端口：

- `5173`

Vite 会把：

- `/api`
- `/uploads`

代理到本地后端。

### 9.4 联调注意点

`WebConfig` 当前只放行开发环境跨域来源：

- `http://localhost:*`
- `http://127.0.0.1:*`

这和当前部署方式是匹配的，因为线上前后端通过同域名 Nginx 汇总，不需要开放跨域。

如果以后把前端和后端拆成不同域名或不同站点，需要同步修改 CORS 白名单。

### 9.5 端到端测试

执行：

```bash
cd frontend
npm run e2e
```

Playwright 会自动：

1. 启动后端
2. 启动前端
3. 使用独立端口进行 e2e 联调
4. 跑完整主链路验收

默认 e2e 端口：

- 前端：`15173`
- 后端：`18080`

## 10. 项目亮点总结

如果把这个项目作为前端实习简历项目，比较值得强调的技术点包括：

1. 不是纯静态页面，而是完整前后端分离项目。
2. 前端具备清晰分层：路由、布局、页面、组件、状态、接口、类型。
3. 做了前端接口层 TypeScript 化，提高联调稳定性。
4. 详情页和编辑页有复杂交互：
   - 富文本
   - 上传
   - 评论树
   - 乐观更新
   - 权限回退
5. 做了性能优化、基础监控、无障碍和响应式适配。
6. 做了 Playwright e2e，可重复执行，不是纯手工验收。
7. 项目已经具备真实上线能力：域名、HTTPS、Nginx、systemd、CI/CD。

## 11. 后续可继续增强的方向

如果后面继续打磨项目，建议优先考虑：

1. 页面层和组件层进一步全面 TypeScript 化。
2. 引入 ESLint / Prettier / Stylelint 做规范统一。
3. 增加后端单元测试和集成测试。
4. 把前端 Telemetry 上报到服务端或第三方平台。
5. 引入对象存储，替代本地磁盘上传。
6. 继续做列表分页、缓存与搜索体验优化。
7. 补充数据库 ER 图、接口示例文档和更完整的运维手册。
