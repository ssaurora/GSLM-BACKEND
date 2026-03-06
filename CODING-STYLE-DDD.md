# 统一编码风格规范（对齐 Identity 领域实现）

本文档用于把仓库内各模块的编码风格统一到 `ddd-identity-account-service` 当前已落地的风格上：以 DDD 分层为主线，配合 Ports & Adapters（端口/适配器）思想，强调“业务语义清晰、依赖方向正确、可测试、可演进”。

> 适用范围：本仓库所有 Java 服务模块（Spring Boot + MyBatis + Dubbo/Nacos 的组合）。

## 目标与原则

- **业务优先**：领域模型用通用语言表达业务语义与不变式，避免“贫血模型 + 胖 Service”。
- **依赖单向**：保持 `interfaces -> application -> domain <- infrastructure`。
- **技术细节隔离**：框架（Spring/MyBatis/Dubbo）只能出现在 interfaces/infrastructure，不进入 domain。
- **可替换策略**：可变点用 domain 的端口/策略接口表达，infrastructure 提供实现。
- **可测试**：domain 行为可用纯单元测试验证；application 用例可用轻量单测或少量集成测试覆盖。

## 分层与包结构（强制）

### 推荐包结构（按子域 + 按职责）

每个 Bounded Context/服务至少包含以下包：

```
<module>/src/main/java/<root.package>/
  interfaces/          // Web/RPC 适配层：Controller、Dubbo Service、DTO、协议转换
  application/         // 用例层：Use Case 编排（接口 + impl）
  domain/              // 领域层：模型、值对象、不变式、端口、策略
  infrastructure/      // 基础设施层：DB、第三方、加密、时间、消息等实现
```

领域层内部按子域再按职责拆分（与 identity 模块保持一致）：

```
domain/
  common/              // 通用抽象与通用异常（跨子域可复用）
  <subdomain>/         // 例如 user / account / order
    model/             // 聚合/实体/枚举（业务行为归属地）
    vo/                // 值对象/标识（不变式与规范化）
    port/              // 端口接口（仓储/外部能力抽象，供 infrastructure 实现）
    policy/            // 领域策略（可替换规则：TTL、风控、限流策略等）
```

### 各层职责边界（必须遵守）

- **interfaces**
  - 只做协议适配：DTO ↔ application 调用 ↔ DTO。
  - 允许做“参数存在性”检查，但不写业务规则、不做领域对象内部校验替代。
  - 异常在此层转换为统一响应（例如 `ApiResponse`），或交由统一异常处理器（如果引入）。
- **application**
  - 用例编排：跨聚合协调、调用领域行为、调用端口、控制事务边界（如需要）。
  - 不写细碎业务规则（应下沉 domain 的 model/vo/policy）。
  - 不依赖 Spring/MyBatis/Dubbo 的具体 API（允许依赖 Spring 的 `@Service`、事务注解等，但不应出现 Mapper/PO）。
- **domain**
  - 纯业务语义：不依赖任何框架类/注解。
  - 只包含 model、vo、policy、port、以及 domain 内部异常/通用抽象。
- **infrastructure**
  - 实现 domain.port / domain.policy 中的接口。
  - 管理持久化映射（PO、Mapper、XML）、加密/Token、外部系统调用、系统时间等。
  - 允许使用 Spring/MyBatis/Dubbo SDK。

## 命名规范（强制）

### 领域对象命名

- **聚合根/实体（model）**：使用业务名词（如 `UserAccount`）。
- **值对象（vo）**：使用业务名词 + 语义（如 `EmailAddress`、`ActivationCode`、`ResetToken`、`UserId`）。
- **端口接口（port）**：
  - 仓储：`<Aggregate>Repository`（如 `UserAccountRepository`）
  - 外部能力：`<Capability>Service`（如 `PasswordHashingService`、`SessionTokenService`）
- **策略（policy）**：`<Rule>Policy`（如 `ResetCodeExpiryPolicy`）

### 应用层命名

- 用例接口：`<UseCase>Service`（如 `RegistrationService`）
- 用例实现：`<UseCase>ServiceImpl`，放在 `application.impl` 包
- 用例返回：`<UseCase>Result`（如 `RegistrationResult`），仅承载输出数据

### 基础设施命名

- 端口实现：`<Tech><Capability>...` 或 `<Tech><Aggregate>Repository`（如 `MyBatisUserAccountRepository`、`BcryptPasswordHashingService`）
- 持久化对象：`<Aggregate>PO`（如 `UserAccountPO`）
- MyBatis 映射：`<Aggregate>Mapper` + `mapper/*.xml`

## Domain 编码规范（强制）

### 值对象（VO）

- **构造函数即校验**：所有不变式在构造函数中校验并抛 `domain.common.ValidationException`。
- **不可变**：字段 `final`，不提供 setter。
- **标准化**：在 VO 内完成规范化（如 email 统一小写、trim）。
- **比较语义**：实现 `equals/hashCode`（除非该 VO 不需要比较）。

