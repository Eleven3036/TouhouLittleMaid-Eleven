package net.neoforged.neoforge.client.event;

import net.neoforged.bus.api.Event;

/**
 * 渲染阶段事件占位。项目只按阶段类型订阅，不读取事件字段。
 */
public abstract class RenderLevelStageEvent extends Event {
    public static class AfterOpaqueFeatures extends RenderLevelStageEvent {
    }

    public static class AfterOpaqueBlocks extends RenderLevelStageEvent {
    }

    public static class AfterTranslucentParticles extends RenderLevelStageEvent {
    }
}
