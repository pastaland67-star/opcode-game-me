package com.teamvisuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/** Частицы в небе над игроком: звёзды, снег, светлячки, метеоры, конфетти, искры, пузыри. Только визуал. */
public final class SkyParticles {
    public static final String[] TYPES = {"Stars", "Snow", "Fireflies", "Meteors", "Confetti", "Embers", "Bubbles", "Mix"};
    private static final int[] CONFETTI = {0xFF4466, 0xFFCC22, 0x44DD77, 0x33AAFF, 0xCC66FF, 0xFF8833};
    private static final int[] TYPE_MIX = {0xFFF2B0, 0xFFFFFF, 0xC8FF50, 0xB0E0FF, 0xFFFFFF, 0xFF8A2A, 0x9FE8FF};

    private static class P {
        double x, y, z, vx, vy, vz, spin;
        int age, life, type, color;
        float size;
    }

    private static final List<P> LIST = new ArrayList<>();
    private static final Random RND = new Random();

    static void tick(Minecraft mc) {
        LocalPlayer p = mc.player;
        if (p == null || mc.level == null || !Config.on("skyParts")) {
            LIST.clear();
            return;
        }
        Iterator<P> it = LIST.iterator();
        while (it.hasNext()) {
            P q = it.next();
            q.age++;
            q.x += q.vx;
            q.y += q.vy;
            q.z += q.vz;
            if (q.type == 1 || q.type == 4) { // снег и конфетти покачиваются
                q.x += Math.sin((q.age + q.spin * 50.0) * 0.1) * 0.012;
                q.z += Math.cos((q.age + q.spin * 50.0) * 0.08) * 0.012;
            } else if (q.type == 2) { // светлячки блуждают
                q.vx += (RND.nextDouble() - 0.5) * 0.01;
                q.vy += (RND.nextDouble() - 0.5) * 0.01;
                q.vz += (RND.nextDouble() - 0.5) * 0.01;
                q.vx *= 0.96; q.vy *= 0.96; q.vz *= 0.96;
            }
            if (q.age >= q.life || p.distanceToSqr(q.x, q.y, q.z) > 90.0 * 90.0) it.remove();
        }

        int density = Config.get("partCount");
        int limit = density * 12;
        double perTick = density / 6.0;
        int spawn = (int) perTick + (RND.nextDouble() < perTick - (int) perTick ? 1 : 0);
        for (int i = 0; i < spawn && LIST.size() < limit; i++) LIST.add(make(p));
    }

    private static P make(LocalPlayer p) {
        P q = new P();
        int sel = Config.get("partType");
        q.type = sel >= 7 ? RND.nextInt(7) : sel;
        double ang = RND.nextDouble() * Math.PI * 2.0;
        double r = 4.0 + RND.nextDouble() * 36.0;
        double h = Config.get("partHeight");
        q.x = p.getX() + Math.cos(ang) * r;
        q.z = p.getZ() + Math.sin(ang) * r;
        q.y = p.getY() + 4.0 + RND.nextDouble() * h;
        q.spin = RND.nextDouble();
        double sp = Config.get("partSpeed") / 3.0;
        float base = Config.get("partSize") / 10.0f;
        int c = Config.color("partColor");
        q.color = c;
        switch (q.type) {
            case 0: q.life = 60 + RND.nextInt(80); q.size = 0.22f * base; break;
            case 1: q.life = 160 + RND.nextInt(80); q.size = 0.09f * base; q.vy = -0.04 * sp; q.y += h * 0.5; q.color = 0xFFFFFF; break;
            case 2: q.life = 100 + RND.nextInt(80); q.size = 0.1f * base; break;
            case 3:
                q.life = 22 + RND.nextInt(10); q.size = 0.3f * base;
                q.vx = (RND.nextDouble() - 0.5) * 1.2 * sp; q.vz = (RND.nextDouble() - 0.5) * 1.2 * sp; q.vy = -0.6 * sp;
                q.y += h * 0.8;
                break;
            case 4: q.life = 140 + RND.nextInt(60); q.size = 0.12f * base; q.vy = -0.03 * sp; q.color = CONFETTI[RND.nextInt(CONFETTI.length)]; break;
            case 5: q.life = 90 + RND.nextInt(60); q.size = 0.08f * base; q.vy = 0.03 * sp; q.vx = (RND.nextDouble() - 0.5) * 0.02; q.y = p.getY() + RND.nextDouble() * 6.0; break;
            default: q.life = 140 + RND.nextInt(80); q.size = 0.16f * base; q.vy = 0.02 * sp; q.y = p.getY() + RND.nextDouble() * 6.0; break;
        }
        if (Config.get("partType") >= 7 && q.type != 4) q.color = TYPE_MIX[q.type];
        return q;
    }

