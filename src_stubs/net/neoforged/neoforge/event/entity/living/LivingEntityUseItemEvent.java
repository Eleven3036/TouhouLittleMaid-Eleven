package net.neoforged.neoforge.event.entity.living;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public class LivingEntityUseItemEvent extends LivingEvent {
    private final ItemStack item;
    private int duration;

    public LivingEntityUseItemEvent(LivingEntity entity, ItemStack item, int duration) {
        super(entity);
        this.item = item;
        this.duration = duration;
    }

    public ItemStack getItem() {
        return item;
    }

    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public static class Finish extends LivingEntityUseItemEvent {
        private ItemStack resultStack;

        public Finish(LivingEntity entity, ItemStack item, int duration, ItemStack resultStack) {
            super(entity, item, duration);
            this.resultStack = resultStack;
        }

        public Finish(LivingEntity entity, ItemStack item, int duration) {
            this(entity, item, duration, item);
        }

        public ItemStack getResultStack() {
            return resultStack;
        }

        public void setResultStack(ItemStack resultStack) {
            this.resultStack = resultStack;
        }
    }
}
