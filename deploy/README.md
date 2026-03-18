# 生产部署说明

目标域名：`mistdawn1008.com`

目标服务器 IP：`106.54.165.69`

## 结构

- 当前服务器走宿主机部署
- 宿主机 `nginx` 负责公网入口、域名和 HTTPS
- 前端构建产物发布到 `/var/www/mistdawn1008.com/current`
- 后端 Java 服务监听 `127.0.0.1/0.0.0.0:8080`
- MySQL 本机提供服务

这样处理后，业务代码更新不会和域名、证书耦合在一起。

## 第一步：域名解析

在你的域名服务商后台添加：

- `A` 记录：主机记录 `@`，值 `106.54.165.69`
- 可选 `A` 记录：主机记录 `www`，值 `106.54.165.69`

等待解析生效后再申请证书。

同时确认服务器安全组或防火墙已放行：

- TCP 80
- TCP 443

## 第二步：安装宿主机 Nginx 和 Certbot

Ubuntu 22.04 可执行：

```bash
sudo apt update
sudo apt install -y nginx certbot python3-certbot-nginx
```

## 第三步：安装后端 systemd 服务

在项目根目录执行：

```bash
cd /home/exercises/exercises
chmod +x deploy/scripts/deploy-host.sh deploy/scripts/run-backend.sh
sudo cp deploy/systemd/xiaoshen-backend.service /etc/systemd/system/xiaoshen-backend.service
sudo systemctl daemon-reload
sudo systemctl enable xiaoshen-backend
```

## 第四步：构建并发布前后端

```bash
cd /home/exercises/exercises
sudo bash deploy/scripts/deploy-host.sh
```

这一步会：

- 构建前端并发布到 `/var/www/mistdawn1008.com/current`
- 打包后端 jar
- 如果 `xiaoshen-backend.service` 已安装，则自动重启后端

## 第五步：下发 Nginx 站点配置

先把仓库里的配置复制到 Nginx：

```bash
sudo cp /home/exercises/exercises/deploy/nginx/site.conf /etc/nginx/sites-available/mistdawn1008.com
sudo ln -sf /etc/nginx/sites-available/mistdawn1008.com /etc/nginx/sites-enabled/mistdawn1008.com
sudo nginx -t
sudo systemctl reload nginx
```

如果默认站点还占着端口，可以先移除：

```bash
sudo rm -f /etc/nginx/sites-enabled/default
sudo nginx -t
sudo systemctl reload nginx
```

## 第六步：签发 HTTPS 证书

DNS 生效后执行：

```bash
sudo certbot --nginx -d mistdawn1008.com -d www.mistdawn1008.com
```

如果你不打算启用 `www`，就执行：

```bash
sudo certbot --nginx -d mistdawn1008.com
```

`certbot --nginx` 会自动把 `/etc/nginx/sites-available/mistdawn1008.com` 扩展成 HTTPS 配置，并追加 80 到 443 的跳转。

## 第七步：验证

验证以下地址：

- `http://mistdawn1008.com`
- `https://mistdawn1008.com`
- `https://mistdawn1008.com/api/public/home`

## 后续更新

以后改代码并重新上线，通常只需要：

```bash
cd /home/exercises/exercises
sudo bash deploy/scripts/deploy-host.sh
```

通常不需要再改：

- DNS
- 域名
- HTTPS 证书配置
- Nginx 站点配置

只有这些场景才会额外调整：

- 更换域名
- 更换服务器
- 修改对外端口
- 更换反向代理方案

## Docker 方案

如果后面你想把部署切成容器化，仓库里也保留了：

- `deploy/docker-compose.prod.yml`

那套适合后续独立整理成完整容器部署，但对当前这台机器来说，先走宿主机 Nginx 会更快。
