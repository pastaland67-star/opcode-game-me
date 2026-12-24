package com.teamvisuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

/** Питомцы-компаньоны: ходят или летают рядом с игроком. Только внешний вид. */
public final class Pets {
    public static final String[] TYPES = {"Slime", "Ghost", "Robot", "Bunny", "Dragon", "Penguin"};

    private static double x, y, z, px, py, pz;
    private static double yaw, pyaw, walk, moving;
    private static boolean placed;

    static void tick(Minecraft mc) {
        LocalPlayer p = mc.player;
        if (p == null || mc.level == null || !Config.on("pets")) {
            placed = false;
            return;
        }
        double rad = Math.toRadians(p.yBodyRot);
        double fx = -Math.sin(rad), fz = Math.cos(rad);
        double rx = -Math.cos(rad), rz = -Math.sin(rad);
        double tx = p.getX() - fx * 1.0 + rx * 0.9;
        double tz = p.getZ() - fz * 1.0 + rz * 0.9;
        boolean flying = isFlyer();
        double ty = p.getY() + (flying ? 1.25 + Math.sin(mc.level.getGameTime() * 0.12) * 0.12 : 0.0);
        if (!placed || p.distanceToSqr(x, y, z) > 400.0) {
            x = px = tx; y = py = ty; z = pz = tz;
            yaw = pyaw = p.yBodyRot;
            placed = true;
            return;
        }
        px = x; py = y; pz = z; pyaw = yaw;
        double k = 0.08 + Config.get("petSpeed") * 0.03;
        double dx = tx - x, dz = tz - z;
        x += dx * k;
        z += dz * k;
        y += (ty - y) * (flying ? 0.12 : 0.3);
        double speed = Math.sqrt(dx * dx + dz * dz) * k;
        moving += (Math.min(1.0, speed * 6.0) - moving) * 0.3;
        walk += speed * 6.0 + 0.04;
        double want = p.yBodyRot;
        if (speed > 0.02) want = Math.toDegrees(Math.atan2(-dx, dz));
        double diff = ((want - yaw) % 360.0 + 540.0) % 360.0 - 180.0;
        yaw += diff * 0.2;
    }

    private static boolean isFlyer() {
        int t = Config.get("petType");
        return t == 1 || t == 4;
    }

    static void render(Vec3 camera, float pt) {
        if (!Config.on("pets") || !placed) return;
        Vec3 at = new Vec3(px + (x - px) * pt, py + (y - py) * pt, pz + (z - pz) * pt);
        double time = (System.currentTimeMillis() % 1000000L) / 1000.0;
        Solid s = new Solid(camera, at).turnY(-(pyaw + (yaw - pyaw) * pt)).scale(Config.get("petSize") / 100.0f);
        int c = Config.color("petColor");
        double hop = Math.abs(Math.sin(walk * 1.6)) * 0.12 * moving;
        switch (Config.get("petType")) {
            case 0 -> slime(s, c, time, hop);
            case 1 -> ghost(s, c, time);
            case 2 -> robot(s, c, time, hop);
            case 3 -> bunny(s, c, hop);
            case 4 -> dragon(s, c, time);
            default -> penguin(s, c, time, hop);
        }
    }

    private static void slime(Solid s, int c, double time, double hop) {
        double squish = 1.0 + Math.sin(time * 4.0) * 0.06;
        double h = 0.4 / squish;
        s.move(0.0, hop, 0.0);
        s.box(0, h / 2, 0, 0.42 * squish, h, 0.42 * squish, c & 0xBFBFBF, 0.9f);
        s.box(0, h / 2, 0, 0.26, h * 0.6, 0.26, c, 1f);
        s.box(-0.09, h * 0.62, 0.215, 0.07, 0.07, 0.02, 0x101010, 1f);
        s.box(0.09, h * 0.62, 0.215, 0.07, 0.07, 0.02, 0x101010, 1f);
        s.box(0, h * 0.4, 0.215, 0.06, 0.03, 0.02, 0x101010, 1f);
    }

    private static void ghost(Solid s, int c, double time) {
        double wave = Math.sin(time * 3.0) * 0.03;
        s.move(0.0, wave, 0.0);
        s.box(0, 0.32, 0, 0.34, 0.4, 0.28, c, 0.75f);
        for (int i = -1; i <= 1; i++) {
            double l = 0.1 + 0.05 * Math.sin(time * 5.0 + i * 2.0);
            s.box(i * 0.11, 0.1 - l / 2, 0, 0.1, l, 0.26, c, 0.75f);
        }
        s.box(-0.08, 0.38, 0.145, 0.07, 0.09, 0.02, 0x000000, 1f);
        s.box(0.08, 0.38, 0.145, 0.07, 0.09, 0.02, 0x000000, 1f);
        s.box(0, 0.27, 0.145, 0.06, 0.05, 0.02, 0x000000, 1f);
        double arm = Math.sin(time * 4.0) * 0.04;
        s.box(-0.2, 0.28 + arm, 0, 0.07, 0.16, 0.08, c, 0.75f);
        s.box(0.2, 0.28 - arm, 0, 0.07, 0.16, 0.08, c, 0.75f);
    }

