# Backend v1 Plan (Java 23 + Spring Boot 3)

## TL;DR

> **Quick Summary**: 构建基于 Java 23 和 Spring Boot 3 的漏洞检测后端 v1 版本。重点实现 API 骨架、H2 持久化、Mock 漏洞检测逻辑和 Swagger 接口文档，为前端开发提供稳定接口。
> 
> **Deliverables**: 
> - H2 本地文件数据库配置与 JPA 集成
> - 检测历史 (History) 的 CRUD 接口
> - 漏洞检测模拟 (Mock Detect) 接口 (支持纯文本和文件上传)
> - 系统与模型健康状态接口 (/health, /model/status)
> - 基于 JUnit 5 的服务层自动化测试
> 
> **Estimated Effort**: Medium
> **Parallel Execution**: YES - 3 waves
> **Critical Path**: Database Setup → Entity & Repository → Service Layer → Controller Layer

---

## Context

### Original Request
用户作为【成员 C】后端 API 指挥官，要求使用 Java 23 搭建后端骨架，包含规范、接口文档并完成核心的 API 开发。

### Interview Summary
**Key Discussions**:
- **Model Invocation**: 暂时只做 Mock (Mock only for now, integration later)
- **Core API Features**: `/detect`, `/detect/mock`, `/health`, `/model/status`, File Upload, History/Report
- **Return Fields**: 总体结论、置信度、漏洞类型、行号片段、解释说明
- **Testing**: 需要自动化测试 (JUnit 5)
- **Storage**: 轻量级数据库 (H2 - File based)

### Metis Review
**Identified Gaps** (addressed):
- ORM 框架选择: 决定使用 Spring Data JPA (最快适配 H2)
- H2 模式: 决定使用 File-based (`jdbc:h2:file:./data/demo_db`) 以便重启不丢失数据
- 文件存储: 不持久化上传的源码文件，仅将其读入内存进行检测，存检测结果
- 接口并发: 采用同步返回 (Synchronous)，因为 Mock 模式下处理极快

---

## Work Objectives

### Core Objective
完成漏洞检测平台的后端 API V1 版，提供稳定的 Mock 推理接口和历史记录持久化能力，使得前端可以完全脱离真实模型进行开发和联调。

### Concrete Deliverables
- `com.backend.ljy.entity` 目录及其 JPA 实体类 (DetectionHistory)
- `com.backend.ljy.repository` 目录及其 JPA Repositories
- `com.backend.ljy.service` 目录，特别是 `DetectionService` (含 mock 逻辑)
- `com.backend.ljy.controller` 目录，暴露上述功能
- 针对 Service 的 JUnit 5 测试用例

### Definition of Done
- [x] 所有接口符合 `Result<T>` 统一格式
- [x] `mvn test` 能够跑通所有服务层测试
- [x] 启动后，Swagger 可以正常访问并展示所有接口

### Must Have
- 面向接口编程 (`DetectionService` 接口与 `MockDetectionServiceImpl` 实现类)，以便后期无缝替换为真实 Python 模型调用。
- JPA 自动生成表结构。
- 完善的 Swagger / @Operation 注解。

### Must NOT Have (Guardrails)
- 不要编写真实的 Python 脚本调用逻辑 (仅 Mock)。
- 不要引入 MySQL、Redis 等复杂中间件。
- 不要引入复杂的 Security 鉴权框架 (当前阶段不需要用户登录)。

---

## Verification Strategy (MANDATORY)

> **ZERO HUMAN INTERVENTION** — ALL verification is agent-executed. No exceptions.

### Test Decision
- **Infrastructure exists**: YES (spring-boot-starter-test)
- **Automated tests**: Tests-after
- **Framework**: JUnit 5 + Mockito

### QA Policy
Every task MUST include agent-executed QA scenarios.
- **API/Backend**: Use Bash (curl) — Send requests, assert status + response fields
- **Unit Tests**: Use Bash — `mvn test -Dtest=ClassName`

---

## Execution Strategy

### Parallel Execution Waves

