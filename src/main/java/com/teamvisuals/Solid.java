package com.teamvisuals;

import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Кубики и пирамиды для косметики и питомцев: координаты модели переводятся матрицей m (относительно камеры). */
final class Solid {
    private final Matrix4f m;
    private final Vec3 camera;

    Solid(Vec3 camera, Vec3 origin) {
        this.camera = camera;
        this.m = new Matrix4f().translation((float) (origin.x - camera.x), (float) (origin.y - camera.y), (float) (origin.z - camera.z));
    }

    private Solid(Solid other) {
        this.camera = other.camera;
        this.m = new Matrix4f(other.m);
    }

    Solid copy() { return new Solid(this); }

    Solid move(double x, double y, double z) {
        m.translate((float) x, (float) y, (float) z);
        return this;
    }

    Solid turnX(double degrees) { m.rotateX((float) Math.toRadians(degrees)); return this; }
    Solid turnY(double degrees) { m.rotateY((float) Math.toRadians(degrees)); return this; }
    Solid turnZ(double degrees) { m.rotateZ((float) Math.toRadians(degrees)); return this; }
    Solid scale(float s) { m.scale(s); return this; }

    Vec3 p(double x, double y, double z) {
        Vector3f v = m.transformPosition(new Vector3f((float) x, (float) y, (float) z));
        return camera.add(v.x, v.y, v.z);
    }

    static int shade(int rgb, double s, float a) {
        int r = (int) (((rgb >> 16) & 255) * s), g = (int) (((rgb >> 8) & 255) * s), b = (int) ((rgb & 255) * s);
        return Effects.argb((r << 16) | (g << 8) | b, a);
    }

    void box(double x, double y, double z, double sx, double sy, double sz, int rgb, float a) {
        double hx = sx / 2, hy = sy / 2, hz = sz / 2;
        Vec3 a0 = p(x - hx, y - hy, z - hz), a1 = p(x + hx, y - hy, z - hz), a2 = p(x + hx, y - hy, z + hz), a3 = p(x - hx, y - hy, z + hz);
        Vec3 b0 = p(x - hx, y + hy, z - hz), b1 = p(x + hx, y + hy, z - hz), b2 = p(x + hx, y + hy, z + hz), b3 = p(x - hx, y + hy, z + hz);
        Effects.quad(b0, b3, b2, b1, shade(rgb, 1.0, a));
        Effects.quad(a0, a1, a2, a3, shade(rgb, 0.5, a));
        Effects.quad(a3, a2, b2, b3, shade(rgb, 0.85, a));
        Effects.quad(a0, b0, b1, a1, shade(rgb, 0.7, a));
        Effects.quad(a1, b1, b2, a2, shade(rgb, 0.78, a));
        Effects.quad(a0, a3, b3, b0, shade(rgb, 0.62, a));
    }

    void pyramid(double x, double y, double z, double base, double height, int rgb, float a) {
        double h = base / 2;
        Vec3[] c = {p(x - h, y, z - h), p(x + h, y, z - h), p(x + h, y, z + h), p(x - h, y, z + h)};
        Vec3 top = p(x, y + height, z);
        double[] s = {0.7, 0.78, 0.85, 0.62};
        for (int i = 0; i < 4; i++) Effects.quad(c[i], c[(i + 1) % 4], top, top, shade(rgb, s[i], a));
    }
}
