package net.neoforged.neoforge.event.entity.player;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class PlayerInteractEvent extends PlayerEvent {
    private final InteractionHand hand;
    private final BlockPos pos;
    private final Direction face;
    private final Level level;

    public PlayerInteractEvent(Player player, InteractionHand hand, BlockPos pos, Direction face) {
        super(player);
        this.hand = hand;
        this.pos = pos;
        this.face = face;
        this.level = player.level();
    }

    public InteractionHand getHand() {
        return hand;
    }

    public BlockPos getPos() {
        return pos;
    }

    public Direction getFace() {
        return face;
    }

    public Level getLevel() {
        return level;
    }

    public ItemStack getItemStack() {
        return getEntity().getItemInHand(hand);
    }

    public static class RightClickItem extends PlayerInteractEvent {
        public RightClickItem(Player player, InteractionHand hand) {
            super(player, hand, BlockPos.ZERO, Direction.NORTH);
        }

        public RightClickItem(Player player, InteractionHand hand, Vec3 hitVec) {
            super(player, hand, BlockPos.ZERO, Direction.NORTH);
        }
    }

    public static class RightClickBlock extends PlayerInteractEvent {
        private final Vec3 hitVec;

        public RightClickBlock(Player player, InteractionHand hand, BlockPos pos, Direction face, Vec3 hitVec) {
            super(player, hand, pos, face);
            this.hitVec = hitVec;
        }

        public Vec3 getHitVec() {
            return hitVec;
        }
    }

    public static class EntityInteract extends PlayerInteractEvent {
        private final Entity target;

        public EntityInteract(Player player, InteractionHand hand, Entity target) {
            super(player, hand, target.blockPosition(), Direction.NORTH);
            this.target = target;
        }

        public Entity getTarget() {
            return target;
        }
    }

    public static class EntityInteractSpecific extends EntityInteract {
        private final Vec3 localPos;

        public EntityInteractSpecific(Player player, InteractionHand hand, Entity target, Vec3 localPos) {
            super(player, hand, target);
            this.localPos = localPos;
        }

        public Vec3 getLocalPos() {
            return localPos;
        }
    }
}
