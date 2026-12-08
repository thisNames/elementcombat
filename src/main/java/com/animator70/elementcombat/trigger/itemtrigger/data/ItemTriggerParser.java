package com.animator70.elementcombat.trigger.itemtrigger.data;

import com.animator70.elementcombat.api.element.ElementType;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.advancements.critereon.NbtPredicate;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * 物品触发规则解析器：把 itemtrigger JSON 反序列化为 {@link ItemTriggerEntry}。
 * 空对象 / 缺 ingredient / elements 缺失或为空 → 返回 null；非法值 → 抛异常（fail-fast）。
 */
public final class ItemTriggerParser {

    // 可配置最小等级
    private static final int MIN_LEVEL = 1;
    // 可配置最大等级
    private static final int MAX_LEVEL = 100;

    private ItemTriggerParser() {
    }

    /**
     * 解析单条 JSON 为规则：空对象 / 缺 ingredient / elements 缺失或为空返回 null（跳过），
     * 非法元素值抛异常（由加载器整条丢弃）。
     */
    public static ItemTriggerEntry parse(JsonElement json) {
        if (json == null || !json.isJsonObject()) {
            return null;
        }

        JsonObject obj = json.getAsJsonObject();

        // 是否存在 ingredient 字段
        if (!obj.has("ingredient")) {
            return null;
        }

        // 拿到 ingredient 和 nbt 对象
        Ingredient ingredient = Ingredient.fromJson(obj.get("ingredient"));
        NbtPredicate nbt = obj.has("nbt") ? NbtPredicate.fromJson(obj.get("nbt")) : NbtPredicate.ANY;

        // 是否存在 elements 字段
        if (!obj.has("elements") || !obj.get("elements").isJsonArray()) {
            return null;
        }

        // 拿到 elements 数组
        JsonArray array = obj.get("elements").getAsJsonArray();

        // 0 则丢弃
        if (array.size() == 0) {
            return null;
        }

        List<ItemTriggerEntry.ElementLevel> elements = new ArrayList<>(array.size());

        // 遍历数组，解析每个元素对象
        for (JsonElement el : array) {
            if (!el.isJsonObject()) {
                throw new IllegalArgumentException("Element entry must be a JSON object");
            }

            JsonObject elObj = el.getAsJsonObject();
            ElementType type = ElementType.valueOf(elObj.get("element").getAsString().toUpperCase(Locale.ROOT));

            // 初始化时进行数据校验，避免在入口每次调用时进行数据校验（保证数据干净）
            int level = elObj.has("level")
                    ? Math.max(MIN_LEVEL, Math.min(MAX_LEVEL, elObj.get("level").getAsInt()))
                    : MIN_LEVEL;

            // 添加到数组
            elements.add(new ItemTriggerEntry.ElementLevel(type, level));
        }

        return new ItemTriggerEntry(ingredient, nbt, elements);
    }
}
