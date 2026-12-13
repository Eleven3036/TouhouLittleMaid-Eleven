package com.github.tartaricacid.touhoulittlemaid.fabric;

import com.github.tartaricacid.touhoulittlemaid.client.download.ClientPackDownloadManager;
import com.github.tartaricacid.touhoulittlemaid.client.event.AddInformationEvent;
import com.github.tartaricacid.touhoulittlemaid.client.event.ClientRecipeEvent;
import com.github.tartaricacid.touhoulittlemaid.init.InitRecipes;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.recipe.v1.sync.ClientRecipeSynchronizedEvent;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterSpecialModelRendererEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Fabric 客户端入口：按 NeoForge 生命周期顺序触发客户端初始化事件。
 */
public final class TLMFabricClient implements ClientModInitializer {
    private static final Logger LOGGER = LogManager.getLogger("touhou_little_maid_eleven");

    @Override
    public void onInitializeClient() {
        TLMFabricMod.post("FMLClientSetupEvent", new FMLClientSetupEvent());

        // 渲染器 / 模型层
        TLMFabricMod.post("EntityRenderersEvent.RegisterRenderers", new EntityRenderersEvent.RegisterRenderers());
        TLMFabricMod.post("EntityRenderersEvent.RegisterLayerDefinitions",
                new EntityRenderersEvent.RegisterLayerDefinitions());

        // 叠加层 / 按键 / 容器界面 / Tooltip / 特殊模型
        TLMFabricMod.post("RegisterGuiLayersEvent", new RegisterGuiLayersEvent());
        TLMFabricMod.post("RegisterKeyMappingsEvent", new RegisterKeyMappingsEvent());
        TLMFabricMod.post("RegisterMenuScreensEvent", new RegisterMenuScreensEvent());
        TLMFabricMod.post("RegisterClientTooltipComponentFactoriesEvent",
                new RegisterClientTooltipComponentFactoriesEvent());
        TLMFabricMod.post("RegisterSpecialModelRendererEvent", new RegisterSpecialModelRendererEvent());

        // 资源重载监听器
        TLMFabricMod.post("AddClientReloadListenersEvent", new AddClientReloadListenersEvent());

        // 饰品/背包物品的 tooltip 说明
        AddInformationEvent.register();

        // 客户端模型包下载：必须在服务端配置加载后执行，因此只在进入世界时触发
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) ->
                ClientPackDownloadManager.downloadClientPack());

        // 祭坛配方同步：NeoForge 的 RecipesReceivedEvent 在 Fabric 侧不会触发，
        // 这里接 Fabric 的配方同步事件，手册祭坛页面才能拿到配方
        ClientRecipeSynchronizedEvent.EVENT.register((client, recipes) -> {
            var altarRecipes = recipes.getAllOfType(InitRecipes.ALTAR_RECIPE.get());
            ClientRecipeEvent.setAltarRecipes(altarRecipes);
            LOGGER.info("[TLM] 已同步祭坛配方 {} 条", altarRecipes.size());
        });

        LOGGER.info("[TLM] Fabric client bootstrap finished");
    }
}
