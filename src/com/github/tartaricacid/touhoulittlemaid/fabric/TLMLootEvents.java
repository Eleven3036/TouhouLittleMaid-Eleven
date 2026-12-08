package com.github.tartaricacid.touhoulittlemaid.fabric;

import com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.context.ContextKeySet;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 复刻 NeoForge 的全局战利品修改器（neoforge:add_table）。
 * <p>
 * 数据来源：{@code data/touhou_little_maid_eleven/loot_modifiers/*.json}，共 15 个条目。
 * Fabric 没有全局战利品修改器，这里用 LootTableEvents.MODIFY_DROPS 在掉落生成后追加。
 */
public final class TLMLootEvents {
    private record AddEntry(@Nullable Identifier tableId, Identifier addTable, ContextKeySet type) {
    }

    private static Identifier id(String value) {
        return Identifier.parse(value);
    }

    private static final List<AddEntry> ENTRIES = List.of(
            // chest_power_point：所有箱子战利品
            new AddEntry(null, id("touhou_little_maid_eleven:chest/power_point"), LootContextParamSets.CHEST),
            // fishing_power_point
            new AddEntry(id("minecraft:gameplay/fishing/junk"),
                    id("touhou_little_maid_eleven:fishing/power_point"), LootContextParamSets.FISHING),
            // 结构箱子
            new AddEntry(id("minecraft:chests/abandoned_mineshaft"),
                    id("touhou_little_maid_eleven:chest/normal_backpack"), LootContextParamSets.CHEST),
            new AddEntry(id("minecraft:chests/ancient_city"),
                    id("touhou_little_maid_eleven:chest/shrine_less"), LootContextParamSets.CHEST),
            new AddEntry(id("minecraft:chests/bastion_treasure"),
                    id("touhou_little_maid_eleven:chest/shrine_less"), LootContextParamSets.CHEST),
            new AddEntry(id("minecraft:chests/desert_pyramid"),
                    id("touhou_little_maid_eleven:chest/rare_bauble"), LootContextParamSets.CHEST),
            new AddEntry(id("minecraft:chests/end_city_treasure"),
                    id("touhou_little_maid_eleven:chest/shrine_more"), LootContextParamSets.CHEST),
            new AddEntry(id("minecraft:chests/jungle_temple"),
                    id("touhou_little_maid_eleven:chest/rare_bauble"), LootContextParamSets.CHEST),
            new AddEntry(id("minecraft:chests/buried_treasure"),
                    id("touhou_little_maid_eleven:chest/maid_buried_treasure"), LootContextParamSets.CHEST),
            new AddEntry(id("minecraft:chests/pillager_outpost"),
                    id("touhou_little_maid_eleven:chest/structure_spawn_maid_gift"), LootContextParamSets.CHEST),
            new AddEntry(id("minecraft:chests/spawn_bonus_chest"),
                    id("touhou_little_maid_eleven:chest/spawn_bonus"), LootContextParamSets.CHEST),
            new AddEntry(id("minecraft:chests/stronghold_library"),
                    id("touhou_little_maid_eleven:chest/shrine_less"), LootContextParamSets.CHEST),
            new AddEntry(id("minecraft:chests/village/village_temple"),
                    id("touhou_little_maid_eleven:chest/normal_bauble"), LootContextParamSets.CHEST),
            new AddEntry(id("minecraft:chests/woodland_mansion"),
                    id("touhou_little_maid_eleven:chest/very_rare_bauble"), LootContextParamSets.CHEST),
            new AddEntry(id("minecraft:chests/woodland_mansion"),
                    id("touhou_little_maid_eleven:chest/structure_spawn_maid_gift"), LootContextParamSets.CHEST)
    );

    public static void register() {
        LootTableEvents.MODIFY_DROPS.register((table, context, drops) -> {
            ResourceKey<LootTable> currentKey = table.unwrapKey().orElse(null);
            if (currentKey == null) {
                return;
            }
            ContextKeySet paramSet = table.value().getParamSet();
            Identifier currentId = currentKey.identifier();
            for (AddEntry entry : ENTRIES) {
                if (entry.type() != paramSet) {
                    continue;
                }
                if (entry.tableId() != null && !entry.tableId().equals(currentId)) {
                    continue;
                }
                // 避免把表加到它自己身上造成递归
                if (entry.addTable().equals(currentId)) {
                    continue;
                }
                ResourceKey<LootTable> addKey = ResourceKey.create(Registries.LOOT_TABLE, entry.addTable());
                context.getResolver().get(addKey).ifPresent(holder ->
                        holder.value().getRandomItems(context, drops::add));
            }
        });
        TouhouLittleMaid.LOGGER.info("[TLM] Registered {} global loot additions", ENTRIES.size());
    }
}
