package com.github.tartaricacid.touhoulittlemaid.util;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.font.TextRenderable;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.GizmoProperties;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.gizmos.TextGizmo;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class RenderHelper {
    public static AABB getAABB(BlockPos pStart, BlockPos pEnd) {
        return new AABB(pStart.getX(), pStart.getY(), pStart.getZ(), pEnd.getX(), pEnd.getY(), pEnd.getZ());
    }

    /**
     * 提交 Bedrock 模型本体，并在方块正在被破坏时额外提交裂纹覆盖层。
     * <p>
     * 26.3 的 submitCrumblingOverlay 只负责裂纹层，且 breakProgress 为 null 时会 NPE，
     * 因此本体必须用 submitModel 提交。
     * <p>
     * 注意：7 参数版 submitModel 的最后一个 int 是 outlineColor（不是颜色），
     * 这里显式调用 9 参数版，固定本体颜色为不透明白色，避免误加白色描边。
     *
     * @param outlineColor 轮廓颜色，0 表示不描边
     */
    public static <S> void submitBedrockModel(SubmitNodeCollector collector, Model<? super S> model, S state,
                                              PoseStack poseStack, RenderType renderType, int light, int overlay,
                                              int outlineColor,
                                              @Nullable ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        collector.submitModel(model, state, poseStack, renderType, light, overlay, -1, null, outlineColor);
        if (breakProgress != null) {
            collector.submitCrumblingOverlay(model, state, poseStack, renderType, light, overlay, -1, breakProgress);
        }
    }

    /**
     * 用 submitCustomGeometry 提交文字，保证与模型/背景的绘制顺序一致。
     * 直接使用 submitText 会进入独立文本阶段，容易被后提交的自定义几何遮挡。
     */
    public static void submitText(SubmitNodeCollector collector, PoseStack poseStack, float x, float y,
                                  FormattedCharSequence text, boolean dropShadow, Font.DisplayMode displayMode,
                                  int light, int color) {
        Font font = Minecraft.getInstance().font;
        Font.PreparedText prepared = font.prepareText(text, x, y, color, dropShadow,
                displayMode == Font.DisplayMode.SEE_THROUGH, 0);
        Map<RenderType, List<TextRenderable>> byType = new LinkedHashMap<>();
        prepared.visit(new Font.GlyphVisitor() {
            @Override
            public void acceptRenderable(TextRenderable renderable) {
                byType.computeIfAbsent(renderable.renderType(displayMode), key -> new ArrayList<>()).add(renderable);
            }
        });
        byType.forEach((renderType, renderables) ->
                collector.submitCustomGeometry(poseStack, renderType, (pose, consumer) -> {
                    for (TextRenderable renderable : renderables) {
                        renderable.render(pose.pose(), consumer, light, false);
                    }
                }));
    }

    public static GizmoProperties billboardText(String text, Vec3 pos, TextGizmo.Style style, Font.DisplayMode displayMode) {
        return Gizmos.addGizmo(new DisplayModeTextGizmo(pos, text, style, displayMode));
    }
}
