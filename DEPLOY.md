# 🚀 免费部署指南

## 一、你需要注册的账号（全部免费）

| 平台 | 用途 | 注册链接 |
|------|------|----------|
| GitHub | 代码托管 | https://github.com/signup |
| Vercel | 部署前端 | https://vercel.com/signup （用GitHub登录） |
| Render | 部署后端 | https://render.com/register （用GitHub登录） |
| PlanetScale | MySQL数据库 | https://planetscale.com/signup （用GitHub登录） |

---

## 二、部署步骤（按顺序执行）

### 第1步：将代码上传到 GitHub

```bash
# 在项目根目录运行
git add .
git commit -m "初始化：情绪检测系统"
git branch -M main
git remote add origin https://github.com/你的用户名/emotion-detection.git
git push -u origin main
```

---

### 第2步：部署数据库（PlanetScale）⏱ 预计 10 分钟

1. 登录 PlanetScale，点击 **New database**
2. 数据库名称：`yolo_detect`，区域选 **Asia** 附近的
3. 创建后点击 **Connect** → 选择 **Prisma** 格式
4. 你会得到连接信息，记下来：
   ```
   host: aws.connect.psdb.cloud
   username: xxxxx
   password: xxxxx
   database: yolo_detect
   ```
5. 点击 **Console** → **Connect** 进入 SQL 控制台
6. 复制 `EmotionSql.sql` 的内容，粘贴执行建表
   - ⚠️ 删除文件末尾的存储过程（PlanetScale 不支持）
   - 只执行 CREATE TABLE 和 INSERT 语句

---

### 第3步：部署 Spring Boot 后端（Render）⏱ 预计 15 分钟

1. 登录 Render → Dashboard → **New +** → **Web Service**
2. 选择 **Build and deploy from a Git repository**
3. 连接你的 GitHub，选择 `emotion-detection` 仓库
4. 配置：
   ```
   Name: bishe-api
   Root Directory: Detection_springboot
   Environment: Docker
   ```
5. 设置环境变量（点击 Advanced → Environment Variables）：

   | 变量名 | 值 |
   |--------|-----|
   | `SPRING_DATASOURCE_URL` | `jdbc:mysql://aws.connect.psdb.cloud/yolo_detect?sslMode=VERIFY_IDENTITY` |
   | `SPRING_DATASOURCE_USERNAME` | PlanetScale 给你的用户名 |
   | `SPRING_DATASOURCE_PASSWORD` | PlanetScale 给你的密码 |
   | `QWEN_API_KEY` | 你的通义千问 API Key |
   | `FLASK_URL` | 先填 `https://bishe-flask.onrender.com`（等Flask部署后才知道） |
   | `FILE_IP` | 先填 `bishe-api.onrender.com` |

6. 选择 **Free** 计划，点击 **Create Web Service**
7. 等待构建完成（约 5-10 分钟）
8. 记下你的服务地址：`https://bishe-api.onrender.com`

---

### 第4步：部署 Flask AI 后端（Render）⏱ 预计 15 分钟

1. Render Dashboard → **New +** → **Web Service**
2. 选择同一个 GitHub 仓库
3. 配置：
   ```
   Name: bishe-flask
   Root Directory: Detection_flask
   Environment: Docker
   ```
4. 设置环境变量：

   | 变量名 | 值 |
   |--------|-----|
   | `DEEPSEEK_API_KEY` | 你的 DeepSeek API Key |
   | `QWEN_API_KEY` | 你的通义千问 API Key |
   | `SPRING_BOOT_URL` | `https://bishe-api.onrender.com` |

5. 选择 **Free** 计划，点击 **Create Web Service**
6. 等待构建完成
7. 记下地址：`https://bishe-flask.onrender.com`
8. **回到第3步**，更新 `FLASK_URL` 环境变量为这个地址

---

### 第5步：部署 Vue 前端（Vercel）⏱ 预计 5 分钟

1. 登录 Vercel → **Add New** → **Project**
2. 导入 GitHub 仓库
3. 配置：
   ```
   Framework: Vite
   Root Directory: Detection_vue
   Build Command: npm run build
   Output Directory: dist
   ```
4. 展开 **Environment Variables**：

   | 变量名 | 值 |
   |--------|-----|
   | `VITE_API_DOMAIN` | `https://bishe-api.onrender.com` |
   | `VITE_FLASK_URL` | `https://bishe-flask.onrender.com` |
   | `VITE_API_URL` | `https://bishe-api.onrender.com` |

5. 点击 **Deploy**
6. 部署完成！你会得到地址如 `https://bishe.vercel.app`

---

### 第6步：跨域配置 + 测试

#### 6.1 更新 CORS 配置

**在 Render Dashboard 更新 Spring Boot 的 CorsConfig：**
当前的配置已经允许所有来源（`addAllowedOrigin("*")`），所以不需要修改。

但 Flask 的 Socket.IO 需要更新（在 Render 控制台添加环境变量后会自动生效）。

#### 6.2 测试清单
- [ ] 打开 Vercel 地址，能看到登录页
- [ ] 用 `admin/admin` 登录
- [ ] 上传一张图片进行情绪检测
- [ ] 检查 AI 建议是否正常生成
- [ ] 测试 AI 对话功能

---

## 三、常见问题

### Q: Render 免费计划会休眠吗？
**会的。** 15 分钟没有请求就会休眠，下次请求需要 30-60 秒冷启动。

### Q: 如何让 Render 不休眠？
可以用 [UptimeRobot](https://uptimerobot.com/)（免费）每 14 分钟 ping 一次你的服务。

### Q: YOLO 模型在免费服务器上能跑吗？
能跑，但比较慢。CPU 模式下单张图片约 1-3 秒。Render 免费计划有 512MB RAM，足够运行。

### Q: 视频检测能正常用吗？
可以用，但 FFmpeg 转换会很慢。建议只用图片检测功能。

### Q: 部署后要修改代码怎么操作？
修改代码 → `git add .` → `git commit` → `git push`，Render 和 Vercel 会自动重新部署。

---

## 四、自定义域名（可选）

如果需要自己的域名：
1. 在 [阿里云](https://wanwang.aliyun.com/) 或 [腾讯云](https://dnspod.cn/) 购买域名
2. 在 Vercel 设置中添加自定义域名
3. ⚠️ **国内域名需要 ICP 备案**，如果不想备案就用 Vercel 的免费域名