```text
Wave 1 (Start Immediately — Database & Entity Foundation):
├── Task 1: Add JPA & H2 Dependencies + application.yml Config [quick]
├── Task 2: Create DetectionHistory Entity & Repository [quick]
├── Task 3: Create DTOs (Request/Response) using Java Records [quick]

Wave 2A (After Wave 1 — Services & Logic):
├── Task 4: DetectionService Interface & Mock Implementation [deep]
├── Task 5: HistoryService for fetching/saving records [quick]

Wave 2B (After Wave 2A — Testing):
├── Task 6: JUnit 5 Tests for Services [quick]

Wave 3 (After Wave 2B — Controllers):
├── Task 7: DetectionController & HistoryController [unspecified-high]
├── Task 8: SystemController (/health, /model/status) [quick]

Wave FINAL (After ALL tasks — 4 parallel reviews):
├── Task F1: Plan compliance audit (oracle)
├── Task F2: Code quality review (unspecified-high)
├── Task F3: Real manual QA (unspecified-high)
└── Task F4: Scope fidelity check (deep)
```

### Dependency Matrix
- **1-3**: — — 4, 5, 6, 7
- **4**: 2, 3 — 6, 7
- **5**: 2, 3 — 6, 7
- **6**: 4, 5 — 8
- **7**: 4, 5 — F1-F4
- **8**: — — F1-F4

