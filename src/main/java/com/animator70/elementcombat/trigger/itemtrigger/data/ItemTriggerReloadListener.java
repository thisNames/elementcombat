package com.animator70.elementcombat.trigger.itemtrigger.data;

import com.animator70.elementcombat.ElementCombatConstants;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import org.slf4j.Logger;

import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 物品触发规则加载调度：监听 reload，读文件 → 调 {@link ItemTriggerParser} 解析 → 交给
 * {@link ItemTriggerIndex}。
 * 只负责「调度」，不含解析与索引细节。
 */
@Mod.EventBusSubscriber(modid = ElementCombatConstants.MODID)
public final class ItemTriggerReloadListener
        extends SimplePreparableReloadListener<Map<ResourceLocation, JsonElement>> {

    // 工具定义
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Gson GSON = new GsonBuilder().create();
    private static final String DIRECTORY = "itemtrigger";

    private ItemTriggerReloadListener() {
    }

    @SubscribeEvent
    public static void onAddReloadListener(AddReloadListenerEvent event) {
        event.addListener(new ItemTriggerReloadListener());
    }

    /**
     * 后台线程：扫描所有数据包的 itemtrigger/*.json，读出每个文件内容，返回「id → JSON」。
     */
    @Override
    protected Map<ResourceLocation, JsonElement> prepare(ResourceManager manager, ProfilerFiller profiler) {
        // 结果集合
        Map<ResourceLocation, JsonElement> result = new HashMap<>();
        // 所有文件
        Map<ResourceLocation, Resource> resources = manager.listResources(
                DIRECTORY,
                path -> path.getPath().endsWith(".json"));

        // 遍历所有资源文件
        for (Map.Entry<ResourceLocation, Resource> entry : resources.entrySet()) {
            ResourceLocation id = entry.getKey();

            try (Reader reader = entry.getValue().openAsReader()) {
                JsonElement json = GsonHelper.fromJson(GSON, reader, JsonElement.class);

                if (json != null) {
                    result.put(id, json);
                }
            } catch (Exception e) {
                LOGGER.warn("Failed to read item trigger {}", id);
            }
        }

        return result;
    }

    /**
     * 主线程：把 prepare 读到的 JSON 逐个解析成规则，按物品挂进哈希索引，最后整体替换 {@link ItemTriggerIndex}。
     */
    @Override
    protected void apply(Map<ResourceLocation, JsonElement> data, ResourceManager manager, ProfilerFiller profiler) {
        // 新的索引
        Map<Item, List<ItemTriggerEntry>> newIndex = new HashMap<>();

        // 遍历所有 JSON
        for (Map.Entry<ResourceLocation, JsonElement> entry : data.entrySet()) {
            ResourceLocation id = entry.getKey();

            try {
                ItemTriggerEntry rule = ItemTriggerParser.parse(entry.getValue());

                // 空
                if (rule == null) {
                    LOGGER.warn("Item trigger {} is empty, skipped", id);
                    continue;
                }
                // 遍历所有物品，挂进索引
                for (ItemStack stack : rule.ingredient().getItems()) {
                    newIndex.computeIfAbsent(stack.getItem(), k -> new ArrayList<>()).add(rule);
                }
            } catch (Exception e) {
                LOGGER.warn("Item trigger {} is invalid, skipped", id);
            }
        }

        ItemTriggerIndex.replace(newIndex);
    }
}
