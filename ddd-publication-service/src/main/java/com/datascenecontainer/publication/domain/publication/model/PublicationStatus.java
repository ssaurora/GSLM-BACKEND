package com.datascenecontainer.publication.domain.publication.model;

/**
 * Publication 状态机定义
 * 参考文档：publication状态机.md
 */
public enum PublicationStatus {
    /**
     * DRAFT（草稿）
     * 含义：发布意图已创建，但尚未执行任何实际发布动作
     */
    DRAFT,

    /**
     * PUBLISHING（发布中）
     * 含义：正在执行发布流程（耗时、异步、可失败）
     * 典型动作：启动 GeoServer / MapServer 发布、生成瓦片、注册服务等
     */
    PUBLISHING,

    /**
     * ACTIVE（已生效）
     * 含义：发布完成，对外可访问
     * 规则：只有 ACTIVE 的 Publication 才能被公开查询
     */
    ACTIVE,

    /**
     * FAILED（发布失败）
     * 含义：发布流程失败，未对外生效
     * 允许 retry
     */
    FAILED,

    /**
     * REVOKING（撤销中）
     * 含义：正在执行撤销流程
     */
    REVOKING,

    /**
     * REVOKED（已撤销，终态）
     * 含义：发布行为结束，资源不再对外可见
     * 可重新 publish 生成新 Publication
     */
    REVOKED,

    /**
     * SUSPENDED（已暂停）
     * 含义：临时下线，但不破坏发布结构
     */
    SUSPENDED,

    /**
     * UPDATING（更新中）
     * 含义：在不撤销的情况下更新发布内容
     */
    UPDATING
}
