package com.github.tartaricacid.touhoulittlemaid.event;
import com.github.tartaricacid.touhoulittlemaid.util.PortAccess;

import net.neoforged.neoforge.attachment.AttachmentCompat;

import com.github.tartaricacid.touhoulittlemaid.data.MaidNumAttachment;
import com.github.tartaricacid.touhoulittlemaid.data.PowerAttachment;
import com.github.tartaricacid.touhoulittlemaid.entity.ai.goal.MaidTemptGoal;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.init.InitDataAttachment;
import com.github.tartaricacid.touhoulittlemaid.network.message.SyncDataPackage;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Creeper;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

import static com.github.tartaricacid.touhoulittlemaid.init.InitDataAttachment.POWER_NUM;

@EventBusSubscriber
public class EntityJoinWorldEvent {
    @SubscribeEvent
    public static void onCreeperJoinWorld(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof Creeper creeper) {
            creeper.getGoalSelector().addGoal(1, new AvoidEntityGoal<>(creeper, EntityMaid.class, 6, 1, 1.2));
        }
    }

    @SubscribeEvent
    public static void onAnimalJoinWorld(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof Animal animal) {
            // 先复制一遍进行遍历，避免出现 ConcurrentModificationException
            var goals = List.copyOf(animal.getGoalSelector().getAvailableGoals());
            goals.stream().filter(goal -> goal.getGoal() instanceof TemptGoal).findFirst().ifPresent(g -> {
                if (g.getGoal() instanceof TemptGoal temptGoal
                        && com.github.tartaricacid.touhoulittlemaid.util.PortAccess.getField(temptGoal, TemptGoal.class, "mob") instanceof PathfinderMob pathfinderMob) {
                    MaidTemptGoal maidTemptGoal = new MaidTemptGoal(pathfinderMob,
                            com.github.tartaricacid.touhoulittlemaid.util.PortAccess.<Double>getField(temptGoal, TemptGoal.class, "speedModifier"),
                            com.github.tartaricacid.touhoulittlemaid.util.PortAccess.<net.minecraft.world.item.crafting.Ingredient>getField(temptGoal, TemptGoal.class, "items"),
                            com.github.tartaricacid.touhoulittlemaid.util.PortAccess.<Boolean>getField(temptGoal, TemptGoal.class, "canScare"));
                    animal.getGoalSelector().addGoal(g.getPriority(), maidTemptGoal);
                }
            });
        }
    }

    @SubscribeEvent
    public static void onPlayerJoinWorld(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            PowerAttachment power = AttachmentCompat.getData(player, POWER_NUM);
            MaidNumAttachment maidNum = AttachmentCompat.getData(player, InitDataAttachment.MAID_NUM);
            PacketDistributor.sendToPlayer(player, new SyncDataPackage(power.get(), maidNum.get()));
        }
    }
}