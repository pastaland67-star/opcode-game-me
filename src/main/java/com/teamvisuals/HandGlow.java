package com.teamvisuals;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;

/** Светящийся контур и подсветка пустой руки. */
public final class HandGlow {

    public static void draw(PoseStack pose, SubmitNodeCollector collector, ModelPart arm) {
        Minecraft mc = Minecraft.getInstance();
        if (!Config.on("handGlow") || mc.player == null) return;
        int rgb = Config.color("glowColor");
        double pulse = 0.75 + 0.25 * Math.sin(System.currentTimeMillis() / 400.0);
        int line = ((int) (255 * pulse) << 24) | rgb;
        int fill = (Math.min(255, Config.get("glowFill") * 14) << 24) | rgb;
        float t = Config.get("glowWidth") * 0.0022f;

        pose.pushPose();
        arm.translateAndRotate(pose);
        // размеры руки берём из самой модели (широкая или тонкая)
        boolean right = arm.x < 0;
        boolean slim = mc.player.getSkin().model().getSerializedName().equals("slim");
        float width = slim ? 3 : 4;
        float x0 = (right ? -(width - 1) : -1) / 16f - 0.002f, x1 = (right ? 1 : width - 1) / 16f + 0.002f;
        float y0 = -2 / 16f - 0.002f, y1 = 10 / 16f + 0.002f;
        float z0 = -2 / 16f - 0.002f, z1 = 2 / 16f + 0.002f;

        collector.submitCustomGeometry(pose, RenderTypes.debugFilledBox(), (p, buffer) -> {
            if ((fill >>> 24) > 0) box(p, buffer, x0, y0, z0, x1, y1, z1, fill);
            for (float x : new float[]{x0, x1}) {
                for (float z : new float[]{z0, z1}) box(p, buffer, x - t, y0, z - t, x + t, y1, z + t, line);
            }
            for (float y : new float[]{y0, y1}) {
                for (float z : new float[]{z0, z1}) box(p, buffer, x0, y - t, z - t, x1, y + t, z + t, line);
                for (float x : new float[]{x0, x1}) box(p, buffer, x - t, y - t, z0, x + t, y + t, z1, line);
            }
        });
        pose.popPose();
    }

    private static void box(PoseStack.Pose p, VertexConsumer b, float x0, float y0, float z0, float x1, float y1, float z1, int c) {
        face(p, b, c, x0, y0, z0, x1, y0, z0, x1, y1, z0, x0, y1, z0);
        face(p, b, c, x0, y0, z1, x0, y1, z1, x1, y1, z1, x1, y0, z1);
        face(p, b, c, x0, y0, z0, x0, y1, z0, x0, y1, z1, x0, y0, z1);
        face(p, b, c, x1, y0, z0, x1, y0, z1, x1, y1, z1, x1, y1, z0);
        face(p, b, c, x0, y0, z0, x0, y0, z1, x1, y0, z1, x1, y0, z0);
        face(p, b, c, x0, y1, z0, x1, y1, z0, x1, y1, z1, x0, y1, z1);
    }

    private static void face(PoseStack.Pose p, VertexConsumer b, int c, float... v) {
        for (int i = 0; i < 12; i += 3) b.addVertex(p, v[i], v[i + 1], v[i + 2]).setColor(c);
        for (int i = 9; i >= 0; i -= 3) b.addVertex(p, v[i], v[i + 1], v[i + 2]).setColor(c);
    }
}
