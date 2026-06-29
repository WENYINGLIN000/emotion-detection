# =============================================
# Flask AI 服务 Dockerfile
# 用于 Render 部署（免费计划：512MB RAM 限制）
# =============================================

FROM python:3.10-slim

# 安装系统依赖（FFmpeg + OpenCV 依赖）
RUN apt-get update && apt-get install -y \
    ffmpeg \
    libgl1-mesa-glx \
    libglib2.0-0 \
    && rm -rf /var/lib/apt/lists/*

# 设置工作目录
WORKDIR /app

# 先复制依赖文件（利用 Docker 缓存层）
COPY requirements.txt .

# 安装 Python 依赖
RUN pip install --no-cache-dir -r requirements.txt

# 复制项目代码
COPY . .

# 创建必要的目录
RUN mkdir -p runs/video runs/imgBatch runs/resultBatch

# Render 会自动分配 PORT 环境变量
EXPOSE 5000

# 使用 gunicorn + eventlet 启动（支持 WebSocket + 流式传输）
# 免费计划建议只用 1 个 worker，减少内存占用
CMD ["sh", "-c", "gunicorn -k eventlet -w 1 -b 0.0.0.0:${PORT:-5000} --timeout 300 main:app"]