    private static void robot(Solid s, int c, double time, double hop) {
        s.move(0.0, hop * 0.5, 0.0);
        double step = Math.sin(walk * 1.6) * 0.05 * moving;
        s.box(-0.07, 0.07, step, 0.08, 0.14, 0.1, 0x6B6F76, 1f);
        s.box(0.07, 0.07, -step, 0.08, 0.14, 0.1, 0x6B6F76, 1f);
        s.box(0, 0.26, 0, 0.26, 0.24, 0.18, 0xA9AEB6, 1f);
        s.box(0, 0.27, 0.095, 0.1, 0.1, 0.02, c, 1f);
        s.box(-0.17, 0.26, 0, 0.06, 0.2, 0.08, 0x6B6F76, 1f);
        s.box(0.17, 0.26, 0, 0.06, 0.2, 0.08, 0x6B6F76, 1f);
        s.box(0, 0.5, 0, 0.26, 0.2, 0.22, 0xC8CCD2, 1f);
        double blink = 0.5 + 0.5 * Math.sin(time * 4.0);
        s.box(-0.06, 0.52, 0.115, 0.07, 0.05, 0.02, c, 1f);
        s.box(0.06, 0.52, 0.115, 0.07, 0.05, 0.02, c, 1f);
        s.box(0, 0.64, 0, 0.02, 0.1, 0.02, 0x888888, 1f);
        s.box(0, 0.7, 0, 0.06, 0.06, 0.06, c, (float) (0.5 + 0.5 * blink));
    }

    private static void bunny(Solid s, int c, double hop) {
        s.move(0.0, hop * 1.5, 0.0);
        s.box(0, 0.15, 0, 0.22, 0.2, 0.3, c, 1f);
        s.box(0, 0.3, 0.14, 0.2, 0.18, 0.18, c, 1f);
        s.box(-0.045, 0.52, 0.13, 0.06, 0.26, 0.04, c, 1f);
        s.box(0.045, 0.52, 0.13, 0.06, 0.26, 0.04, c, 1f);
        s.box(-0.045, 0.52, 0.15, 0.03, 0.2, 0.01, 0xFFA0C0, 1f);
        s.box(0.045, 0.52, 0.15, 0.03, 0.2, 0.01, 0xFFA0C0, 1f);
        s.box(-0.05, 0.33, 0.235, 0.04, 0.04, 0.02, 0x101010, 1f);
        s.box(0.05, 0.33, 0.235, 0.04, 0.04, 0.02, 0x101010, 1f);
        s.box(0, 0.29, 0.235, 0.04, 0.03, 0.02, 0xFFA0C0, 1f);
        s.box(0, 0.17, -0.18, 0.1, 0.1, 0.08, 0xFFFFFF, 1f);
    }

    private static void dragon(Solid s, int c, double time) {
        double flap = Math.sin(time * 9.0) * 30.0;
        s.box(0, 0.3, 0, 0.2, 0.2, 0.36, c, 1f);
        s.box(0, 0.38, 0.24, 0.17, 0.16, 0.17, c, 1f);
        s.box(0, 0.35, 0.34, 0.1, 0.07, 0.07, c & 0xDFDFDF, 1f);
        s.box(-0.05, 0.42, 0.32, 0.035, 0.035, 0.02, 0xFFE040, 1f);
        s.box(0.05, 0.42, 0.32, 0.035, 0.035, 0.02, 0xFFE040, 1f);
        s.pyramid(-0.05, 0.46, 0.2, 0.05, 0.1, 0xEEEEEE, 1f);
        s.pyramid(0.05, 0.46, 0.2, 0.05, 0.1, 0xEEEEEE, 1f);
        for (int i = 0; i < 4; i++) {
            double w = 0.12 - i * 0.025;
            s.box(0, 0.28 - i * 0.03, -0.26 - i * 0.12, w, w, 0.13, c, 1f);
        }
        s.pyramid(0, 0.18, -0.74, 0.1, 0.12, 0xFF4040, 1f);
        for (int side = -1; side <= 1; side += 2) {
            Solid w = s.copy().move(side * 0.1, 0.38, -0.02);
            w.turnZ((float) (side * (20.0 + flap)));
            w.box(side * 0.17, 0.0, 0, 0.34, 0.02, 0.22, c & 0xCFCFCF, 0.9f);
            w.box(side * 0.32, 0.0, -0.03, 0.12, 0.02, 0.14, 0xFF6060, 0.9f);
            
        }
        s.box(-0.07, 0.1, 0.08, 0.06, 0.12, 0.07, c & 0xBFBFBF, 1f);
        s.box(0.07, 0.1, 0.08, 0.06, 0.12, 0.07, c & 0xBFBFBF, 1f);
    }

    private static void penguin(Solid s, int c, double time, double hop) {
        double waddle = Math.sin(walk * 1.6) * 8.0 * moving;
        s.move(0.0, hop * 0.6, 0.0);
        s.turnZ((float) waddle);
        s.box(0, 0.25, 0, 0.26, 0.36, 0.2, 0x1B1B22, 1f);
        s.box(0, 0.23, 0.052, 0.18, 0.28, 0.1, 0xFFFFFF, 1f);
        s.box(0, 0.5, 0, 0.22, 0.2, 0.2, 0x1B1B22, 1f);
        s.box(-0.05, 0.53, 0.105, 0.05, 0.05, 0.02, 0xFFFFFF, 1f);
        s.box(0.05, 0.53, 0.105, 0.05, 0.05, 0.02, 0xFFFFFF, 1f);
        s.box(-0.05, 0.53, 0.115, 0.025, 0.025, 0.02, 0x000000, 1f);
        s.box(0.05, 0.53, 0.115, 0.025, 0.025, 0.02, 0x000000, 1f);
        s.box(0, 0.47, 0.14, 0.08, 0.04, 0.08, c, 1f);
        double fl = Math.sin(time * 6.0) * 8.0;
        s.box(-0.16, 0.26, 0, 0.05, 0.22, 0.12, 0x1B1B22, 1f);
        s.box(0.16, 0.26, 0, 0.05, 0.22, 0.12, 0x1B1B22, 1f);
        s.box(-0.06, 0.03, 0.04, 0.1, 0.04, 0.14, c, 1f);
        s.box(0.06, 0.03, 0.04, 0.1, 0.04, 0.14, c, 1f);
    }
}
