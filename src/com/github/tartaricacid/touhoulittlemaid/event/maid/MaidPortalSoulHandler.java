package com.github.tartaricacid.touhoulittlemaid.event.maid;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.init.InitItems;
import com.github.tartaricacid.touhoulittlemaid.util.MaidItemStorageHelper;
import com.github.tartaricacid.touhoulittlemaid.world.data.MaidWaitingSoulData;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.apache.commons.lang3.function.Consumers;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 玩家通过传送门跨维度时，把处于跟随状态的女仆收进玩家身上的魂符。
 * 玩家身上没有空魂符时，女仆取消跟随并原地等待，同时提示玩家；
 * 之后玩家一旦取得空魂符，留下的女仆会自动被收进魂符（支持跨维度、跨区块卸载）。
 */
public final class MaidPortalSoulHandler {
    /**
     * 检查玩家是否取得魂符的间隔（tick）
     */
    private static final int CHECK_INTERVAL = 20;

    private MaidPortalSoulHandler() {
    }

    public static void onPlayerEnterPortal(ServerPlayer player, ServerLevel originLevel) {
        List<? extends EntityMaid> maids = originLevel.getEntities(EntityMaid.TYPE,
                maid -> maid.isAlive() && maid.isOwnedBy(player)
                        && (!maid.isPassenger() || maid.getVehicle() == player)
                        && !maid.isHomeModeEnable() && !maid.isMaidInSittingPose());
        if (maids.isEmpty()) {
            return;
        }

        MaidWaitingSoulData waitingData = MaidWaitingSoulData.get(originLevel);
        boolean missingSoulSpell = false;
        for (EntityMaid maid : maids) {
            int slot = findEmptySoulSpellSlot(player);
            if (slot < 0) {
                maid.setWaitingSoulSpell(true);
                waitInPlace(maid);
                if (waitingData != null) {
                    waitingData.add(maid);
                }
                missingSoulSpell = true;
                continue;
            }
            storeMaid(player, maid, slot);
        }

        if (missingSoulSpell) {
            player.sendSystemMessage(Component
                    .translatable("message.touhou_little_maid_eleven.portal.no_soul_spell")
                    .withStyle(ChatFormatting.DARK_RED));
        }
    }

    /**
     * 周期性检查：玩家身上取得空魂符后，把之前留在原地等待的女仆自动收进魂符。
     * 通过存档索引（维度 + 坐标）找回女仆，因此另一个维度、区块已卸载也能收回。
     */
    public static void tick(MinecraftServer server) {
        if (server.getTickCount() % CHECK_INTERVAL != 0) {
            return;
        }

        Map<UUID, ServerPlayer> players = new HashMap<>();
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (findEmptySoulSpellSlot(player) >= 0) {
                players.put(player.getUUID(), player);
            }
        }
        if (players.isEmpty()) {
            return;
        }

        ServerLevel overWorld = server.overworld();
        MaidWaitingSoulData waitingData = MaidWaitingSoulData.get(overWorld);
        if (waitingData == null) {
            return;
        }

        // 兜底：已加载但没登记的等待女仆补登记（兼容旧存档）
        syncLoadedWaitingMaids(server, waitingData);

        for (MaidWaitingSoulData.WaitEntry entry : new ArrayList<>(waitingData.entries().values())) {
            ServerPlayer player = players.get(entry.ownerId());
            if (player == null) {
                continue;
            }

            int slot = findEmptySoulSpellSlot(player);
            if (slot < 0) {
                players.remove(entry.ownerId());
                continue;
            }

            EntityMaid maid = findMaid(server, entry);
            if (maid == null) {
                // 女仆已不存在（死亡/被移除），不再继续等待
                waitingData.remove(entry.maidId());
                continue;
            }

            storeMaid(player, maid, slot);
            waitingData.remove(entry.maidId());
            player.sendSystemMessage(Component
                    .translatable("message.touhou_little_maid_eleven.portal.maid_back_to_soul_spell")
                    .withStyle(ChatFormatting.GOLD));
        }
    }

    private static void syncLoadedWaitingMaids(MinecraftServer server, MaidWaitingSoulData waitingData) {
        for (ServerLevel level : server.getAllLevels()) {
            List<? extends EntityMaid> maids = level.getEntities(EntityMaid.TYPE,
                    maid -> maid.isWaitingSoulSpell() && maid.isAlive());
            for (EntityMaid maid : maids) {
                if (!waitingData.entries().containsKey(maid.getUUID())) {
                    waitingData.add(maid);
                }
            }
        }
    }

    private static EntityMaid findMaid(MinecraftServer server, MaidWaitingSoulData.WaitEntry entry) {
        Identifier identifier = Identifier.tryParse(entry.dimension());
        if (identifier == null) {
            return null;
        }
        ServerLevel level = server.getLevel(ResourceKey.create(Registries.DIMENSION, identifier));
        if (level == null) {
            return null;
        }
        // 强制加载女仆所在区块，再从实体索引里精确取回（区块未加载时 getEntities 扫不到她）
        level.getChunk(entry.pos().getX() >> 4, entry.pos().getZ() >> 4);
        Entity entity = level.getEntity(entry.maidId());
        if (entity instanceof EntityMaid maid && maid.isAlive()) {
            return maid;
        }
        return null;
    }

    private static void storeMaid(ServerPlayer player, EntityMaid maid, int slot) {
        // 标记不能写进魂符，否则放出后会立刻又被自动收走
        maid.setWaitingSoulSpell(false);
        // 被玩家抱着的女仆先下来，避免跨维度后还挂在原维度的玩家身上
        if (maid.isPassenger()) {
            maid.stopRiding();
        }

        ItemStack soulSpell = InitItems.SMART_SLAB_HAS_MAID.get().getDefaultInstance();
        MaidItemStorageHelper.saveMaid(soulSpell, maid, Consumers.nop());

        maid.playSound(SoundEvents.PLAYER_SPLASH, 1.0F,
                maid.level().getRandom().nextFloat() * 0.1F + 0.9F);
        maid.spawnExplosionParticle();
        maid.discard();

        player.getInventory().setItem(slot, soulSpell);
        player.getCooldowns().addCooldown(soulSpell, 20);
    }

    private static int findEmptySoulSpellSlot(ServerPlayer player) {
        Inventory inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (stack.is(InitItems.SMART_SLAB_EMPTY.get())) {
                return i;
            }
        }
        return -1;
    }

    /**
     * 取消跟随并原地等待：把家定在当前位置、进入待命模式，不坐下
     */
    private static void waitInPlace(EntityMaid maid) {
        if (maid.isPassenger()) {
            maid.stopRiding();
        }
        maid.getSchedulePos().setHomeModeEnable(maid, maid.blockPosition());
        maid.setHomeModeEnable(true);
        maid.getNavigation().stop();
    }
}
