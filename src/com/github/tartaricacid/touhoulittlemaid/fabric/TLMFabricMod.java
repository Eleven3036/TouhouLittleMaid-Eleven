package com.github.tartaricacid.touhoulittlemaid.fabric;

import com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid;
import com.github.tartaricacid.touhoulittlemaid.command.RootCommand;
import com.github.tartaricacid.touhoulittlemaid.datapack.resources.KaomojiDataReloadListener;
import com.github.tartaricacid.touhoulittlemaid.datapack.resources.SkillsDataReloadListener;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.event.maid.MaidPortalSoulHandler;
import com.github.tartaricacid.touhoulittlemaid.init.InitRecipes;
import com.github.tartaricacid.touhoulittlemaid.network.message.SyncBaublePackage;
import com.github.tartaricacid.touhoulittlemaid.util.IdentifierUtil;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.recipe.v1.sync.RecipeSynchronization;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SimpleEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.event.lifecycle.InterModEnqueueEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.neoforgespi.language.IModInfo;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Fabric 主入口：用 NeoForge 兼容事件总线驱动原有的 NeoForge 模组代码。
 */
public final class TLMFabricMod implements ModInitializer {
    private static final Logger LOGGER = LogManager.getLogger(TouhouLittleMaid.MOD_ID);
    private static final IModInfo MOD_INFO = new SimpleModInfo();

    /**
     * 模组总线，对应 NeoForge 的 mod event bus。
     */
    public static final IEventBus MOD_BUS = new SimpleEventBus();

    private static TouhouLittleMaid instance;

    @Override
    public void onInitialize() {
        boolean client = FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT;
        try {
            instance = new TouhouLittleMaid(MOD_BUS, new ModContainer(MOD_INFO));
        } catch (Throwable throwable) {
            LOGGER.error("[TLM] TouhouLittleMaid constructor failed", throwable);
            throw throwable;
        }

        registerSubscribers(client);

        // 全局战利品注入：替代 Fabric 下不存在的 NeoForge neoforge:add_table 修改器
        TLMLootEvents.register();

        // 注册类事件：注册表写入 / 网络 payload / 能力
        post("RegisterEvent", new RegisterEvent());
        post("RegisterPayloadHandlersEvent", new RegisterPayloadHandlersEvent());
        post("RegisterCapabilitiesEvent", new RegisterCapabilitiesEvent());

        // 实体属性：收集后反射写入 DefaultAttributes.SUPPLIERS
        EntityAttributeCreationEvent attributeEvent = post("EntityAttributeCreationEvent",
                new EntityAttributeCreationEvent());
        try {
            LOGGER.info("[TLM] EntityAttributeCreationEvent flushed {} attribute suppliers",
                    attributeEvent.flush());
        } catch (Throwable throwable) {
            LOGGER.error("[TLM] EntityAttributeCreationEvent flush failed", throwable);
        }

        // 实体生成位置：收集后反射写入 SpawnPlacements.DATA_BY_TYPE
        RegisterSpawnPlacementsEvent spawnEvent = post("RegisterSpawnPlacementsEvent",
                new RegisterSpawnPlacementsEvent());
        try {
            LOGGER.info("[TLM] RegisterSpawnPlacementsEvent flushed {} placements", spawnEvent.flush());
        } catch (Throwable throwable) {
            LOGGER.error("[TLM] RegisterSpawnPlacementsEvent flush failed", throwable);
        }

        post("FMLCommonSetupEvent", new FMLCommonSetupEvent());
        post("InterModEnqueueEvent", new InterModEnqueueEvent());

        // 祭坛配方用的是自定义序列化器，Fabric 默认只同步已登记的序列化器，
        // 不登记的话客户端拿不到祭坛配方（手册祭坛页面会显示空配方）
        RecipeSynchronization.synchronizeRecipeSerializer(InitRecipes.ALTAR_RECIPE_SERIALIZER.get());

        // /tlm 命令（移植端没有 RegisterCommandsEvent，改用 Fabric 命令回调）
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                RootCommand.register(dispatcher));

