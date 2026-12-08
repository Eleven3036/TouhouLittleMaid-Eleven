package com.github.tartaricacid.simplebedrockmodel.client.bedrock.model;

import com.github.tartaricacid.simplebedrockmodel.client.bedrock.BedrockModelProvider;
import com.google.common.collect.Lists;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Util;
import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Map;

/**
 * 26.3 中 {@link ModelPart} 变成了 final，无法继续继承。
 * <p>
 * 这里改为组合：内部持有一个 {@link ModelPart} 用于承载初始姿势等原版数据，
 * 自身保留几何数据（cubes/children）和渲染需要的公开字段，保持原有动画逻辑不变。
 */
public class BedrockPart {
    private static final int MAX_LIGHT_TEXTURE = LightCoordsUtil.pack(15, 15);
    private static final Vector3f[] NORMALS = Util.make(new Vector3f[6], array -> {
        for (int i = 0; i < array.length; i++) {
            array[i] = new Vector3f();
        }
    });

    private final ModelPart part;
    private final List<ModelPart.Cube> cubes = Lists.newArrayList();
    private final Map<String, BedrockPart> children = new Object2ObjectArrayMap<>();
    /**
     * 与内部 ModelPart 共享的集合，加载完成后原版 ModelPart 树就能递归到真实的 cubes/children，
     * 这样 26.3 的原版 submitModel 渲染管线也能正常渲染 Simple Bedrock 模型。
     */
    private final List<ModelPart.Cube> vanillaCubes;
    private final Map<String, ModelPart> vanillaChildren;

    public float x, y, z;
    public float xRot, yRot, zRot;
    public float xScale = 1.0F, yScale = 1.0F, zScale = 1.0F;
    public boolean visible = true;
    public boolean skipDraw = false;

    public float offsetX = 0, offsetY = 0, offsetZ = 0;
    public @Nullable BedrockPart parent = null;
    public boolean illuminated = false;
    public boolean mirror = false;

    public BedrockPart() {
        this.vanillaCubes = Lists.newArrayList();
        this.vanillaChildren = new Object2ObjectArrayMap<>();
        this.part = new ModelPart(this.vanillaCubes, this.vanillaChildren);
    }

    public ModelPart getModelPart() {
        return this.part;
    }

    public static @Nullable BedrockPart rootOf(Object model) {
        if (model instanceof BedrockModelProvider provider) {
            return provider.getBedrockRoot();
        }
        return null;
    }

