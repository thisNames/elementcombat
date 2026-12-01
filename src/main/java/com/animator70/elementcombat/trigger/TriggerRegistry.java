package com.animator70.elementcombat.trigger;

import java.util.ArrayList;
import java.util.List;

/**
 * 触发器注册表：主类在启动时注册所有触发器，TriggerDispatcher 遍历分发。
 */
public final class TriggerRegistry {

    private static final List<ITrigger> TRIGGERS = new ArrayList<>();

    private TriggerRegistry() {
    }

    public static void register(ITrigger trigger) {
        TRIGGERS.add(trigger);
    }

    public static List<ITrigger> all() {
        return TRIGGERS;
    }
}