### 聚合根（Aggregate）

- **行为归属地**：与聚合状态相关的规则放在聚合方法中表达，例如：
  - `ensureActive()`
  - `verifyPassword(...)`
  - `activate(...)`
  - `startReset(...) / verifyResetCode(...)`
- **不直接依赖基础设施**：需要外部能力的，方法参数通过 port 接口传入（例如 `PasswordHashingService`）。
- **重建能力**：允许提供 `reconstitute(...)` 用于仓储从持久化重建聚合（避免把 PO 泄漏到 domain）。

### 领域端口（port）

- 表达“领域需要什么能力”，不要表达“用什么技术实现”。
- 端口方法返回值建议：
  - 未找到返回 `null`（由 application 转换为 `NotFoundException`），保持简单明确。
  - 或改为 `Optional`（若团队统一），但全仓库必须一致。

### 领域策略（policy）

- policy 用于表达可变规则，如 TTL、密码强度策略、风控策略等。
- policy 不依赖 Spring，作为接口或纯实现类均可（默认接口 + infrastructure 实现）。

### 领域异常

- domain 统一使用 `domain.common` 下异常：
  - `ValidationException`：入参不满足不变式/业务校验失败
  - `ForbiddenException`：无权限/状态不允许（如未激活）
  - `NotFoundException`：聚合/资源不存在
- 异常信息面向业务语义（允许中文），避免暴露敏感信息。

## Application 编码规范（强制）

### 用例编排模板（推荐写法）

一个典型用例（以“注册”为例）应遵循：

1. 将基础类型入参封装为 VO（触发校验/规范化）
2. 通过仓储端口查重/查找
3. 创建聚合、调用领域行为
4. 调用端口能力（hash/token/time/外部服务）
5. 持久化保存
6. 组装 Result 返回

代码可参考 identity 的注册用例：  
[RegistrationServiceImpl.java](file:///d:/Github/GSLM-BACKEND-DDD/ddd-identity-account-service/src/main/java/com/datascenecontainer/identityaccount/application/impl/RegistrationServiceImpl.java)

### 依赖要求

- application 只依赖 domain（model/vo/port/policy/common），不依赖 infrastructure 的 PO/Mapper/XML。
- application 不写 MyBatis 查询细节、不出现 `*Mapper`。

## Interfaces 编码规范（强制）

- Controller/Dubbo Service 必须是“薄适配层”：不写业务规则，不创建 PO，不做 DB 访问。
- 输入输出只使用 `interfaces.dto` 中 DTO。
- 错误处理：
  - 方案 A（当前 identity 采用）：在 Controller/Dubbo Service 里捕获 domain 异常并转换为 `ApiResponse.fail(...)`
  - 方案 B（可选演进）：引入统一异常处理（如 `@ControllerAdvice`），减少重复 try/catch；引入前需全模块统一

## Infrastructure 编码规范（强制）

### 持久化（MyBatis）

- PO/Mapper/XML 只存在于 infrastructure。
- 仓储实现负责：
  - `PO -> VO -> 聚合` 的重建（`toDomain`）
  - `聚合 -> PO` 的持久化转换（`toPO`）
- 不允许把 PO 传入 application 或 domain。

### 端口实现

- `@Component/@Repository` 放在 infrastructure 的实现类上。
- 若存在多实现，使用 `@Primary` 明确默认实现。
- 实现必须只实现 domain.port/domain.policy，不要反向依赖 application。

## Import 与代码风格（建议）

- 统一使用构造器注入（与 identity 保持一致），避免字段注入。
- 少用 `*` 通配 import；若一个文件需要导入大量 `vo` 可接受 `vo.*`（全仓库需一致）。
- 避免在 domain 中出现 `lombok`、`springframework`、`mybatis`、`dubbo` 等依赖。

## 测试规范（强制/建议）

- 优先写 domain 单测：覆盖 VO 不变式与聚合关键行为（不启 Spring、不连 DB）。
  - 参考：[PasswordResetDomainTest.java](file:///d:/Github/GSLM-BACKEND-DDD/ddd-identity-account-service/src/test/java/com/datascenecontainer/identityaccount/PasswordResetDomainTest.java)
- application/infrastructure 集成测试控制数量，关注“端口实现是否正确、映射是否正确”。

## 评审检查清单（落地用）

- 分层是否符合 `interfaces -> application -> domain <- infrastructure`
- 业务规则是否落在 domain（vo/model/policy），而非 controller/service if-else
- domain 是否无框架依赖（Spring/MyBatis/Dubbo）
- infrastructure 是否仅实现 port/policy，且未把 PO 泄漏到上层
- DTO 是否仅存在于 interfaces
- 新增功能是否补齐了 domain 单测

