# 前端开发指南 (Frontend API Guide)

## 1. 接口文档地址

- **后端 API (Java Spring Boot)**: http://localhost:8080/api/v1/swagger-ui.html
- **Python 模型 API**: http://127.0.0.1:8000/docs

> ⚠️ 注意: 后端接口请求前缀统一为 `/api/v1`（已在 `api.js` 中配置为 `API_BASE`）

---

## 2. 统一响应格式

后端所有接口均遵循以下 JSON 结构：

```javascript
// 响应结构
interface ApiResponse<T> {
  code: number;      // 业务状态码 (200=成功, 非200=失败)
  message: string;   // 提示信息
  data: T;           // 实际业务数据
}
```

### 2.1 推荐的前端请求拦截逻辑 (Fetch API 示例)

项目前端使用原生 **Fetch API** 实现（无 Axios、无 UI 框架）：

```javascript
// front/js/api.js

const API_BASE = 'http://localhost:8080/api/v1';

class ApiService {
    constructor() {
        this.baseUrl = API_BASE;
    }

    async request(endpoint, options = {}) {
        const url = `${this.baseUrl}${endpoint}`;
        const config = {
            headers: {
                'Content-Type': 'application/json',
                ...options.headers,
            },
            ...options,
        };

        const response = await fetch(url, config);
        const data = await response.json();

        if (data.code === 200) {
            return data.data;  // 直接返回 data 字段，减少前端层级
        }

        if (data.code === 401) {
            window.location.href = '/login';
            throw new Error('未登录');
        }

        throw new Error(data.message || '请求失败');
    }

    get(endpoint, params = {}) {
        const queryString = new URLSearchParams(params).toString();
        const url = queryString ? `${endpoint}?${queryString}` : endpoint;
        return this.request(url, { method: 'GET' });
    }

    post(endpoint, data) {
        return this.request(endpoint, {
            method: 'POST',
            body: JSON.stringify(data),
        });
    }
}

const api = new ApiService();
```

---

## 3. 鉴权说明

> ⚠️ **当前版本未实现用户鉴权功能**。所有 API 均为公开访问，无需 Token。如未来需要添加鉴权，请参考 4.2 节的预留设计。

### 3.1 当前状态

- ❌ 无登录接口
- ❌ 无 JWT Token 机制
- ❌ 无用户权限控制

### 3.2 预留设计（未来扩展）

如果后续需要添加用户鉴权，可采用以下方案：

1. 后端新增 `/auth/login` 接口，返回 JWT Token
2. 前端将 Token 存入 `localStorage`
3. 后续请求 Header 携带：`Authorization: Bearer <token>`
4. 后端新增 `@PreAuthorize` 注解保护接口

---

## 4. Python 模型 API

### 4.1 模型 API 接口（无需前端直接调用）

Python 模型 API (`http://127.0.0.1:8000`) **由 Java 后端内部调用**，前端不直接访问。

**POST `/predict`**

请求：
```json
{
  "code": "void getUser(char *name) { ... }"
}
```

响应：
```json
{
  "is_vulnerable": true,
  "probability": 0.873
}
```

### 4.2 模型状态检查

前端可通过后端 `/model/status` 接口间接获取模型运行状态：

```
GET /api/v1/model/status
```

