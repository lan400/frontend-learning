# 小沈的网页

一个基于 `Vue 3 + Spring Boot + MySQL` 的个人生活记录网站，支持图文视频混排、评论、点赞、收藏、个人中心和后台管理。

## 目录

- `frontend`：Vue 3 前端工程
- `backend`：Spring Boot 后端工程
- `deploy`：MySQL 初始化脚本、Nginx 配置、部署说明

## 主要功能

- 游客浏览公开内容、分类与搜索
- 用户注册登录、发布富文本内容、上传图片和视频
- 内容支持 `公开 / 私密 / 草稿`
- 评论、回复、点赞、收藏
- 后台用户管理、内容管理、评论管理、分类管理、站点统计

## 运行要求

- 前端：`Node.js 20+`
- 后端：`Java 17+`、`Maven 3.9+`
- 数据库：`MySQL 8`

## 本地开发

### 1. 初始化 MySQL

执行 [deploy/mysql/schema.sql](/home/exercises/exercises/deploy/mysql/schema.sql) 中的脚本，创建数据库：

```sql
CREATE DATABASE xiaoshen_site DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

本机已按当前环境初始化了一个本地开发账号：

- 数据库：`xiaoshen_site`
- 用户名：`xiaoshen`
- 密码：`xiaoshen123`

### 2. 启动后端

```bash
cd backend
mvn spring-boot:run
```

默认配置：

- 端口：`8080`
- 数据库账号：`xiaoshen / xiaoshen123`
- 上传目录：`backend/uploads`
- 默认管理员账号：`admin`
- 默认管理员密码：`Admin@123`

### 3. 启动前端

```bash
cd frontend
npm install
npm run dev
```

默认地址：`http://localhost:5173`

## E2E 验收测试

仓库内已提供基于 `Playwright` 的端到端验收脚本，会自动拉起独立的前后端测试进程：

```bash
cd frontend
npm run e2e
```

默认测试端口：

- 前端：`http://127.0.0.1:15173`
- 后端：`http://127.0.0.1:18080`

环境前提：

- 本机可用 `Java 17+`、`Maven`
- 本机 `MySQL` 已启动
- 数据源默认使用 `xiaoshen_site / xiaoshen / xiaoshen123`

如需覆盖默认数据库配置，可在执行前传入 Spring 环境变量，例如：

```bash
SPRING_DATASOURCE_URL='jdbc:mysql://127.0.0.1:3306/xiaoshen_site?useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true' \
SPRING_DATASOURCE_USERNAME='xiaoshen' \
SPRING_DATASOURCE_PASSWORD='xiaoshen123' \
npm run e2e
```

说明：

- 验收脚本会创建唯一命名的测试用户、测试内容、测试分类和测试媒体
- 测试结束后会清理测试内容、分类和媒体
- 当前后端没有删除用户接口，因此测试用户账号会保留在本地开发库中

## Git 推送

仓库根目录已提供一键推送脚本：

```bash
./push.sh
```

首次使用时，需要先把远端仓库地址传进去：

```bash
./push.sh https://github.com/lan400/<your-repo>.git "feat: initial import"
```

脚本会自动执行：

- `git add -A`
- `git commit -m "<message>"`
- `git push -u origin <current-branch>`

后续只要远端 `origin` 已配置好，就可以直接执行：

```bash
./push.sh "feat: update homepage"
```

如果没有传提交信息，脚本会自动生成一个带时间戳的默认 commit message。

## 说明

- 当前仓库已在本机完成后端编译、前端构建与 `Playwright e2e` 验证。
- 前端代码已按 `Vite` 结构组织，可直接安装依赖后运行。
