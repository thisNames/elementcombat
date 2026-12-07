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

    private static final int MIN_LEVEL = 1;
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
        if (!obj.has("ingredient")) {
            return null;
        }

        Ingredient ingredient = Ingredient.fromJson(obj.get("ingredient"));
        NbtPredicate nbt = obj.has("nbt")
                ? NbtPredicate.fromJson(obj.get("nbt"))
                : NbtPredicate.ANY;

        if (!obj.has("elements") || !obj.get("elements").isJsonArray()) {
            return null;
        }
        JsonArray array = obj.get("elements").getAsJsonArray();
        if (array.size() == 0) {
            return null;
        }

        List<ItemTriggerEntry.ElementLevel> elements = new ArrayList<>(array.size());
        for (JsonElement el : array) {
            if (!el.isJsonObject()) {
                throw new IllegalArgumentException("Element entry must be a JSON object");
            }
            JsonObject elObj = el.getAsJsonObject();
            ElementType type = ElementType.valueOf(
                    elObj.get("element").getAsString().toUpperCase(Locale.ROOT));
            int level = elObj.has("level")
                    ? Math.max(MIN_LEVEL, Math.min(MAX_LEVEL, elObj.get("level").getAsInt()))
                    : MIN_LEVEL;
            elements.add(new ItemTriggerEntry.ElementLevel(type, level));
        }

        return new ItemTriggerEntry(ingredient, nbt, elements);
    }
}
