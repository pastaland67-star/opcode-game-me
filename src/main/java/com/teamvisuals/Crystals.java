package com.teamvisuals;

import net.minecraft.client.Minecraft;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;

/** Ледяные кристаллы, которые торчат из земли вокруг игрока и тихо светятся. Только вид, мир не меняется. */
public final class Crystals {

    private static class Crystal {
        double x, y, z, tilt, spin, height;
        float phase;
    }

    private static final Map<Long, Crystal> cache = new HashMap<>();

    private static long hash(long a, long b) {
        long h = a * 341873128712L + b * 132897987541L + 0x9E3779B97F4A7C15L;
        h ^= h >>> 33; h *= 0xFF51AFD7ED558CCDL; h ^= h >>> 33;
        return h;
    }

    /** Один кристалл на клетку 4x4 блока: решает, есть ли он, по хэшу, поэтому расположение не меняется. */
    private static Crystal at(Minecraft mc, int cellX, int cellZ, double density) {
        long key = ((long) cellX << 32) ^ (cellZ & 0xFFFFFFFFL);
        if (cache.containsKey(key)) return cache.get(key);
        long h = hash(cellX, cellZ);
        Crystal c = null;
        if ((h & 0xFFFF) / 65535.0 < density) {
            int bx = cellX * 4 + (int) ((h >>> 16) & 3), bz = cellZ * 4 + (int) ((h >>> 20) & 3);
            if (mc.level.hasChunk(bx >> 4, bz >> 4)) {
                c = new Crystal();
                c.x = bx + 0.5; c.z = bz + 0.5;
                c.y = mc.level.getHeight(Heightmap.Types.WORLD_SURFACE, bx, bz);
                c.tilt = ((h >>> 24) & 255) / 255.0 * 50.0 - 25.0;
                c.spin = ((h >>> 32) & 255) / 255.0 * 360.0;
                c.height = 0.6 + ((h >>> 40) & 255) / 255.0 * 0.9;
                c.phase = ((h >>> 48) & 255) / 255f * 6.28f;
            } else {
                return null; // чанк ещё не загружен, попробуем позже
            }
        }
        cache.put(key, c);
        return c;
    }

    private static Object level;

    static void render(Minecraft mc, Vec3 camera) {
        if (!Config.on("crystals") || level != mc.level || cache.size() > 3000) {
            cache.clear();
            level = mc.level;
            if (!Config.on("crystals")) return;
        }
        int radius = Config.get("crystalRadius");
        double density = Config.get("crystalCount") / 40.0;
        float size = Config.get("crystalSize") / 10f;
        int color = Config.color("crystalColor");
        double time = (System.currentTimeMillis() % 1000000L) / 1000.0;
        double px = mc.player.getX(), pz = mc.player.getZ();

        for (int cx = (int) Math.floor((px - radius) / 4); cx <= (int) Math.floor((px + radius) / 4); cx++) {
            for (int cz = (int) Math.floor((pz - radius) / 4); cz <= (int) Math.floor((pz + radius) / 4); cz++) {
                Crystal c = at(mc, cx, cz, density);
                if (c == null || (c.x - px) * (c.x - px) + (c.z - pz) * (c.z - pz) > radius * radius) continue;
                double bob = Math.sin(time * 1.2 + c.phase) * 0.04;
                Solid s = new Solid(camera, new Vec3(c.x, c.y + 0.1 + bob, c.z)).turnY(c.spin + time * 8.0).turnX(c.tilt);
                float glow = 0.75f + 0.25f * (float) Math.sin(time * 2.0 + c.phase);
                shard(s, size * 0.18, c.height * size * 0.5, color, glow);
                shard(s.move(0.22 * size, 0, 0.1 * size).turnZ(25), size * 0.1, c.height * size * 0.3, color, glow);
            }
        }
    }

    /** Остриё-кристалл: пояс из 4 углов, вершина вверху, небольшая "юбка" снизу */
    private static void shard(Solid s, double w, double h, int rgb, float glow) {
        double[][] ring = {{-w, -w}, {w, -w}, {w, w}, {-w, w}};
        double lift = h * 0.55;
        double[] shade = {1.0, 0.75, 0.9, 0.6};
        Vec3 top = s.p(0, h, 0), bottom = s.p(0, -h * 0.25, 0);
        for (int i = 0; i < 4; i++) {
            double[] a = ring[i], b = ring[(i + 1) % 4];
            Vec3 p = s.p(a[0], lift, a[1]), q = s.p(b[0], lift, b[1]);
            int side = Solid.shade(rgb, shade[i], 0.38f * glow);
            Effects.quad(p, q, top, top, side, side, Effects.argb(0xFFFFFF, 0.55 * glow), Effects.argb(0xFFFFFF, 0.55 * glow));
            Effects.quad(p, q, bottom, bottom, Solid.shade(rgb, shade[i], 0.25f * glow));
            Effects.line(p, q, 1.6, Effects.argb(rgb, 0.9 * glow));
            Effects.line(p, top, 1.6, Effects.argb(0xFFFFFF, 0.8 * glow));
        }
    }
}