    private static float fade(P q, float pt) {
        float age = q.age + pt;
        float in = Math.min(1.0f, age / 10.0f);
        float out = Math.min(1.0f, (q.life - age) / 15.0f);
        return Math.max(0.0f, Math.min(in, out));
    }

    static void render(Vec3 camera, float pt) {
        if (!Config.on("skyParts")) return;
        for (P q : LIST) {
            Vec3 at = new Vec3(q.x + q.vx * pt, q.y + q.vy * pt, q.z + q.vz * pt);
            float a = fade(q, pt);
            if (q.type == 3) { // метеор: линия с хвостом
                Effects.line(at, at.subtract(q.vx * 5.0, q.vy * 5.0, q.vz * 5.0), 2, Effects.argb(q.color, a), Effects.argb(q.color, 0));
                shape(at, 0, q.size, 0, q.color, a);
                continue;
            }
            if (q.type == 0) a *= 0.55f + 0.45f * (float) Math.sin((q.age + pt) * 0.25 + q.spin * 6.0);
            if (q.type == 2) a *= 0.4f + 0.6f * (float) Math.abs(Math.sin((q.age + pt) * 0.12 + q.spin * 6.0));
            int kind = q.type == 0 ? 1 : (q.type == 6 ? 3 : (q.type == 4 ? 2 : 0));
            shape(at, kind, q.size, (q.age + pt) * (q.type == 4 ? 12.0 : 0.0) + q.spin * 360.0, q.color, a);
        }
    }

    private static Vec3 point(Vec3 at, Vec3[] axes, double angle, double radius) {
        return at.add(axes[0].scale(Math.cos(angle) * radius)).add(axes[1].scale(Math.sin(angle) * radius));
    }

    /** kind: 0 точка-ромб, 1 звезда, 2 прямоугольник (вращается), 3 кружок-пузырь */
    private static void shape(Vec3 at, int kind, float s, double rot, int rgb, float a) {
        Vec3[] ax = Effects.axes(at);
        int full = Effects.argb(rgb, a), none = Effects.argb(rgb, 0);
        if (kind == 1) {
            for (int i = 0; i < 8; i++) {
                Vec3 p = point(at, ax, i * Math.PI / 4, i % 2 == 0 ? s * 1.6 : s * 0.35);
                Vec3 q = point(at, ax, (i + 1) * Math.PI / 4, i % 2 == 0 ? s * 0.35 : s * 1.6);
                Effects.quad(at, p, q, at, full, none, none, full);
            }
            return;
        }
        if (kind == 2) {
            double turn = Math.toRadians(rot), half = Math.atan(0.6), r = s * Math.sqrt(1.36);
            Effects.quad(point(at, ax, turn + Math.PI + half, r), point(at, ax, turn - half, r),
                    point(at, ax, turn + half, r), point(at, ax, turn + Math.PI - half, r), full);
            return;
        }
        int n = kind == 3 ? 14 : 6;
        double r = kind == 3 ? s * 1.4 : s * 1.3;
        int center = kind == 3 ? Effects.argb(rgb, a * 0.15f) : full;
        int rim = kind == 3 ? Effects.argb(rgb, a * 0.7f) : none;
        for (int i = 0; i < n; i++) {
            Vec3 p = point(at, ax, i * Math.PI * 2 / n, r), q = point(at, ax, (i + 1) * Math.PI * 2 / n, r);
            Effects.quad(at, p, q, at, center, rim, rim, center);
        }
    }
}
