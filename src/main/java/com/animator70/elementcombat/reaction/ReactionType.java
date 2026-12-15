package com.animator70.elementcombat.reaction;

/**
 * 反应类型：反应引擎的三个固定反应（编译期已知表）。
 * 作为反应特效网络包的轻量标识，以及客户端渲染的分发 key。
 */
public enum ReactionType {
    // 融化
    MELT,
    // 超导
    SUPERCONDUCT,
    // 超载
    OVERLOAD
}