        // 抱着女仆时用鞍右键：弹出乘客（对应 PlayerInteractEvent.RightClickItem）
        UseItemCallback.EVENT.register((player, level, hand) -> {
            if (player.getFirstPassenger() instanceof EntityMaid && player.getItemInHand(hand).is(Items.SADDLE)) {
                player.ejectPassengers();
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        });

        // 玩家穿传送门后取得魂符时，自动把留在原地等待的女仆收回魂符
        ServerTickEvents.END_SERVER_TICK.register(MaidPortalSoulHandler::tick);

        // 数据包资源重载：表情数据与女仆技能
        ResourceManagerHelper.get(PackType.SERVER_DATA).registerReloadListener(new SimpleSynchronousResourceReloadListener() {
            @Override
            public Identifier getFabricId() {
                return IdentifierUtil.modLoc("kaomoji");
            }

            @Override
            public void onResourceManagerReload(ResourceManager resourceManager) {
                new KaomojiDataReloadListener().onResourceManagerReload(resourceManager);
            }
        });
        ResourceManagerHelper.get(PackType.SERVER_DATA).registerReloadListener(new SimpleSynchronousResourceReloadListener() {
            @Override
            public Identifier getFabricId() {
                return IdentifierUtil.modLoc("skill");
            }

            @Override
            public void onResourceManagerReload(ResourceManager resourceManager) {
                new SkillsDataReloadListener().onResourceManagerReload(resourceManager);
            }
        });

        // 玩家进入世界：补发 NeoForge 的登录/加入世界事件（魂符由触发器统一发放，不再额外赠送）
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            var player = handler.getPlayer();
            NeoForge.EVENT_BUS.post(new PlayerEvent.PlayerLoggedInEvent(player));
            NeoForge.EVENT_BUS.post(new EntityJoinLevelEvent(player, player.level()));
            // 补发已加载女仆需要同步到客户端的饰品信息（对应 PlayerEvent.StartTracking）
            ServerLevel level = (ServerLevel) player.level();
            for (Entity entity : level.getAllEntities()) {
                if (entity instanceof EntityMaid maid) {
                    var syncClientBauble = maid.getMaidBauble().getSyncClientBauble(maid);
                    if (!syncClientBauble.isEmpty()) {
                        PacketDistributor.sendToPlayer(player,
                                SyncBaublePackage.fullSync(maid.getId(), syncClientBauble));
                    }
                }
            }
        });

        LOGGER.info("[TLM] Fabric bootstrap finished (client={})", client);
    }

    private static void registerSubscribers(boolean client) {
        int registered = 0;
        for (SubscriberList.Entry entry : SubscriberList.ENTRIES) {
            if (entry.clientOnly() && !client) {
                continue;
            }
            try {
                Class<?> type = Class.forName(entry.className());
                // 订阅类在 NeoForge 中会注册到指定总线；移植期同时挂到两条总线，
                // 保证无论事件从哪条总线 post 都能收到（同一事件不会被重复触发）。
                if (entry.modBus()) {
                    MOD_BUS.register(type);
                    NeoForge.EVENT_BUS.register(type);
                } else {
                    NeoForge.EVENT_BUS.register(type);
                    MOD_BUS.register(type);
                }
                registered++;
            } catch (Throwable throwable) {
                LOGGER.error("[TLM] Failed to register event subscriber {}", entry.className(), throwable);
            }
        }
        LOGGER.info("[TLM] Registered {} event subscriber classes", registered);
    }

    /**
     * 在模组总线上投递事件，单次失败不会中断启动。
     */
    public static <T extends Event> T post(String name, T event) {
        try {
            MOD_BUS.post(event);
        } catch (Throwable throwable) {
            LOGGER.error("[TLM] Event {} failed", name, throwable);
        }
        return event;
    }

    public static TouhouLittleMaid getInstance() {
        return instance;
    }

    private static final class SimpleModInfo implements IModInfo {
        @Override
        public String getModId() {
            return TouhouLittleMaid.MOD_ID;
        }

        @Override
        public String getDisplayName() {
            return "Touhou Little Maid (Fabric 26.3 Port)";
        }

        @Override
        public String getVersion() {
            return "3.0.1";
        }
    }
}
