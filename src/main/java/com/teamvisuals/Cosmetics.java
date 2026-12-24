package com.teamvisuals;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Косметика на персонаже (F5): нимб, шарики, кольцо у ног, предмет на голову, хвост, предмет на спину. */
public final class Cosmetics {
    public static final String[] HALO_STYLES = {"Ring", "Double", "Glow"};
    public static final String[] ORB_MODES = {"Ring", "Spiral"};
    public static final String[] RING_MODES = {"One", "Gradient", "Rainbow"};
    public static final String[] HEAD_TYPES = {"Crown", "Horns", "Cat Ears", "Bunny Ears", "Antenna"};
    public static final String[] TAIL_TYPES = {"Cat", "Fox", "Devil"};
    public static final String[] BACK_TYPES = {"Backpack", "Jetpack", "Shield"};

    static void render(LocalPlayer p, Vec3 feet, float partial, boolean third) {
        if (!third || p.isInvisible() || p.isFallFlying()) return;
        double time = (System.currentTimeMillis() % 1000000L) / 1000.0;
        float height = p.getBbHeight();
        float head = Mth.rotLerp(partial, p.yHeadRotO, p.yHeadRot);
        float body = Mth.rotLerp(partial, p.yBodyRotO, p.yBodyRot);
        if (Config.on("headItem")) headItem(new Solid(camera(), feet).move(0, height, 0).turnY(-head), time);
        if (Config.on("tail")) tail(new Solid(camera(), feet).turnY(-body), height, time);
        if (Config.on("backItem")) backItem(new Solid(camera(), feet).turnY(-body), height, time);
        if (Config.on("halo")) halo(feet, height, time);
        if (Config.on("orbs")) orbs(feet, height, time);
        if (Config.on("auraRing")) ring(feet, time);
    }

    private static Vec3 camera() { return Effects.camera(); }

    private static void headItem(Solid s0, double time) {
        int type = Config.get("headType"), c = Config.color("headColor");
        Solid s = s0.scale(Config.get("headSize") / 100.0f);
        if (type == 0) { // корона
            s.box(0, 0.05, 0.25, 0.54, 0.10, 0.04, c, 1f);
            s.box(0, 0.05, -0.25, 0.54, 0.10, 0.04, c, 1f);
            s.box(0.25, 0.05, 0, 0.04, 0.10, 0.50, c, 1f);
            s.box(-0.25, 0.05, 0, 0.04, 0.10, 0.50, c, 1f);
            double[][] spikes = {{0.25, 0.25}, {-0.25, 0.25}, {0.25, -0.25}, {-0.25, -0.25}, {0, 0.25}, {0, -0.25}};
            for (double[] k : spikes) s.pyramid(k[0], 0.10, k[1], 0.08, 0.14, c, 1f);
            s.box(0, 0.06, 0.275, 0.06, 0.06, 0.02, 0xFF3355, 1f);
        } else if (type == 1) { // рожки
            for (int side = -1; side <= 1; side += 2) {
                Solid w = s.copy().move(side * 0.17, 0.0, 0.05);
                w.turnZ(side * -18.0f);
                w.box(0, 0.06, 0, 0.09, 0.12, 0.09, c, 1f);
                w.pyramid(0, 0.12, 0, 0.09, 0.16, c, 1f);
                
            }
        } else if (type == 2) { // кошачьи ушки
            for (int side = -1; side <= 1; side += 2) {
                s.pyramid(side * 0.15, 0.0, 0.05, 0.15, 0.17, c, 1f);
                s.pyramid(side * 0.15, 0.005, 0.07, 0.07, 0.10, 0xFFA0C0, 1f);
            }
        } else if (type == 3) { // ушки кролика
            double sway = Math.sin(time * 2.0) * 4.0;
            for (int side = -1; side <= 1; side += 2) {
                Solid w = s.copy().move(side * 0.1, 0.0, 0.0);
                w.turnZ(-((float) (side * (10.0 + sway))));
                w.box(0, 0.16, 0, 0.08, 0.32, 0.05, c, 1f);
                w.box(0, 0.16, 0.02, 0.04, 0.24, 0.02, 0xFFA0C0, 1f);
                
            }
        } else { // антенна с лампочкой
            s.box(0, 0.11, 0.05, 0.025, 0.22, 0.025, 0xBBBBBB, 1f);
            double glow = 0.5 + 0.5 * Math.sin(time * 5.0);
            s.box(0, 0.25, 0.05, 0.12, 0.12, 0.12, c, (float) (0.25 + 0.2 * glow));
            s.box(0, 0.25, 0.05, 0.07, 0.07, 0.07, c, 1f);
        }
    }

    private static void tail(Solid s0, float height, double time) {
        int type = Config.get("tailType"), c = Config.color("tailColor");
        float s = Config.get("tailSize") / 100.0f;
        double sway = Config.get("tailSway") * 3.0;
        int segments = type == 1 ? 6 : 8;
        double width = type == 1 ? 0.13 : 0.06, length = 0.11;
        Solid w = s0.move(0.0, height * 0.42, -0.17).scale(s);
        for (int i = 0; i < segments; i++) {
            w.turnY((float) (Math.sin(time * 3.0 - i * 0.6) * sway));
            w.turnX(type == 2 ? 9.0f : 13.0f);
            int color = (type == 1 && i >= segments - 2) ? 0xFFFFFF : c;
            w.box(0, 0, -length / 2, width, width, length * 1.1, color, 1f);
            w.move(0.0, 0.0, -length);
        }
        if (type == 2) { // острый кончик дьявола
            w.pyramid(0, 0, -0.0, 0.12, 0.1, 0xFF3344, 1f);
        }
        
    }

