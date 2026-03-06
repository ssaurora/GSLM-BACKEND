# DDD vs MVC：以 `ddd-identity-account-service` 为例

本文用仓库里的 `ddd-identity-account-service` 这个身份账号子域示例，对比 **DDD（领域驱动设计）** 与传统 **MVC（Controller-Service-DAO/Repository）** 的优劣与编写差异，并用真实代码路径做说明。

## 先给结论（给质疑者看的）

- **MVC 更擅长“技术分层 + 快速交付 CRUD”**：当业务规则很少、主要是表单录入/查询/简单校验时，MVC 的心智负担小、类更少、改动更快。
- **DDD 更擅长“复杂业务规则的可维护性”**：当系统开始出现“不变式（必须满足的业务约束）”“流程状态机”“跨多用例复用的规则”“多接口形态（HTTP/RPC/消息）”时，把规则收敛到领域模型，会显著降低长期维护成本。
- **两者不是互斥关系**：MVC 更像“交付层/接口层的组织方式”，DDD 更像“业务建模方法 + 分层依赖规则”。这个工程就是典型：接口层仍然是 Spring MVC Controller，但内部的业务组织方式是 DDD 分层。

## 这套工程里 DDD 分层长什么样

项目主包：`com.datascenecontainer.identityaccount`

### 依赖方向（关键）

这个工程遵循了很典型的依赖方向：

> `interfaces -> application -> domain <- infrastructure`

（同样的描述也写在 [DDD-REFINEMENT-PROPOSAL.md](DDD-REFINEMENT-PROPOSAL.md) 里，便于团队统一口径。）

### 各层代码位置

- **interfaces（接口/适配层）**：`src/main/java/.../interfaces`
  - HTTP：[UserAccountController.java](src/main/java/com/datascenecontainer/identityaccount/interfaces/UserAccountController.java)
  - Dubbo RPC：[UserAccountDubboServiceImpl.java](src/main/java/com/datascenecontainer/identityaccount/interfaces/UserAccountDubboServiceImpl.java)
  - DTO：`interfaces/dto/*`
- **application（应用层/用例层）**：`src/main/java/.../application`
  - 用例接口：`RegistrationService`, `LoginService`, `PasswordResetService`, `ActivationService`
  - 用例实现：`application/impl/*ServiceImpl`（如 [RegistrationServiceImpl.java](src/main/java/com/datascenecontainer/identityaccount/application/impl/RegistrationServiceImpl.java)、[LoginServiceImpl.java](src/main/java/com/datascenecontainer/identityaccount/application/impl/LoginServiceImpl.java)）
- **domain（领域层）**：`src/main/java/.../domain`
  - 聚合根：[UserAccount.java](src/main/java/com/datascenecontainer/identityaccount/domain/user/model/UserAccount.java)
  - 值对象：[EmailAddress.java](src/main/java/com/datascenecontainer/identityaccount/domain/user/vo/EmailAddress.java)、[PlainPassword.java](src/main/java/com/datascenecontainer/identityaccount/domain/user/vo/PlainPassword.java) 等
  - 领域服务接口（端口/策略抽象）：`PasswordHashingService`, `SessionTokenService`, `ResetTokenService`, `ResetCodeService`, `Clock`, `ResetCodeExpiryPolicy`
  - 领域异常：`ValidationException`, `ForbiddenException`, `NotFoundException`
- **infrastructure（基础设施层）**：`src/main/java/.../infrastructure`
  - MyBatis 持久化：[MyBatisUserAccountRepository.java](src/main/java/com/datascenecontainer/identityaccount/infrastructure/user/MyBatisUserAccountRepository.java) + `infrastructure/persistence/mybatis/*`
  - 安全加密：[BcryptPasswordHashingService.java](src/main/java/com/datascenecontainer/identityaccount/infrastructure/security/BcryptPasswordHashingService.java) 等
  - 时间策略：`infrastructure/time/SystemClock`, `TenMinutesResetCodeExpiryPolicy`

## 编写差异：用工程里的真实代码讲清楚

下面用三个常见用例对比“DDD 写法”和“传统 MVC 写法会怎样”。

### 用例 1：注册（register）

#### DDD 写法在这个工程里是怎样的

调用链清晰、职责分离：

1. **Controller 只做协议适配**（HTTP JSON -> DTO -> 调用用例 -> DTO 响应）
   - `interfaces/UserAccountController#register`
2. **应用服务编排用例**（检查是否存在、创建聚合、调用端口服务、保存）
   - `application/impl/RegistrationServiceImpl#register`
3. **领域对象表达不变式**（Email 格式、密码长度等）
   - `domain/user/EmailAddress`, `domain/user/PlainPassword`

关键代码片段：

- Controller（只负责入参/出参协议，不写规则）：

```java
// interfaces/UserAccountController.java
RegistrationResult result = registrationService.register(req.getEmail(), req.getPassword());
```

