# 代码漏洞检测平台

基于图神经网络（GNN）的代码漏洞检测系统，提供代码检测、历史记录和可视化分析功能。

---

## 📂 项目结构概览

```
.
├── README.md                  # 当前位置（项目概览 & 使用指南）
│
├── model/                     # 🤖 AI 模型层（Python + PyTorch GNN）
│   ├── app.py                 # FastAPI 推理服务（HTTP 接口，端口 8000）
│   ├── train_gnn.py           # GNN 模型训练脚本
│   ├── requirements.txt       # Python 依赖
│   ├── checkpoints/            # 模型权重文件
│   │   ├── vuln_gcn_final.pt  # 已训练模型
│   │   └── metrics.json       # 训练指标
│   └── README.md              # 模型层详细文档
│
├── backend_ljy/               # 🚀 后端服务（Spring Boot 3 + Java 23）
│   ├── src/                   # 源代码目录
│   │   ├── main/java/         # Java 源代码
│   │   │   └── com/backend/ljy/
│   │   │       ├── controller/     # REST 控制器
│   │   │       ├── service/         # 业务逻辑层（含 Python API 调用）
│   │   │       ├── entity/          # 数据库实体
│   │   │       ├── dto/             # 数据传输对象
│   │   │       ├── repository/      # 数据访问层
│   │   │       ├── common/          # 通用组件（结果封装）
│   │   │       └── config/          # 配置类
│   │   └── resources/
│   │       └── application.yml       # 应用配置
│   ├── pom.xml                # Maven 项目配置
│   ├── mvnw / mvnw.cmd       # Maven Wrapper 脚本
│   ├── API_STANDARD.md        # API 接口规范
│   ├── FRONTEND_GUIDE.md      # 前端开发指南
│   └── data/                  # H2 数据库文件
│
├── front/                     # 🌐 前端页面（原生 JavaScript SPA）
│   ├── index.html             # 主页面
│   ├── css/
│   │   └── style.css          # 全局样式
│   └── js/
│       ├── app.js             # 主应用逻辑（路由、视图渲染）
│       ├── api.js             # API 服务层（Fetch 封装）
│       ├── theme.js           # 主题管理（深浅色模式切换）
│       ├── utils.js           # 工具函数
│       └── pages/             # 页面模块
│           ├── dashboard.js    # 数据看板
│           ├── detect.js       # 代码检测
│           └── history.js      # 检测历史
│
├── data/                      # 💾 数据目录
│   └── demo_db.mv.db          # H2 数据库文件（自动生成）
│
├── scripts/                   # 📜 启动脚本
│   ├── start.bat              # 一键启动脚本（模型 API + 后端 + 前端）
│   └── stop.bat               # 停止后端服务
│
├── docs/                      # 📖 开发文档
│   ├── 前后端说明.md           # 架构设计说明
│   └── GIT_GUIDE.md           # Git 工作流指南
│
└── .sisyphus/                 # 🤖 AI 配置与上下文记忆
    ├── AI_COMMIT_CONVENTION.md
    ├── AI_INIT_WORKFLOW.md
    ├── OpenCode-Init-Prompt.md
    ├── 分工.md                 # 团队分工文档
    ├── plans/                  # AI 规划文档
    └── drafts/                 # AI 工作草稿
```

### 关键目录说明

- **`model/`**：
  Python AI 模型服务层，提供漏洞检测推理能力。
  - 端口：8000
  - 框架：FastAPI + PyTorch
  - 模型：链式 GCN（Graph Convolutional Network）
  - 调用方式：Java 后端通过 HTTP 调用（`ApiDetectionServiceImpl`）

- **`backend_ljy/`**：
  Spring Boot 3 后端服务，调度模型推理并提供 RESTful API。
  - 端口：8080
  - 上下文路径：`/api/v1`
  - 数据库：H2（文件模式）
  - API 文档：Swagger UI

- **`front/`**：
  原生 JavaScript 前端（无框架），单页应用架构。
  - 支持文本和文件上传检测
  - 实时数据可视化（Dashboard）
  - 检测历史记录管理
  - 深浅色主题切换

- **`scripts/`**：
  便捷启动脚本，一键启动整个系统。
  - `start.bat`：自动按顺序启动 Python 模型 API → Java 后端 → 打开前端

- **`docs/`**：
  开发团队的指南和架构文档。
  - `前后端说明.md`：详细架构设计说明
  - `GIT_GUIDE.md`：Git 单分支协作指南

- **`.sisyphus/`**：
  AI 代理的"大脑"文件夹，存储代理必须遵守的规则。
  - **除非必要，请勿手动编辑** `plans/` 或 `drafts/` 中的文件

---

## 🚀 快速启动

### 方式一：使用启动脚本（推荐）

双击 `scripts/start.bat` 即可自动启动全部服务（Python 模型 API → Java 后端 → 浏览器打开前端）。

### 方式二：手动启动

**Step 1 - Python 模型 API（必须先启动）：**
```bash
cd model
pip install -r requirements.txt
python app.py
```

**Step 2 - Java 后端：**
```bash
cd backend_ljy
./mvnw.cmd spring-boot:run
```

**Step 3 - 前端页面：**
直接在浏览器打开 `front/index.html`

---

## 📊 常用服务地址

| 服务名称 | 访问地址 |
|:---|:---|
| **前端主页** | 浏览器打开 `front/index.html` |
| **后端 API 根路径** | `http://localhost:8080/api/v1` |
| **Python 模型 API** | `http://127.0.0.1:8000` |
| **Swagger API 文档** | `http://localhost:8080/api/v1/swagger-ui.html` |
| **H2 数据库控制台** | `http://localhost:8080/api/v1/h2-console` |

> **H2 控制台登录信息：**
> * **JDBC URL**: `jdbc:h2:file:./data/demo_db;AUTO_SERVER=TRUE`
> * **User Name**: `sa`
> * **Password**: (留空)

---

## 🛠️ 技术栈

### 模型层
- **语言**：Python 3.10+
- **深度学习框架**：PyTorch
- **模型架构**：链式 GCN（Graph Convolutional Network）
- **推理服务**：FastAPI + Uvicorn

### 后端
- **框架**：Spring Boot 3.4.3
- **语言**：Java 23
- **数据库**：H2 Database（文件模式）
- **ORM**：Spring Data JPA
- **HTTP 客户端**：RestTemplate（调用 Python 模型 API）
- **API 文档**：SpringDoc OpenAPI (Swagger)

### 前端
- **架构**：原生 JavaScript SPA（无框架）
- **样式**：CSS 变量 + 响应式设计
- **主题**：深浅色模式切换
- **API 调用**：Fetch API

---

## ⚠️ 注意事项

1. **启动顺序**：必须先启动 Python 模型 API（8000），再启动 Java 后端（8080）
2. **Java 版本**：需要 Java 23 或更高版本
3. **端口占用**：确保 8080 和 8000 端口未被占用
4. **首次启动**：首次启动可能需要下载 Maven 依赖，耗时较长

---

## 🌿 Git 工作流

> 本项目采用**单分支模型（Trunk-Based Development）**，详细指南请参考 `docs/GIT_GUIDE.md`。

核心原则：
1. **快进快出**：改完一个功能/修复马上提交，不要憋大招
2. **永远最新**：写代码前、提交前，**必须**先拉取最新代码

---

*更新时间: 2026-04-10*
