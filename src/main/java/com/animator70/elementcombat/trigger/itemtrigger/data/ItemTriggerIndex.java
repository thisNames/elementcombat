package com.animator70.elementcombat.trigger.itemtrigger.data;

import net.minecraft.world.item.Item;

import java.util.List;
import java.util.Map;

/**
 * 物品触发规则索引：持有当前规则表（item → 命中规则列表），供触发器查询。
 * reload 后由 {@link ItemTriggerReloadListener} 整体替换。
 */
public final class ItemTriggerIndex {

    private static volatile Map<Item, List<ItemTriggerEntry>> INDEX = Map.of();

    private ItemTriggerIndex() {
    }

    /** 查询某物品命中的候选规则，无规则返回 null。 */
    public static List<ItemTriggerEntry> candidates(Item item) {
        return INDEX.get(item);
    }

    /** reload 后替换整个索引。 */
    static void replace(Map<Item, List<ItemTriggerEntry>> newIndex) {
        INDEX = newIndex;
    }
}
