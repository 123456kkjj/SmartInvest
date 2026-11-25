# ============================================================
# MinerU 3.4.5 CPU 版镜像(mineru-api FastAPI 服务, 监听 8000)
# 说明:
#  1) Docker Hub 无官方 opendatalab/mineru 镜像, 按官方 mineru[core] 方式本地构建:
#       cd devops/mineru && docker build -t mineru-cpu:latest .
#  2) 固定 3.4.5: 该版本 API 为 /tasks + /tasks/{task_id} + /tasks/{task_id}/result,
#     与前端 src/views/aiDoc/outline/components/service/mineru.ts 的契约一致
#     (4.x 已改为 /v1/tasks 的 JSON 上传协议, 接口不兼容)
#  3) 模型随镜像构建预下载(ModelScope 源), 运行时无需联网
# ============================================================
FROM python:3.10-slim-bookworm

ENV DEBIAN_FRONTEND=noninteractive \
    PYTHONUNBUFFERED=1 \
    PIP_DISABLE_PIP_VERSION_CHECK=1 \
    PIP_NO_CACHE_DIR=1 \
    LANG=C.UTF-8

# 系统依赖: OpenCV/GL、OpenMP、中日韩字体(OCR 渲染)
RUN apt-get update && apt-get install -y --no-install-recommends \
        libgl1 \
        libglib2.0-0 \
        libgomp1 \
        fonts-noto-core \
        fonts-noto-cjk \
        fontconfig \
    && fc-cache -fv \
    && rm -rf /var/lib/apt/lists/*

# 先装 CPU 版 torch + torchvision(版本需配对, 否则 torchvision::nms 失效)
RUN pip install --upgrade pip -i https://pypi.tuna.tsinghua.edu.cn/simple \
    && pip install torch torchvision --index-url https://download.pytorch.org/whl/cpu

# MinerU 核心包(pipeline 后端 + mineru-api 服务), 固定 3.4.5 保持 /tasks 协议
RUN pip install -U "mineru[core]==3.4.5" -i https://pypi.tuna.tsinghua.edu.cn/simple

# 预下载 pipeline 模型(国内 ModelScope 源)
RUN mineru-models-download -s modelscope -m pipeline

EXPOSE 8000

CMD ["mineru-api", "--host", "0.0.0.0", "--port", "8000"]