- 应用服务编排（用值对象承载校验 + 聚合构建）：

```java
// application/impl/RegistrationServiceImpl.java
EmailAddress emailAddress = new EmailAddress(email);
PlainPassword plainPassword = new PlainPassword(password);

UserAccount existing = userRepository.find(emailAddress);
if (existing != null) {
    throw new ValidationException("邮箱已注册");
}

UserId userId = UserId.newOne();
ActivationCode activationCode = ActivationCode.newOne();
PasswordHash hash = passwordHashingService.hash(plainPassword);
UserAccount user = new UserAccount(userId, emailAddress, hash, activationCode);
userRepository.save(user);
```

- 值对象集中校验（规则不会散落在 Controller/Service 各处）：

```java
// domain/user/vo/EmailAddress.java
if (!normalized.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
    throw new ValidationException("email格式错误");
}
```

#### 传统 MVC 写法常见形态（对比点）

在很多 MVC 项目里，这段逻辑更容易演变成：

- Controller/Service 用 `String email/password` 到处传；
- 校验可能在 Controller（参数校验）、Service（业务校验）、DAO（唯一键异常）重复出现；
- 规则演进后，会出现“一处改了另一处忘了”的风险。

DDD 这套写法的核心收益是：**规则有“归属地”**（值对象/聚合根/领域服务接口），而不是“谁顺手谁写”。

### 用例 2：登录（login）

#### DDD 写法在这个工程里是怎样的

登录里的关键业务语义其实是：

1. 账号必须存在；
2. 账号必须激活；
3. 密码必须匹配；
4. 通过后签发会话 token。

工程里将“必须激活/密码校验”放回了聚合根，让规则可复用、可测试：

```java
// application/impl/LoginServiceImpl.java
UserAccount user = userRepository.find(emailAddress);
if (user == null) {
    throw new NotFoundException("账号不存在");
}
user.ensureActive();
user.verifyPassword(plainPassword, passwordHashingService);
return sessionTokenService.issue(user.id());
```

聚合根表达规则语义：

```java
// domain/user/model/UserAccount.java
public void ensureActive() {
    if (status != AccountStatus.ACTIVE) {
        throw new ForbiddenException("账号未激活");
    }
}
```

#### 传统 MVC 写法常见形态（对比点）

MVC 当然也能实现，但常见问题是：

- “必须激活”的判断写在 `LoginService` 里，其他用例（改密/重置/下单）再复制一遍；
- 密码校验可能直接在 Service 里 `if (!encoder.matches(...))`，逐步把加密细节扩散到业务层；
- 规则一旦变复杂（锁定策略、失败次数、风控），Service 会快速膨胀成“上帝类”。

DDD 的做法是：**规则归聚合根**，**可替换策略通过端口接口注入**（见下一节）。

### 用例 3：重置密码（reset password）

这是一个很容易“业务变复杂”的典型场景：验证码、过期、Token 校验、状态约束、流程一致性等。

#### DDD 写法在这个工程里是怎样的

应用层只编排流程；领域层表达关键约束；基础设施层提供可替换能力：

```java
// application/impl/PasswordResetServiceImpl.java
ResetCode resetCode = resetCodeService.issue();
user.startReset(resetCode, clock.now(), resetCodeExpiryPolicy);
userRepository.save(user);
```

聚合根表达“必须激活 + 过期策略 + 流程状态”的不变式：

```java
// domain/user/model/UserAccount.java
public void startReset(ResetCode code, Instant now, ResetCodeExpiryPolicy expiryPolicy) {
    ensureActive();
    this.resetCode = code;
    this.resetCodeExpiresAt = expiryPolicy.expiresAt(now);
}

public void verifyResetCode(ResetCode code, Instant now) {
    if (resetCode == null || resetCodeExpiresAt == null) {
        throw new ForbiddenException("未发起重置流程");
    }
    if (now.isAfter(resetCodeExpiresAt)) {
        throw new ForbiddenException("验证码已过期");
    }
    if (!code.equals(resetCode)) {
        throw new ForbiddenException("验证码错误");
    }
}
```

策略接口留在 domain，具体实现放在 infrastructure：

```java
// domain/user/port/PasswordHashingService.java
public interface PasswordHashingService {
    PasswordHash hash(PlainPassword password);
    boolean verify(PlainPassword password, PasswordHash passwordHash);
}
```

```java
// infrastructure/security/BcryptPasswordHashingService.java
public class BcryptPasswordHashingService implements PasswordHashingService {
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    public PasswordHash hash(PlainPassword password) {
        return new PasswordHash(encoder.encode(password.value()));
    }
}
```

#### 传统 MVC 写法常见形态（对比点）

很多 MVC 项目会把“生成 6 位码 + now+10min + 校验 + 发 token + 改密”全部写在一个 Service 方法里：

- 规则和流程粘在一起，不好复用、也不好单元测试；
- 过期时间、生成算法等“可变策略”散落在业务方法里；
- 未来想改成 5 分钟、或改用短信/邮件渠道、或接入风控，改动面会更大。

