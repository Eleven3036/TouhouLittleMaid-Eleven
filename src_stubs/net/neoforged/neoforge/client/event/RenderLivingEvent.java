package net.neoforged.neoforge.client.event;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;

public abstract class RenderLivingEvent extends Event {
    public static class Pre<T extends LivingEntityRenderState> extends RenderLivingEvent
            implements ICancellableEvent {
        private final T state;
        private final EntityRenderer<?, ?> renderer;
        private final float partialTick;
        private final PoseStack poseStack;
        private final SubmitNodeCollector submitNodeCollector;
        private boolean canceled;

        public Pre(T state, EntityRenderer<?, ?> renderer, float partialTick, PoseStack poseStack,
                   SubmitNodeCollector submitNodeCollector) {
            this.state = state;
            this.renderer = renderer;
            this.partialTick = partialTick;
            this.poseStack = poseStack;
            this.submitNodeCollector = submitNodeCollector;
        }

        public T getState() {
            return state;
        }

        public EntityRenderer<?, ?> getRenderer() {
            return renderer;
        }

        public float getPartialTick() {
            return partialTick;
        }

        public PoseStack getPoseStack() {
            return poseStack;
        }

        public SubmitNodeCollector getSubmitNodeCollector() {
            return submitNodeCollector;
        }

        @Override
        public void setCanceled(boolean canceled) {
            this.canceled = canceled;
        }

        @Override
        public boolean isCanceled() {
            return canceled;
        }
    }

    public static class Post<T extends LivingEntityRenderState> extends RenderLivingEvent {
        private final T state;
        private final EntityRenderer<?, ?> renderer;
        private final float partialTick;
        private final PoseStack poseStack;
        private final SubmitNodeCollector submitNodeCollector;

        public Post(T state, EntityRenderer<?, ?> renderer, float partialTick, PoseStack poseStack,
                    SubmitNodeCollector submitNodeCollector) {
            this.state = state;
            this.renderer = renderer;
            this.partialTick = partialTick;
            this.poseStack = poseStack;
            this.submitNodeCollector = submitNodeCollector;
        }

        public T getState() {
            return state;
        }

        public EntityRenderer<?, ?> getRenderer() {
            return renderer;
        }

        public float getPartialTick() {
            return partialTick;
        }

        public PoseStack getPoseStack() {
            return poseStack;
        }

        public SubmitNodeCollector getSubmitNodeCollector() {
            return submitNodeCollector;
        }
    }
}
