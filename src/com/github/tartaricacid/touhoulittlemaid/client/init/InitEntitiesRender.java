package com.github.tartaricacid.touhoulittlemaid.client.init;

import com.github.tartaricacid.touhoulittlemaid.client.model.DebugFloorModel;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.RendererRegistrar;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.blockentity.*;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.*;
import com.github.tartaricacid.touhoulittlemaid.entity.item.*;
import com.github.tartaricacid.touhoulittlemaid.entity.monster.EntityFairy;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.entity.projectile.EntityDanmaku;
import com.github.tartaricacid.touhoulittlemaid.entity.projectile.EntityThrowPowerPoint;
import com.github.tartaricacid.touhoulittlemaid.entity.projectile.MaidFishingHook;
import com.github.tartaricacid.touhoulittlemaid.init.InitBlocks;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(value = Dist.CLIENT)
public final class InitEntitiesRender {
    @SubscribeEvent
    public static void onEntityRenderers(EntityRenderersEvent.RegisterRenderers evt) {
        RendererRegistrar.registerEntity(EntityMaid.TYPE, EntityMaidRenderer::new);
        RendererRegistrar.registerEntity(EntityChair.TYPE, EntityChairRenderer::new);
        RendererRegistrar.registerEntity(EntityFairy.TYPE, EntityFairyRenderer::new);
        RendererRegistrar.registerEntity(EntityDanmaku.TYPE, EntityDanmakuRenderer::new);
        RendererRegistrar.registerEntity(EntityPowerPoint.TYPE, EntityPowerPointRenderer::new);
        RendererRegistrar.registerEntity(EntityExtinguishingAgent.TYPE, EntityExtinguishingAgentRenderer::new);
        RendererRegistrar.registerEntity(EntityBox.TYPE, EntityBoxRender::new);
        RendererRegistrar.registerEntity(EntityThrowPowerPoint.TYPE, ThrownItemRenderer::new);
        RendererRegistrar.registerEntity(EntityTombstone.TYPE, EntityTombstoneRenderer::new);
        RendererRegistrar.registerEntity(EntitySit.TYPE, EntitySitRenderer::new);
        RendererRegistrar.registerEntity(EntityBroom.TYPE, EntityBroomRender::new);
        RendererRegistrar.registerEntity(MaidFishingHook.TYPE, MaidFishingHookRenderer::new);

        RendererRegistrar.registerBlockEntity(InitBlocks.ALTAR_BE.get(), AltarRenderer::new);
        RendererRegistrar.registerBlockEntity(InitBlocks.STATUE_BE.get(), StatueRenderer::new);
        RendererRegistrar.registerBlockEntity(InitBlocks.GARAGE_KIT_BE.get(), GarageKitRenderer::new);
        RendererRegistrar.registerBlockEntity(InitBlocks.GOMOKU_BE.get(), GomokuRenderer::new);
        RendererRegistrar.registerBlockEntity(InitBlocks.CCHESS_BE.get(), CChessRenderer::new);
        RendererRegistrar.registerBlockEntity(InitBlocks.WCHESS_BE.get(), WChessRenderer::new);
        RendererRegistrar.registerBlockEntity(InitBlocks.KEYBOARD_BE.get(), KeyboardRenderer::new);
        RendererRegistrar.registerBlockEntity(InitBlocks.BOOKSHELF_BE.get(), BookshelfRenderer::new);
        RendererRegistrar.registerBlockEntity(InitBlocks.COMPUTER_BE.get(), ComputerRenderer::new);
        RendererRegistrar.registerBlockEntity(InitBlocks.SHRINE_BE.get(), ShrineRenderer::new);
        RendererRegistrar.registerBlockEntity(InitBlocks.PICNIC_MAT_BE.get(), PicnicMatRender::new);
        RendererRegistrar.registerBlockEntity(InitBlocks.MAID_BED_BE.get(), MaidBedRenderer::new);
        RendererRegistrar.registerBlockEntity(InitBlocks.SNACK_CABINET_BE.get(), SnackCabinetRenderer::new);
    }

    @SubscribeEvent
    public static void onRegisterLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(DebugFloorModel.LAYER, DebugFloorModel::createBodyLayer);
    }
}