DDD 的收益在于：**用例编排保持薄**，**规则和策略有明确落点**。

## 补充对比点：持久化模型（PO）与领域模型（聚合）解耦

在传统 MVC 项目里，常见做法是“ORM Entity 既当数据库表结构、又当业务对象”，久而久之会出现：

- 为了映射方便，把业务对象做成全是 getter/setter 的贫血模型；
- 业务变化迫使表结构变化，或者表结构约束反过来绑架业务建模；
- 单测很难绕开数据库（因为业务对象天然带持久化语义）。

这个工程采取了更偏 DDD 的方式：**MyBatis 的 PO 只在基础设施层存在**，仓储负责把 PO 重建为聚合根：

```java
// infrastructure/user/MyBatisUserAccountRepository.java
private UserAccount toDomain(UserAccountPO po) {
    UserId userId = new UserId(po.getUserId());
    EmailAddress email = new EmailAddress(po.getEmail());
    PasswordHash hash = new PasswordHash(po.getPasswordHash());
    ActivationCode activationCode = po.getActivationCode() != null ? new ActivationCode(po.getActivationCode()) : null;

    return UserAccount.reconstitute(
            userId,
            email,
            hash,
            AccountStatus.valueOf(po.getStatus()),
            activationCode,
            po.getResetCode() != null ? new ResetCode(po.getResetCode()) : null,
            po.getResetCodeExpiresAt() != null ? po.getResetCodeExpiresAt().toInstant(ZoneOffset.UTC) : null
    );
}
```

它的效果是：**领域模型可以按业务语义演进**（聚合根/值对象/规则），同时持久化细节（字段、时间类型、Mapper）被限定在 infrastructure 内部。

## 一个很直观的对比点：多接口形态（HTTP + Dubbo）复用同一套用例

这个工程同时提供：

- HTTP：`interfaces/UserAccountController`
- Dubbo：`interfaces/UserAccountDubboServiceImpl`

它们都只做适配，并复用同一套 `application/*Service`。这意味着：

- 你可以在不复制业务逻辑的情况下，新增更多“交付方式”（比如消息消费、gRPC、批处理）；
- DDD 分层把“业务”从“交付通道”里解耦出来。

## 优劣总结（更像你在组里做决策时需要的）

### DDD 的优势（结合本工程）

- **业务规则可读**：规则在 `UserAccount`、`EmailAddress`、`PlainPassword` 里用业务语言表达，而不是散在 Service if-else。
- **依赖可控**：领域层不依赖 Spring/MyBatis，策略通过接口隔离（如 `PasswordHashingService`），便于替换/测试。
- **用例更稳定**：应用服务只做编排，规则演进优先改领域对象，降低“改一处爆一片”的概率。
- **支持多适配器**：同一套用例可被 REST 和 Dubbo 同时使用（工程已有例子）。
- **更容易写“有价值的单测”**：领域行为集中后，可以绕开 Web/DB 做快速单测（见 `src/test/.../PasswordResetDomainTest.java`）。

### DDD 的代价/风险

- **类会变多**：值对象、端口接口、仓储实现、PO/DTO 映射都会增加文件数量。
- **需要团队统一边界**：什么进 domain、什么留 application、什么放 infrastructure，需要形成规则；否则会出现“看起来是 DDD，其实是分包”。
- **对纯 CRUD 会显得重**：如果 80% 都是简单增删改查，DDD 的建模投入可能得不到回报。

### MVC 的优势与风险

- **优势**：简单直接、上手快；CRUD 业务开发效率很高。
- **风险**：当业务复杂度上升时，容易出现“胖 Service、贫血模型、规则散落、依赖扩散到业务层”。

## 推行建议（让落地更顺）

这套工程可以作为你在组里推行 DDD 的“渐进式”模板：

1. **保留 MVC Controller 作为接口层**：先不动交付层习惯，用 DDD 分层把业务往内收敛。
2. **从值对象开始**：把 `email/password/resetCode` 这种天然不变式先收敛到 VO（这里的 `EmailAddress/PlainPassword/ResetCode` 就是例子）。
3. **让应用层只做用例编排**：像 `RegistrationServiceImpl/LoginServiceImpl/PasswordResetServiceImpl` 这样，避免在应用层写细碎规则。
4. **把可变策略做成端口接口**：加密、Token、时间、过期策略等都用 domain 接口表达，infrastructure 提供实现（工程已有 `PasswordHashingService/Clock/ResetCodeExpiryPolicy` 等示例）。
5. **尽早补齐测试**：领域对象可被快速单测覆盖，能有效压制“DDD 很虚”的质疑。

如果你需要一个更“对抗质疑”的讲法：可以把 DDD 理解为“把业务复杂度当成一等公民”，MVC 是“把技术分层当成一等公民”。当复杂度上来时，两者的长期收益曲线会发生反转。
