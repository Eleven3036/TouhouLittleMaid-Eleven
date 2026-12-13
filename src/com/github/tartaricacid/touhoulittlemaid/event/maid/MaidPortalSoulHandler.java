package com.github.tartaricacid.touhoulittlemaid.event.maid;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.init.InitItems;
import com.github.tartaricacid.touhoulittlemaid.util.MaidItemStorageHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.apache.commons.lang3.function.Consumers;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 玩家通过传送门跨维度时，把处于跟随状态的女仆收进玩家身上的魂符。
 * 玩家身上没有空魂符时，女仆原地坐下并取消跟随，同时提示玩家；
 * 之后玩家一旦取得空魂符，留下的女仆会自动被收进魂符。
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

        boolean missingSoulSpell = false;
        for (EntityMaid maid : maids) {
            int slot = findEmptySoulSpellSlot(player);
            if (slot < 0) {
                maid.setWaitingSoulSpell(true);
                waitInPlace(maid);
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
     * 周期性检查：玩家身上取得空魂符后，把之前留在原地等待的女仆自动收进魂符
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

        for (ServerLevel level : server.getAllLevels()) {
            List<? extends EntityMaid> maids = level.getEntities(EntityMaid.TYPE,
                    maid -> maid.isWaitingSoulSpell() && maid.isAlive());
            for (EntityMaid maid : maids) {
                EntityReference<LivingEntity> owner = maid.getOwnerReference();
                if (owner == null) {
                    continue;
                }
                ServerPlayer player = players.get(owner.getUUID());
                if (player == null) {
                    continue;
                }

                int slot = findEmptySoulSpellSlot(player);
                if (slot < 0) {
                    players.remove(player.getUUID());
                    continue;
                }

                storeMaid(player, maid, slot);
                player.sendSystemMessage(Component
                        .translatable("message.touhou_little_maid_eleven.portal.maid_back_to_soul_spell")
                        .withStyle(ChatFormatting.GOLD));
            }
        }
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