    public void setPos(float x, float y, float z) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.part.setPos(x, y, z);
    }

    public void setRotation(float xRot, float yRot, float zRot) {
        this.xRot = xRot;
        this.yRot = yRot;
        this.zRot = zRot;
        this.part.setRotation(xRot, yRot, zRot);
    }

    public void setInitialPose(PartPose pose) {
        this.part.setInitialPose(pose);
    }

    public PartPose getInitialPose() {
        return this.part.getInitialPose();
    }

    /**
     * 递归重置自身与所有子骨骼的姿势。
     * <p>
     * 26.3 中 ModelPart 已无法继承，Model#resetPose 只会遍历原版 ModelPart 树（这里是空的），
     * 因此动画开始前必须由我们自己递归重置 BedrockPart 上的字段。
     */
    public void resetPoseRecursively() {
        this.resetPose();
        for (BedrockPart child : this.children.values()) {
            child.resetPoseRecursively();
        }
    }

    public int getChildCount() {
        return this.children.size();
    }

    public int getTotalCubeCount() {
        int count = this.cubes.size();
        for (BedrockPart child : this.children.values()) {
            count += child.getTotalCubeCount();
        }
        return count;
    }

    public void resetPose() {
        PartPose pose = this.part.getInitialPose();
        this.x = pose.x();
        this.y = pose.y();
        this.z = pose.z();
        this.xRot = pose.xRot();
        this.yRot = pose.yRot();
        this.zRot = pose.zRot();
        this.xScale = 1.0F;
        this.yScale = 1.0F;
        this.zScale = 1.0F;
        this.offsetX = 0;
        this.offsetY = 0;
        this.offsetZ = 0;
        this.part.resetPose();
    }

    public void render(PoseStack poseStack, VertexConsumer consumer, int lightmap, int overlay, int color) {
        int cubePackedLight = illuminated ? MAX_LIGHT_TEXTURE : lightmap;
        if (this.visible) {
            boolean xNearZero = -1E-5F < xScale && xScale < 1E-5F;
            boolean yNearZero = -1E-5F < yScale && yScale < 1E-5F;
            boolean zNearZero = -1E-5F < zScale && zScale < 1E-5F;
            if ((xNearZero && yNearZero) || (xNearZero && zNearZero) || (yNearZero && zNearZero)) {
                return;
            }

            if (!this.cubes.isEmpty() || !this.children.isEmpty()) {
                poseStack.pushPose();
                this.translateAndRotate(poseStack);
                if (!this.skipDraw) {
                    this.compile(poseStack.last(), consumer, cubePackedLight, overlay, color);
                }

                for (BedrockPart part : this.children.values()) {
                    part.render(poseStack, consumer, cubePackedLight, overlay, color);
                }

                poseStack.popPose();
            }
        }
    }

    public void translateAndRotate(PoseStack poseStack) {
        poseStack.translate((this.x / 16.0F) + this.offsetX, (this.y / 16.0F) + this.offsetY, (this.z / 16.0F) + this.offsetZ);
        if (this.xRot != 0.0F || this.yRot != 0.0F || this.zRot != 0.0F) {
            poseStack.rotate(new Quaternionf().rotationZYX(this.zRot, this.yRot, this.xRot));
        }

        if (this.xScale != 1.0F || this.yScale != 1.0F || this.zScale != 1.0F) {
            poseStack.scale(this.xScale, this.yScale, this.zScale);
        }
    }

    public void compile(PoseStack.Pose pose, VertexConsumer consumer, int lightmap, int overlay, int color) {
        Matrix3f normal = pose.normal();
        NORMALS[0].set(-normal.m10, -normal.m11, -normal.m12);
        NORMALS[1].set(normal.m10, normal.m11, normal.m12);
        NORMALS[2].set(-normal.m20, -normal.m21, -normal.m22);
        NORMALS[3].set(normal.m20, normal.m21, normal.m22);
        NORMALS[4].set(-normal.m00, -normal.m01, -normal.m02);
        NORMALS[5].set(normal.m00, normal.m01, normal.m02);
        for (ModelPart.Cube cube : this.cubes) {
            if (cube instanceof BedrockCube bedrockCube) {
                bedrockCube.compile(pose, NORMALS, consumer, lightmap, overlay, color);
            }
        }
    }

    /**
     * 将 BedrockPart 上的姿势字段同步到内部 ModelPart 树，供原版渲染管线使用。
     * 需要在应用完所有动画之后调用。
     */
    public void syncToModelParts() {
        this.part.x = this.x;
        this.part.y = this.y;
        this.part.z = this.z;
        this.part.xRot = this.xRot;
        this.part.yRot = this.yRot;
        this.part.zRot = this.zRot;
        this.part.xScale = this.xScale;
        this.part.yScale = this.yScale;
        this.part.zScale = this.zScale;
        this.part.visible = this.visible;
        this.part.skipDraw = this.skipDraw;
        for (BedrockPart child : this.children.values()) {
            child.syncToModelParts();
        }
    }

    public void addChild(String name, BedrockPart model) {
        this.children.put(name, model);
        this.vanillaChildren.put(name, model.getModelPart());
        model.parent = this;
    }

    public void addCube(BedrockCube cube) {
        if (cube instanceof ModelPart.Cube c) {
            this.cubes.add(c);
            this.vanillaCubes.add(c);
        }
    }

    @Nullable
    public BedrockPart getParent() {
        return parent;
    }

    public float getInitRotX() {
        return this.part.getInitialPose().xRot();
    }

    public float getInitRotY() {
        return this.part.getInitialPose().yRot();
    }

    public float getInitRotZ() {
        return this.part.getInitialPose().zRot();
    }
}
