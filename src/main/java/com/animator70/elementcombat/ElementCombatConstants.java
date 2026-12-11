package com.animator70.elementcombat;

/**
 * 模组全局常量：供各模块（注册、事件订阅、网络等）共享，
 * 避免各模块为读取 MODID 而反向依赖 {@link ElementCombat} 主类。
 */
public final class ElementCombatConstants {

    // 模组 ID
    public static final String MODID = "elementcombat";
    // 匠魂 3 模组 ID
    public static final String TIC3_MODID = "tconstruct";
    // 冰火传说 模组 ID
    public static final String IAF_MODID = "iceandfire";

    private ElementCombatConstants() {
    }
}
