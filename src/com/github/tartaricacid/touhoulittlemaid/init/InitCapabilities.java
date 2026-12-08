package com.github.tartaricacid.touhoulittlemaid.init;

import com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid;
import com.github.tartaricacid.touhoulittlemaid.inventory.handler.VanillaContainerResourceHandler;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.Container;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.EntityCapability;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import org.jetbrains.annotations.Nullable;

import static com.github.tartaricacid.touhoulittlemaid.util.IdentifierUtil.modLoc;

@EventBusSubscriber(modid = TouhouLittleMaid.MOD_ID)
public class InitCapabilities {
    public static final EntityCapability<ResourceHandler<ItemResource>, @Nullable Direction> HAND_ITEM = EntityCapability.createSided(modLoc("hand_item"), ResourceHandler.asClass());
    public static final EntityCapability<ResourceHandler<ItemResource>, @Nullable Direction> ARMOR_ITEM = EntityCapability.createSided(modLoc("armor_item"), ResourceHandler.asClass());

    @SubscribeEvent
    public static void register(RegisterCapabilitiesEvent event) {
        event.registerEntity(HAND_ITEM, InitEntities.MAID.get(), (maid, direction) -> maid.getHandsInvWrapper());
        event.registerEntity(ARMOR_ITEM, InitEntities.MAID.get(), (maid, direction) -> maid.getArmorInvWrapper());

        // 适配 forge 的实体 cap
        event.registerEntity(Capabilities.Item.ENTITY, InitEntities.MAID.get(), (maid, direction) -> maid.getAllInv());

        // 移植端没有 NeoForge 的原版方块能力，这里为所有容器方块补上物品能力，
        // 否则无线 IO 无法通过 shift 右键绑定箱子（也导致女仆无法传输物品）
        for (Block block : BuiltInRegistries.BLOCK) {
            event.registerBlock(Capabilities.Item.BLOCK, block,
                    (level, pos, state, blockEntity, direction) -> blockEntity instanceof Container container
                            ? new VanillaContainerResourceHandler(container, direction) : null);
        }
    }
}
