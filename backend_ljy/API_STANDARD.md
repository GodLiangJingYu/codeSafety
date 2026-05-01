# API 规范与开发文档

> **版本**: 2.0.0
> **适用范围**: 后端开发团队

## 1. 核心原则

- **统一响应格式**：所有接口必须返回 `Result<T>` 结构
- **RESTful 风格**：遵循 HTTP 动词语义 (GET/POST/PUT/DELETE)
- **参数校验**：入参必须使用 `@Valid` + JSR-303 注解校验
- **异常处理**：全局拦截异常，禁止直接抛出 500 堆栈给前端

## 2. 统一响应结构

所有接口的返回 JSON 结构如下：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": { ... }
}
```

### 2.1 常用状态码

| Code | 说明 |
|:-----|:-----|
| 200 | 请求成功 |
| 400 | 参数错误/校验失败 |
| 401 | 未登录/Token失效 |
| 403 | 权限不足 |
| 404 | 资源不存在 |
| 500 | 系统内部错误 |

## 3. Java 23 开发规范

### 3.1 DTO（数据传输对象）

使用 Java 16+ 引入的 **Record** 特性，减少样板代码。禁止在 Controller 层直接接收 Entity。

**推荐写法（来自实际代码）：**

```java
// dto/request/DetectTextReq.java
public record DetectTextReq(
    @NotBlank(message = "代码不能为空")
    String code,

    String fileName,

    String language
) {}
```

### 3.2 变量定义

使用 `var` 进行类型推断，保持代码简洁：

```java
var result = detectionService.detect(req);
```

### 3.3 Controller 规范

必须使用 Swagger 注解 `@Operation` 和 `@Tag`。

**推荐写法（来自实际代码）：**

```java
@Tag(name = "检测模块", description = "漏洞检测相关接口")
@RestController
@RequestMapping("/detect")
public class DetectionController {

    private final DetectionService detectionService;

    public DetectionController(DetectionService detectionService) {
        this.detectionService = detectionService;
    }

    @Operation(summary = "文本代码检测", description = "对提交的代码文本进行漏洞检测")
    @PostMapping
    public Result<DetectRes> detect(
            @RequestBody @Valid DetectTextReq req
    ) {
        DetectRes result = detectionService.detect(req);
        return Result.success(result);
    }
}
```

### 3.4 Service 层规范

业务逻辑写在 `Service` 层。**禁止在 Controller 中直接写业务逻辑**。

```java
@Service
@Transactional
public class ApiDetectionServiceImpl implements DetectionService {

    private final DetectionHistoryRepository historyRepository;
    private final RestTemplate restTemplate;

    public ApiDetectionServiceImpl(DetectionHistoryRepository historyRepository) {
        this.historyRepository = historyRepository;
        this.restTemplate = new RestTemplate();
    }

    @Override
    public DetectRes detect(DetectTextReq req) {
        // 调用 Python 模型 API
        String pythonApiUrl = "http://127.0.0.1:8000/predict";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        Map<String, String> requestBody = Map.of("code", req.code());
        HttpEntity<Map<String, String>> request = new HttpEntity<>(requestBody, headers);
        ResponseEntity<Map> response = restTemplate.postForEntity(pythonApiUrl, request, Map.class);

        // 处理响应并保存历史记录...
        return result;
    }
}
```

## 4. 异常处理

业务逻辑中的错误应通过 `Result.error()` 返回标准 JSON，而非直接抛出异常：

```java
// 好的做法：返回统一错误响应
if (body == null || body.isEmpty()) {
    return Result.error(500, "Python 模型 API 返回异常");
}

// 不推荐：直接抛出未处理异常
// throw new RuntimeException("API 调用失败");
```

## 5. 与 Python 模型 API 的集成

### 5.1 调用方式

Java 后端通过 `RestTemplate` 调用 Python FastAPI：

```java
String pythonApiUrl = "http://127.0.0.1:8000/predict";

HttpHeaders headers = new HttpHeaders();
headers.setContentType(MediaType.APPLICATION_JSON);

Map<String, String> requestBody = Map.of("code", code);
HttpEntity<Map<String, String>> request = new HttpEntity<>(requestBody, headers);

ResponseEntity<Map> response = restTemplate.postForEntity(
    pythonApiUrl, request, Map.class
);
```

### 5.2 健康检查

在启动后端之前，确保 Python 模型 API 可用：

```bash
# 检查模型 API 是否就绪
curl http://127.0.0.1:8000/docs
```

### 5.3 错误处理策略

当 Python 模型 API 不可用时，`ApiDetectionServiceImpl` 会捕获异常并返回 `verdict: "error"` 的结果，前端应展示友好错误提示。

## 6. 文件结构参考

```
backend_ljy/src/main/java/com/backend/ljy/
├── controller/
│   ├── DetectionController.java   # 检测接口（POST /detect, /detect/file）
│   ├── HistoryController.java     # 历史记录（GET /history, /history/{id}）
│   └── SystemController.java      # 系统接口（GET /health, /model/status）
├── service/
│   ├── DetectionService.java      # 检测服务接口
│   └── impl/
│       ├── ApiDetectionServiceImpl.java   # Python API 调用实现（当前使用）
│       └── MockDetectionServiceImpl.java  # Mock 实现（调试用）
├── dto/
│   ├── request/
│   │   └── DetectTextReq.java     # 检测请求 DTO
│   └── response/
│       └── DetectRes.java         # 检测结果 DTO
├── entity/
│   └── DetectionHistory.java      # 检测历史实体
├── repository/
│   └── DetectionHistoryRepository.java
└── common/
    └── result/
        └── Result.java            # 统一响应封装
```