    private static void backItem(Solid s0, float height, double time) {
        int type = Config.get("backType"), c = Config.color("backColor");
        float s = Config.get("backSize") / 100.0f;
        Solid w = s0.move(0.0, height * 0.62, -0.2).scale(s);
        if (type == 0) { // рюкзак
            w.box(0, 0, -0.08, 0.34, 0.42, 0.16, c, 1f);
            w.box(0, -0.1, -0.17, 0.24, 0.16, 0.04, 0x00000000 | (c & 0x7F7F7F), 1f);
            w.box(0, 0.22, -0.08, 0.3, 0.05, 0.14, 0x4A3320, 1f);
        } else if (type == 1) { // реактивный ранец
            for (int side = -1; side <= 1; side += 2) {
                w.box(side * 0.1, 0, -0.1, 0.13, 0.42, 0.13, 0xA0A4AA, 1f);
                w.box(side * 0.1, 0.2, -0.1, 0.1, 0.06, 0.1, c, 1f);
                double flick = 0.16 + 0.07 * Math.sin(time * 30.0 + side);
                w.box(side * 0.1, -0.21 - flick / 2, -0.1, 0.09, flick, 0.09, 0xFFAA22, 0.85f);
                w.box(side * 0.1, -0.21 - flick / 3, -0.1, 0.05, flick * 0.7, 0.05, 0xFFF080, 0.95f);
            }
            w.box(0, 0.05, -0.1, 0.1, 0.06, 0.08, 0x707479, 1f);
        } else { // щит
            w.box(0, 0, -0.05, 0.42, 0.52, 0.05, c, 1f);
            w.box(0, 0, -0.08, 0.34, 0.44, 0.03, 0xE8E8E8, 1f);
            w.box(0, 0, -0.1, 0.1, 0.2, 0.03, c, 1f);
            w.box(0, 0, -0.1, 0.2, 0.1, 0.03, c, 1f);
        }
        
    }

    private static Vec3 around(Vec3 feet, double angle, double radius, double y) {
        return feet.add(Math.cos(angle) * radius, y, Math.sin(angle) * radius);
    }

    private static void circle(Vec3 feet, double r, double y, double width, int color) {
        for (int i = 0; i < 48; i++) {
            Effects.line(around(feet, Math.PI * 2 * i / 48, r, y), around(feet, Math.PI * 2 * (i + 1) / 48, r, y), width, color);
        }
    }

    private static void halo(Vec3 feet, float height, double time) {
        int style = Config.get("haloStyle"), color = Config.color("haloColor"), width = Config.get("haloWidth");
        double r = Config.get("haloSize") / 100.0;
        double y = height + 0.1 + Config.get("haloHeight") / 100.0 + Math.sin(time * 2.0) * 0.02;
        if (style == 2) { // мягкое свечение вокруг кольца
            for (int i = 0; i < 48; i++) {
                double a = Math.PI * 2 * i / 48, b = Math.PI * 2 * (i + 1) / 48;
                Effects.quad(around(feet, a, r * 0.82, y), around(feet, a, r * 1.18, y), around(feet, b, r * 1.18, y),
                        around(feet, b, r * 0.82, y), Effects.argb(color, 0.3));
            }
        }
        circle(feet, r, y, width, Effects.argb(color, 1));
        if (style == 1) circle(feet, r * 0.88, y + 0.07, width, Effects.argb(color, 0.7));
    }

    private static void orbs(Vec3 feet, float height, double time) {
        int count = Config.get("orbsCount"), color = Config.color("orbsColor");
        double radius = Config.get("orbsRadius") / 10.0, size = Config.get("orbsSize") * 0.012;
        double turn = time * Config.get("orbsSpeed") * 1.2;
        boolean spiral = Config.get("orbsMode") == 1;
        for (int i = 0; i < count; i++) {
            double y = height * 0.55 + (spiral ? Math.sin(turn * 1.5 + i) * 0.5 : 0.0);
            Vec3 at = around(feet, turn + i * Math.PI * 2 / count, radius, y);
            octahedron(at, size, Effects.argb(color, 0.9));
            octahedron(at, size * 1.9, Effects.argb(color, 0.25));
        }
    }

    private static void octahedron(Vec3 at, double s, int color) {
        Vec3[] ring = {at.add(s, 0, 0), at.add(0, 0, s), at.add(-s, 0, 0), at.add(0, 0, -s)};
        for (int half = -1; half <= 1; half += 2) {
            Vec3 tip = at.add(0, half * s * 1.4, 0);
            for (int i = 0; i < 4; i++) Effects.quad(tip, ring[i], ring[(i + 1) % 4], tip, color);
        }
    }

    private static void ring(Vec3 feet, double time) {
        int mode = Config.get("ringMode");
        int first = Config.color("ringColor"), second = Config.color("ringColor2");
        double r = Config.get("ringSize") / 10.0;
        int shift = (int) (time * Config.get("ringSpeed") * 6);
        int segments = 72;
        for (int i = 0; i < segments; i++) {
            if ((i + shift) % 6 >= 4) continue; // пунктир, который бежит по кругу
            int c = mode == 0 ? first : mode == 1 ? Config.lerp(first, second, Math.abs(i / (segments / 2.0) - 1.0))
                    : Config.hue((float) (i / (double) segments + time * 0.05));
            Effects.line(around(feet, Math.PI * 2 * i / segments, r, 0.03), around(feet, Math.PI * 2 * (i + 1) / segments, r, 0.03),
                    Config.get("ringWidth"), Effects.argb(c, 0.95));
        }
    }
}
