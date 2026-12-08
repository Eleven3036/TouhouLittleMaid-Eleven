package net.neoforged.neoforge.event.level;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;

public abstract class BlockEvent extends Event implements ICancellableEvent {
    private final Level level;

    public BlockEvent(Level level) {
        this.level = level;
    }

    public Level getLevel() {
        return level;
    }

    public static class FarmlandTrampleEvent extends BlockEvent {
        private final BlockPos pos;
        private final BlockState state;
        private final Entity entity;
        private final float fallDistance;

        public FarmlandTrampleEvent(Level level, BlockPos pos, BlockState state, float fallDistance, Entity entity) {
            super(level);
            this.pos = pos;
            this.state = state;
            this.entity = entity;
            this.fallDistance = fallDistance;
        }

        public BlockPos getPos() {
            return pos;
        }

        public BlockState getState() {
            return state;
        }

        public Entity getEntity() {
            return entity;
        }

        public float getFallDistance() {
            return fallDistance;
        }
    }
}