响应：
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "model": "v1.0-mock",
    "status": "loaded",
    "mode": "api",
    "version": "1.0.0"
  }
}
```

| mode 字段 | 含义 |
|-----------|------|
| `"api"` | 正在调用 Python 模型 API（**当前状态**） |
| `"mock"` | 使用模拟数据（调试用） |

---

## 5. API 接口详情

### 5.1 检测模块

#### POST `/api/v1/detect` - 文本代码检测

**请求体 (JSON):**
```json
{
  "code": "void getUser(char *name) {\n    char cmd[128];\n    sprintf(cmd, \"SELECT * FROM users WHERE name = %s\", name);\n    db_exec(cmd);\n}",
  "fileName": "test.c",
  "language": "C"
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| `code` | string | ✅ | 待检测的代码文本 |
| `fileName` | string | ❌ | 文件名（用于语言识别和历史记录） |
| `language` | string | ❌ | 语言提示（如 "C", "Java"） |

**响应:**
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "verdict": "vulnerable",
    "confidence": 0.873,
    "vulnerabilityType": "潜在代码漏洞",
    "evidence": "基于模型分析",
    "explanation": "模型检测出当前代码存在漏洞风险，漏洞置信度: 87.30%"
  }
}
```

| verdict 字段 | 含义 |
|--------------|------|
| `"vulnerable"` | 检测到潜在漏洞 |
| `"safe"` | 代码安全 |
| `"error"` | API 调用失败 |

#### POST `/api/v1/detect/file` - 文件上传检测

**请求:** `multipart/form-data`
- `file`: 待检测的代码文件 (max 10MB)

**响应:** 同文本检测

---

### 5.2 历史记录模块

#### GET `/api/v1/history` - 获取检测历史列表

**请求参数 (Query):**
- `page`: 页码，从 0 开始 (默认 0)
- `size`: 每页数量 (默认 10)

**响应:**
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "content": [
      {
        "id": 1,
        "fileName": "test.c",
        "fileContent": "void getUser...",
        "verdict": "vulnerable",
        "confidence": 0.873,
        "vulnerabilityType": "潜在代码漏洞",
        "evidence": "基于模型分析",
        "explanation": "模型检测出当前代码存在漏洞风险...",
        "detectTime": "2026-03-21T10:30:00"
      }
    ],
    "totalElements": 100,
    "totalPages": 10,
    "number": 0,
    "size": 10
  }
}
```

#### GET `/api/v1/history/{id}` - 获取单条检测记录

**响应:**
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 1,
    "fileName": "test.c",
    "fileContent": "void getUser...",
    "verdict": "vulnerable",
    "confidence": 0.873,
    "vulnerabilityType": "潜在代码漏洞",
    "evidence": "基于模型分析",
    "explanation": "模型检测出当前代码存在漏洞风险...",
    "detectTime": "2026-03-21T10:30:00"
  }
}
```

---

### 5.3 系统模块

#### GET `/api/v1/health` - 健康检查

**响应:**
```json
{
  "code": 200,
  "message": "操作成功",
  "data": "UP"
}
```

---

## 6. 常见问题

- **Q: 接口报 404？**
  - A: 检查 URL 前缀是否包含 `/api/v1`。直接打开 `front/index.html` 后，在浏览器控制台确认请求 URL 格式正确。
- **Q: 接口报 400 Bad Request？**
  - A: 参数校验失败，请检查请求体字段类型与非空限制。
- **Q: 检测结果返回 "error"？**
  - A: Python 模型 API 未启动。请确保 `python model/app.py` 正在运行（端口 8000）。
- **Q: 返回结构不是 code/msg/data？**
  - A: 可能是系统底层崩溃 (500) 或路径错误，请截图发群里。

---

## 7. 本地开发启动

### 7.1 启动顺序（重要！）

必须按以下顺序启动所有服务：

**Step 1: 启动 Python 模型 API（端口 8000）**
```bash
cd model
pip install -r requirements.txt
python app.py
```
等待看到 `Uvicorn running on http://127.0.0.1:8000` 后进行下一步。

**Step 2: 启动 Java 后端（端口 8080）**
```bash
cd backend_ljy
./mvnw.cmd spring-boot:run
```
等待看到 `Started BackendApplication in ... seconds` 后进行下一步。

**Step 3: 打开前端页面**
直接在浏览器打开 `front/index.html`

### 7.2 一键启动（推荐）

双击 `scripts/start.bat`，脚本会自动按顺序启动 Python 模型 API → Java 后端 → 打开前端。

### 7.3 访问地址汇总

| 服务 | 地址 |
|------|------|
| 前端主页 | 打开 `front/index.html` |
| Java 后端 API | http://localhost:8080/api/v1 |
| Python 模型 API | http://127.0.0.1:8000 |
| Swagger 文档 | http://localhost:8080/api/v1/swagger-ui.html |
| H2 控制台 | http://localhost:8080/api/v1/h2-console |
| H2 JDBC URL | `jdbc:h2:file:./data/demo_db;AUTO_SERVER=TRUE` |