- [x] 1. 添加 JPA 与 H2 依赖及配置

  **What to do**:
  - 在 `backend_ljy/pom.xml` 中添加 `spring-boot-starter-data-jpa` 和 `h2` database 依赖。
  - 在 `backend_ljy/src/main/resources/application.yml` 中配置 H2 DataSource (`jdbc:h2:file:./data/demo_db;AUTO_SERVER=TRUE`)。
  - 配置 JPA `hibernate.ddl-auto: update`，开启 SQL 打印 (`show-sql: true`)。
  - 配置 H2 Console (path: `/h2-console`, enabled: true)。
  - 配置 `spring.servlet.multipart.max-file-size: 10MB` 和 `max-request-size: 10MB` 以支持文件上传。

  **Must NOT do**:
  - 不要引入 MySQL 驱动。

  **Recommended Agent Profile**:
  - **Category**: `quick`
    - Reason: 仅修改依赖和配置文件。
  - **Skills**: []

  **Parallelization**:
  - **Can Run In Parallel**: YES
  - **Parallel Group**: Wave 1
  - **Blocks**: Task 2, Task 4
  - **Blocked By**: None

  **References**:
  - `pom.xml` - Add dependencies here.
  - `application.yml` - Add db config here.

  **Acceptance Criteria**:
  - [ ] pom.xml contains spring-boot-starter-data-jpa and h2.
  - [ ] application.yml contains h2 file configuration and multipart sizes.

  **QA Scenarios**:
  ```
  Scenario: Start application and verify H2 console is reachable
    Tool: Bash
    Preconditions: Maven dependencies resolved
    Steps:
      1. run `mvn spring-boot:run &` and wait 10 seconds.
      2. run `curl -s http://localhost:8080/api/v1/h2-console/` (注意结尾的斜杠或者具体配置)
    Expected Result: Returns HTML containing "H2 Console".
    Failure Indicators: Connection refused or 404.
    Evidence: .sisyphus/evidence/task-1-h2-console.txt
  ```

- [x] 2. 创建 DetectionHistory 实体类与 Repository

  **What to do**:
  - 创建 `com.backend.ljy.entity.DetectionHistory` 实体类，使用 `@Entity` 和 `@Table(name="detection_history")` 注解。
  - 字段包括: `id` (Long, PK, Auto), `fileName` (String), `fileContent` (使用 `@Column(columnDefinition = "TEXT")` 以存储长代码), `verdict` (String: safe/vulnerable/unknown), `confidence` (Double), `vulnerabilityType` (String), `evidence` (`@Column(columnDefinition = "TEXT")`), `explanation` (`@Column(columnDefinition = "TEXT")`), `detectTime` (LocalDateTime)。
  - 增加 `@PrePersist` 回调方法自动设置 `detectTime = LocalDateTime.now()`。
  - 创建 `com.backend.ljy.repository.DetectionHistoryRepository` 继承 `JpaRepository`。

  **Must NOT do**:
  - 不要写复杂的关联查询，单表即可。

  **Recommended Agent Profile**:
  - **Category**: `quick`
    - Reason: 简单的 JPA 样板代码。
  - **Skills**: []

  **Parallelization**:
  - **Can Run In Parallel**: YES
  - **Parallel Group**: Wave 1
  - **Blocks**: Task 4, Task 5
  - **Blocked By**: None

  **References**:
  - JPA Entity patterns.

  **Acceptance Criteria**:
  - [ ] DetectionHistory.java has @Entity and @Id.
  - [ ] DetectionHistoryRepository.java extends JpaRepository.

  **QA Scenarios**:
  ```
  Scenario: Check syntax compilation
    Tool: Bash
    Preconditions: Entity and Repository written
    Steps:
      1. run `mvn compiler:compile`
    Expected Result: BUILD SUCCESS
    Failure Indicators: BUILD FAILURE
    Evidence: .sisyphus/evidence/task-2-compile.txt
  ```

- [x] 3. 创建 Record DTOs

  **What to do**:
  - 创建 `com.backend.ljy.dto.request.DetectTextReq` record: `(String code, String fileName, String language)`.
  - 创建 `com.backend.ljy.dto.response.DetectRes` record: `(String verdict, Double confidence, String vulnerabilityType, String evidence, String explanation)`.

  **Must NOT do**:
  - 不要使用 Lombok 的 @Data 或者是传统的 Get/Set 类，严格按照 `API_STANDARD.md` 要求使用 JDK `record`。

  **Recommended Agent Profile**:
  - **Category**: `quick`
    - Reason: 仅定义两个简单的 Record。
  - **Skills**: []

  **Parallelization**:
  - **Can Run In Parallel**: YES
  - **Parallel Group**: Wave 1
  - **Blocks**: Task 4, Task 7
  - **Blocked By**: None

  **References**:
  - `backend_ljy/API_STANDARD.md` - For Record syntax.

  **Acceptance Criteria**:
  - [ ] DetectTextReq and DetectRes are defined as `public record`.

  **QA Scenarios**:
  ```
  Scenario: Check syntax compilation
    Tool: Bash
    Preconditions: DTOs written
    Steps:
      1. run `mvn compiler:compile`
    Expected Result: BUILD SUCCESS
    Failure Indicators: BUILD FAILURE
    Evidence: .sisyphus/evidence/task-3-compile.txt
  ```

- [x] 4. 编写 DetectionService 接口与 Mock 实现

  **What to do**:
  - 创建接口 `com.backend.ljy.service.DetectionService`。
  - 方法 `DetectRes detect(DetectTextReq req)` 和 `DetectRes detectFile(MultipartFile file)`。
  - 创建实现类 `com.backend.ljy.service.impl.MockDetectionServiceImpl` 加上 `@Service`。
  - 实现逻辑：检查入参，如果不为空，则模拟 500ms 延迟，返回固定的 mock 检测结果 (比如 `verdict="vulnerable"`, `confidence=0.95`, `vulnerabilityType="SQL Injection"`, `evidence="line 4: execute(sql)"`, `explanation="Detected unsanitized input"` )。
  - 模拟检测完成后，将入参和结果组装为 `DetectionHistory` 实体，调用 `DetectionHistoryRepository.save()` 保存到 H2 数据库中。

  **Must NOT do**:
  - 不要尝试去调用 python 命令，严格只写 Thread.sleep(500) 的 mock 逻辑。

  **Recommended Agent Profile**:
  - **Category**: `deep`
    - Reason: 需要将请求参数、数据库保存以及 Mock 返回逻辑串联起来。
  - **Skills**: []

  **Parallelization**:
  - **Can Run In Parallel**: YES
  - **Parallel Group**: Wave 2A
  - **Blocks**: Task 6, Task 7
  - **Blocked By**: Task 1, Task 2, Task 3

  **References**:
  - `DetectionHistoryRepository.java`, `DetectTextReq.java`, `DetectRes.java`.

  **Acceptance Criteria**:
  - [ ] `MockDetectionServiceImpl.java` correctly implements `DetectionService`.

  **QA Scenarios**:
  ```
  Scenario: Check syntax compilation
    Tool: Bash
    Preconditions: Service written
    Steps:
      1. run `mvn compiler:compile`
    Expected Result: BUILD SUCCESS
    Evidence: .sisyphus/evidence/task-4-compile.txt
  ```

- [x] 5. 编写 HistoryService

  **What to do**:
  - 创建 `com.backend.ljy.service.HistoryService` 和 `HistoryServiceImpl`。
  - 提供 `Page<DetectionHistory> getHistory(int page, int size)` 获取历史记录分页数据。
  - 提供 `DetectionHistory getHistoryById(Long id)`。

  **Must NOT do**:
  - 不要写复杂的组合查询。

  **Recommended Agent Profile**:
  - **Category**: `quick`
    - Reason: 基础的 CRUD 封装。
  - **Skills**: []

  **Parallelization**:
  - **Can Run In Parallel**: YES
  - **Parallel Group**: Wave 2A
  - **Blocks**: Task 7
  - **Blocked By**: Task 2

  **References**:
  - Spring Data JPA Pageable.

  **Acceptance Criteria**:
  - [ ] `HistoryServiceImpl.java` fetches Page and single items.

  **QA Scenarios**:
  ```
  Scenario: Check syntax compilation
    Tool: Bash
    Preconditions: Service written
    Steps:
      1. run `mvn compiler:compile`
    Expected Result: BUILD SUCCESS
    Evidence: .sisyphus/evidence/task-5-compile.txt
  ```

- [x] 6. 编写 JUnit 5 自动化测试

  **What to do**:
  - 在 `src/test/java/com/backend/ljy/service` 下编写 `MockDetectionServiceImplTest.java`。
  - 使用 `@SpringBootTest` 和 `@Autowired` 注入 Service。
  - 测试 `detect` 方法：传入虚拟的 Req，断言返回结果的 verdict 字段不为空，并验证数据库中 record 数量增加 1 且能查询出相应的数据。

  **Must NOT do**:
  - 不要求使用 Mockito，可以直接连 H2 数据库跑集成测试（更适合初学者大创）。

  **Recommended Agent Profile**:
  - **Category**: `quick`
    - Reason: 简单的集成测试，无需复杂 Mock。
  - **Skills**: []

  **Parallelization**:
  - **Can Run In Parallel**: YES
  - **Parallel Group**: Wave 2B
  - **Blocks**: None
  - **Blocked By**: Task 4, Task 5

  **References**:
  - JUnit 5 / SpringBootTest.

  **Acceptance Criteria**:
  - [ ] `mvn test -Dtest=MockDetectionServiceImplTest` passes.

  **QA Scenarios**:
  ```
  Scenario: Run Unit Test
    Tool: Bash
    Preconditions: Tests written
    Steps:
      1. run `mvn test -Dtest=MockDetectionServiceImplTest`
    Expected Result: Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
    Evidence: .sisyphus/evidence/task-6-test.txt
  ```

- [x] 7. 编写 Detection 与 History Controllers

  **What to do**:
  - 创建 `com.backend.ljy.controller.DetectionController`，添加 `@RestController`, `@RequestMapping("/detect")`, `@Tag(name = "检测模块")`。
  - 增加 POST `/` (接收 `@RequestBody DetectTextReq req`)。
  - 增加 POST `/file` (接收 `@RequestPart("file") MultipartFile file`)。
  - 创建 `com.backend.ljy.controller.HistoryController`，`@RequestMapping("/history")`, `@Tag(name = "历史记录模块")`。
  - 增加 GET `/` (分页获取历史) 和 GET `/{id}`。
  - 全部方法必须包装在统一的 `Result.success(...)` 中返回。
  - 为所有方法添加 Swagger 注解 `@Operation(summary = "...")`。

  **Must NOT do**:
  - 不要返回原生 ResponseEntity 或裸对象，必须用 `Result<T>` 包裹。

  **Recommended Agent Profile**:
  - **Category**: `unspecified-high`
    - Reason: Web 层接口开发，需要严格符合 Result 封装格式和 Swagger 标准。
  - **Skills**: []

  **Parallelization**:
  - **Can Run In Parallel**: YES
  - **Parallel Group**: Wave 3
  - **Blocks**: F1-F4
  - **Blocked By**: Task 4, Task 5

  **References**:
  - `backend_ljy/API_STANDARD.md`
  - `Result.java`

  **Acceptance Criteria**:
  - [ ] Controllers are annotated correctly.
  - [ ] Methods return `Result<T>`.

  **QA Scenarios**:
  ```
  Scenario: Test /detect endpoint
    Tool: Bash
    Preconditions: Application is running (`mvn spring-boot:run &`)
    Steps:
      1. run `curl -X POST -H "Content-Type: application/json" -d '{"code":"test"}' http://localhost:8080/api/v1/detect/`
    Expected Result: JSON response with code=200 and data.verdict correctly populated.
    Evidence: .sisyphus/evidence/task-7-curl-detect.txt
  ```

- [x] 8. 编写 SystemController 

  **What to do**:
  - 创建 `com.backend.ljy.controller.SystemController`。
  - 增加 GET `/health` 接口，返回 `"UP"`。
  - 增加 GET `/model/status` 接口，返回模拟的模型状态 (如 `{"model": "v1.0-mock", "status": "loaded"}`)。

  **Must NOT do**:
  - 此层无需调用数据库，直接返回硬编码信息即可。

  **Recommended Agent Profile**:
  - **Category**: `quick`
    - Reason: 极简单的探针接口。
  - **Skills**: []

  **Parallelization**:
  - **Can Run In Parallel**: YES
  - **Parallel Group**: Wave 3
  - **Blocks**: F1-F4
  - **Blocked By**: None

  **References**:
  - None

  **Acceptance Criteria**:
  - [ ] `/health` returns UP.
  - [ ] `/model/status` returns mock status.

  **QA Scenarios**:
  ```
  Scenario: Test /health endpoint
    Tool: Bash
    Preconditions: Application is running (`mvn spring-boot:run &`)
    Steps:
      1. run `curl -s http://localhost:8080/api/v1/health`
    Expected Result: Contains code=200 and data="UP"
    Evidence: .sisyphus/evidence/task-8-health.txt
  ```

---

## Final Verification Wave

- [ ] F1. **Plan Compliance Audit** — `oracle`
  Read the plan end-to-end. For each "Must Have": verify implementation exists. Output: `VERDICT: APPROVE/REJECT`

- [ ] F2. **Code Quality Review** — `unspecified-high`
  Run `mvn compile` + `mvn test`. Review all changed files for AI slop. Output: `VERDICT`

- [ ] F3. **Real Manual QA** — `unspecified-high`
  Start from clean state. Execute EVERY QA scenario using `curl`. Save to `.sisyphus/evidence/final-qa/`. Output: `VERDICT`

- [ ] F4. **Scope Fidelity Check** — `deep`
  Verify 1:1 compliance with "What to do". Check "Must NOT do" compliance. Output: `VERDICT`

---

## Commit Strategy
- **1**: `feat(db): 引入 JPA 和 H2 依赖及配置`
- **2**: `feat(api): 完成实体、Service、Controller 及测试用例`

---

## Success Criteria

### Verification Commands
```bash
mvn clean test
curl -s http://localhost:8080/api/v1/health
```

### Final Checklist
- [ ] JPA+H2 配置成功，会自动建表。
- [ ] Controller 全部编写完毕且符合 Swagger 规范。
- [ ] 能够通过 `/detect` 上传代码片段并返回 Mock JSON。
