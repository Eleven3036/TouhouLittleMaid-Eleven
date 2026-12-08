package com.github.tartaricacid.simplebedrockmodel.client.bedrock.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Vector3f;

public interface BedrockCube {
    int NUM_CUBE_FACES = 6;
    int VERTEX_X1_Y1_Z1 = 0,
            VERTEX_X2_Y1_Z1 = 1,
            VERTEX_X2_Y2_Z1 = 2,
            VERTEX_X1_Y2_Z1 = 3,
            VERTEX_X1_Y1_Z2 = 4,
            VERTEX_X2_Y1_Z2 = 5,
            VERTEX_X2_Y2_Z2 = 6,
            VERTEX_X1_Y2_Z2 = 7;
    int[][] VERTEX_ORDER = new int[][]{
            {VERTEX_X2_Y1_Z2, VERTEX_X1_Y1_Z2, VERTEX_X1_Y1_Z1, VERTEX_X2_Y1_Z1},
            {VERTEX_X2_Y2_Z1, VERTEX_X1_Y2_Z1, VERTEX_X1_Y2_Z2, VERTEX_X2_Y2_Z2},
            {VERTEX_X2_Y1_Z1, VERTEX_X1_Y1_Z1, VERTEX_X1_Y2_Z1, VERTEX_X2_Y2_Z1},
            {VERTEX_X1_Y1_Z2, VERTEX_X2_Y1_Z2, VERTEX_X2_Y2_Z2, VERTEX_X1_Y2_Z2},
            {VERTEX_X1_Y1_Z1, VERTEX_X1_Y1_Z2, VERTEX_X1_Y2_Z2, VERTEX_X1_Y2_Z1},
            {VERTEX_X2_Y1_Z2, VERTEX_X2_Y1_Z1, VERTEX_X2_Y2_Z1, VERTEX_X2_Y2_Z2},
    };

    /**
     * 编译 Cube 的顶点并将它们添加到提供的 VertexConsumer 中
     *
     * @param pose     当前渲染上下文的 pose
     * @param consumer 接收编译后顶点数据的顶点消费者
     * @param lightmap 光照贴图坐标（0xF000F0 表示全亮度）
     * @param overlay  叠加层颜色（通常为 0x00F000F0 表示无叠加）
     * @param color    顶点颜色（通常为 0xFFFFFFFF 表示白色）
     */
    void compile(PoseStack.Pose pose, Vector3f[] normals, VertexConsumer consumer, int lightmap, int overlay, int color);

    /**
     * 原版 ModelPart.Cube#compile(Pose, VertexConsumer, int, int, int) 没有 normals 参数，
     * 这里提供工具方法，方便子类覆写原版入口时复用自定义 UV 的编译逻辑。
     */
    static Vector3f[] createNormalArray() {
        Vector3f[] normals = new Vector3f[NUM_CUBE_FACES];
        for (int i = 0; i < normals.length; i++) {
            normals[i] = new Vector3f();
        }
        return normals;
    }

    static void computeNormals(PoseStack.Pose pose, Vector3f[] normals) {
        org.joml.Matrix3f normal = pose.normal();
        normals[0].set(-normal.m10, -normal.m11, -normal.m12);
        normals[1].set(normal.m10, normal.m11, normal.m12);
        normals[2].set(-normal.m20, -normal.m21, -normal.m22);
        normals[3].set(normal.m20, normal.m21, normal.m22);
        normals[4].set(-normal.m00, -normal.m01, -normal.m02);
        normals[5].set(normal.m00, normal.m01, normal.m02);
    }
}
