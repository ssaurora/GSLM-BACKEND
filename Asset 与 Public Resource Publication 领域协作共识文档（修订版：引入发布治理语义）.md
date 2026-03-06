
> 本文档用于在 **Asset Management Domain（资产与文件领域）** 与 **Public Resource Publication Domain（公共资源发布领域）** 两个团队之间建立清晰、长期稳定的业务边界共识。
> 
> 本修订版在原有基础上，**正式引入“发布治理（Publication Governance）”的概念**，区分“是否已发布”与“是否允许发布”，以支撑系统从工具型向平台治理型的演进。

---

## 一、总体设计原则（必须统一的认知）

### 1. 两个领域的核心分工

|领域|核心关注点|本质问题|
|---|---|---|
|Asset Management Domain|资产是什么、归谁、能做什么|这是一个什么资产？|
|Public Resource Publication Domain|资产如何被对外公开|这个资产能否、以及如何被公开？|

> **Asset 不负责“发布流程”，Publication 不拥有“资产事实”。**

---

### 2. 三个必须严格区分的概念（关键升级）

|概念|含义|所属领域|
|---|---|---|
|所有权|资产是否属于某用户|Asset|
|发布能力|资产是否允许被公开发布|Asset（约束表达）|
|发布状态|资产当前是否已被发布|Publication（结果回写）|

❗ **这三者在模型上绝不能合并为一个字段。**

---

## 二、Asset Management Domain 的职责边界（修订）

### 1. Asset 聚合的核心职责

Asset 聚合根负责：

- 文件/数据的基本事实（大小、类型、存储位置、拥有者）
    
- 生命周期管理（创建、删除、导入、解压等）
    
- 与目录、权限、分享等相关的资产内行为
    

### 2. `isPublic` 的正确定义（澄清）

```text
isPublic = 当前是否存在一个有效的公共发布
```

- **它是状态，不是规则**
    
- 不代表“用户是否愿意发布”
    
- 不代表“平台是否允许发布”
    
- 仅表示：此 Asset 当前是否已被 Publication Domain 成功发布
    

`isPublic` 的变更来源：

- 只能由 **Publication Domain 的领域事件**驱动
    
- Asset Domain 不主动修改
    

---

### 3. 新增概念：Publication Constraint（发布约束）

为支撑平台治理能力，Asset Domain **需要引入但不自行执行** 的概念：

```text
PublicationConstraint（值对象 / 策略接口）
- canPublish(asset): boolean
- violationReason(): String
```

#### 含义说明：

- 表达“该资产是否**允许**被公开”的平台级约束
    
- 可能来源：
    
    - 系统规则（涉密 / 内部 / 文件类型）
        
    - 管理员设置
        
    - 合规 / 版权策略
        
    - 未来的自动检测或 AI 审核
        

> Asset **只负责携带或暴露约束结果**，  
> **不负责在业务流程中做发布决策**。

---

### 4. Asset 团队需要明确：你们“不做什么”

❌ 不负责：

- 发布流程
    
- 发布审批
    
- 发布状态机
    
- 公共服务创建
    

✅ 只提供：

- Asset 的事实
    
- 是否存在发布约束（can / cannot）
    

---

## 三、Public Resource Publication Domain 的职责边界（修订）

### 1. 该领域的本质职责

Publication Domain 的唯一核心职责是：

> **在平台规则允许的前提下，管理资产的“公共发布生命周期”。**

这意味着：

- 它不是 Asset 的 CRUD 扩展
    
- 它是一个独立的业务域
    

---

### 2. 发布前置校验（新增强制要求）

任何发布行为，必须遵循以下流程：

```
加载 Asset
   ↓
读取 PublicationConstraint
   ↓
canPublish == true ? 进入发布流程 : 拒绝发布
```

❗ **是否允许发布的最终判断点，在 Publication Domain。**

---

### 3. Publication 聚合建议（供 Publication 团队落地）

```text
Publication（聚合根）
- publicationId
- assetId
- publisherId
- publishType（FILE / VECTOR_SERVICE / RASTER_SERVICE / SCENE）
- status（见下文状态机）
- publishedAt
- revokedAt
```

---

### 4. 推荐的 Publication 状态机（统一认知）

```text
DRAFT
  ↓ request
REQUESTED
  ↓ approve
PUBLISHED
  ↓ revoke
REVOKED
```

说明：

- REQUESTED：未来可扩展审核
    
- 当前阶段可简化为：REQUESTED → PUBLISHED
    
- Asset.isPublic = true 只在 PUBLISHED 状态下成立
    

---

### 5. Publication Domain 负责回写的唯一事实

|回写内容|回写方式|
|---|---|
|Asset.isPublic = true|发布成功事件|
|Asset.isPublic = false|撤销发布事件|

---

## 四、两个团队的接口协作契约（必须遵守）

### Asset → Publication 提供

- Asset 基本信息
    
- Asset 所有者
    
- PublicationConstraint 结果（可发布 / 不可发布 + 原因）
    

### Publication → Asset 触发

- 发布成功事件
    
- 撤销发布事件
    

> **禁止 Publication 直接修改 Asset 表字段。**

---

## 五、关于历史 `isPublic` 语义的统一说明（重要）

- 历史系统中：
    
    ```text
    isPublic = 是否已发布（同时隐含“允许发布”）
    ```
    
- 新系统中：
    
    ```text
    isPublic = 是否已发布（仅状态）
    是否允许发布 = PublicationConstraint（规则）
    ```
    

这是一次**模型语义升级，不是推翻重来**。

---

## 六、对两个团队的最终要求（严肃）

### Asset 团队

- 不要在 Asset 中实现发布流程
    
- 不要让 isPublic 承载“规则语义”
    
- 保证发布约束可被清晰读取
    

### Publication 团队

- 必须重构 MVC Controller → 应用服务 + 聚合
    
- 发布逻辑必须显式建模
    
- 不得假设“用户想发就一定能发”
    

---

## 七、结语

> **我们不是在做一次重构，  
> 我们是在为系统未来 3–5 年的治理能力打基础。**

本共识文档是两个领域长期协作的基石，  
任何偏离都必须回到“领域边界”重新讨论。