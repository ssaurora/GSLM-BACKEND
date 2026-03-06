# DDD 改造方案（Identity Account 子域）

本文档描述对 `ddd-identity-account-service` 的一次面向 DDD 的改造：把“重置码/登录”等关键业务规则从应用层下沉到领域模型与领域服务接口，使应用层更接近“用例编排”，领域层更接近“业务语义与不变式”。

## 目标与原则

### 目标

- 让领域模型更“表达型”（值对象/聚合根承载更多不变式与行为）。
- 让应用服务更“薄”（仅做用例编排与跨聚合/外部服务协调）。
- 维持依赖方向：`interfaces -> application -> domain <- infrastructure`。

### 原则

- 领域层不依赖 Spring/框架。
- “可变策略”通过领域服务接口（domain）+ 基础设施实现（infrastructure）注入。
- 对外 API 不改协议，保持兼容。

## 现状问题（改造前）

- 重置码规则不集中：`ResetCode` 仅校验非空，6 位数字约束与生成策略散落在应用层。
- 过期策略（10 分钟）散落在应用层。
- 登录校验（是否激活、密码校验）由应用层直接判断，领域对象参与度偏低。

## 改造点概览（改造后）

### 1) 值对象：重置码 `ResetCode` 承载格式不变式

- 约束：必须是 6 位数字（避免规则散落在用例层、控制器层）。
- 代码：`ResetCode` 构造函数集中校验。
  - [ResetCode.java](src/main/java/com/datascenecontainer/identityaccount/domain/user/vo/ResetCode.java)

### 2) 领域服务接口：把“可替换策略”留在 domain

新增两个 domain 接口：

- `ResetCodeService`：负责颁发重置码（生成策略可替换）。
  - [ResetCodeService.java](src/main/java/com/datascenecontainer/identityaccount/domain/user/port/ResetCodeService.java)
- `ResetCodeExpiryPolicy`：负责计算过期时间（TTL 策略可替换）。
  - [ResetCodeExpiryPolicy.java](src/main/java/com/datascenecontainer/identityaccount/domain/user/policy/ResetCodeExpiryPolicy.java)

对应基础设施实现：

- `SecureRandomResetCodeService`：使用 `SecureRandom` 生成 6 位数字重置码。
  - [SecureRandomResetCodeService.java](src/main/java/com/datascenecontainer/identityaccount/infrastructure/security/SecureRandomResetCodeService.java)
- `TenMinutesResetCodeExpiryPolicy`：10 分钟过期策略实现。
  - [TenMinutesResetCodeExpiryPolicy.java](src/main/java/com/datascenecontainer/identityaccount/infrastructure/time/TenMinutesResetCodeExpiryPolicy.java)

### 3) 聚合根：让 `UserAccount` 显式表达关键规则与行为

`UserAccount` 进行了以下增强：

- `ensureActive()`：聚合根统一表达“必须激活”的不变式（复用到登录、改密、重置等场景）。
- `verifyPassword(PlainPassword, PasswordHashingService)`：聚合根表达“验证密码”的领域行为；校验失败抛出领域异常。
- `startReset(ResetCode, Instant now, ResetCodeExpiryPolicy)`：由聚合根负责使用过期策略计算 `expiresAt`，应用层不再直接写死 TTL 规则。

代码位置：

- [UserAccount.java](src/main/java/com/datascenecontainer/identityaccount/domain/user/model/UserAccount.java)

### 4) 应用层：从“规则实现者”退回到“用例编排者”

`PasswordResetServiceImpl` 改造：

- 从 `new ResetCode(generate6Digits())` + `now.plus(10 minutes)` 变为依赖 `ResetCodeService` 与 `ResetCodeExpiryPolicy` 注入。
- 调用 `user.startReset(resetCode, clock.now(), resetCodeExpiryPolicy)`，由聚合根负责落地领域规则。

代码位置：

- [PasswordResetServiceImpl.java](src/main/java/com/datascenecontainer/identityaccount/application/impl/PasswordResetServiceImpl.java)

`LoginServiceImpl` 改造：

- 登录校验改为调用聚合根的领域行为：`ensureActive()` 与 `verifyPassword(...)`。

代码位置：

- [LoginServiceImpl.java](src/main/java/com/datascenecontainer/identityaccount/application/impl/LoginServiceImpl.java)

## 依赖方向核对（DDD 分层关键）

- domain 不依赖 application/interfaces/infrastructure（保持纯净）。
- application 依赖 domain（通过接口 + 实体行为完成用例）。
- infrastructure 依赖 domain（实现仓储/领域服务接口，交给 Spring 管理）。
- interfaces 依赖 application/domain（Controller 调用用例并转换返回）。

## 测试与验证

新增领域侧测试，用于验证：

- `ResetCode` 的 6 位数字约束
- 聚合根对重置码过期的校验行为

代码位置：

- [PasswordResetDomainTest.java](src/test/java/com/datascenecontainer/identityaccount/PasswordResetDomainTest.java)

构建验证：

- `mvn test` 已通过（共 3 个测试）。

## 评估要点（建议你重点看）

- 应用层是否明显“变薄”（用例编排而非规则实现）。
- 规则是否收敛到值对象/聚合根/领域服务接口。
- “可替换策略”是否通过 domain 接口表达，并由 infrastructure 实现（依赖方向是否正确）。
- 新增接口是否保持命名与业务语言一致（通用语言）。

## 下一步可继续演进（非本次改造范围）

- 引入更明确的“领域策略对象”聚合：例如把登录/锁定策略、重置流程策略等集中为 policy/service，以便扩展（锁定、失败次数、风控等）。
- 引入领域事件（例如 `UserRegistered`, `UserActivated`, `PasswordResetRequested`）用于与其他上下文集成。
- 把接口层的异常映射抽到统一的异常处理（例如 `@ControllerAdvice`），避免 Controller 中重复 try/catch。
