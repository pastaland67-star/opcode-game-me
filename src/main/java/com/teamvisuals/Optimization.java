package com.teamvisuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;

/**
 * Optimization: меняет только обычные настройки графики ради FPS.
 * Свои значения игрока запоминаются и возвращаются при выключении (даже после перезапуска).
 */
public final class Optimization {
    public static final String[] MODES = {"Light", "Medium", "Max"};

    private static int lastSig = -1;
    private static int timer;

    public static void tick(Minecraft mc) {
        if (++timer < 10) return;
        timer = 0;
        Options o = mc.options;
        boolean saved = Config.on("origSaved");
        if (Config.on("optimize")) {
            int sig = Config.get("optMode") * 1000000 + Config.get("optDist") * 10000 + Config.get("optFps") * 100 + Config.get("optVsync");
            if (!saved) save(o);
            if (sig != lastSig) {
                restore(o);
                apply(o);
                lastSig = sig;
                o.save();
            }
        } else {
            if (saved) {
                restore(o);
                Config.set("origSaved", 0);
                Config.save();
                o.save();
            }
            lastSig = -1;
        }
    }

    private static void save(Options o) {
        Config.set("origAo", o.ambientOcclusion().get() ? 1 : 0);
        Config.set("origClouds", ((Enum<?>) o.cloudStatus().get()).ordinal());
        Config.set("origShadows", o.entityShadows().get() ? 1 : 0);
        Config.set("origParticles", ((Enum<?>) o.particles().get()).ordinal());
        Config.set("origDist", o.renderDistance().get());
        Config.set("origFps", o.framerateLimit().get());
        Config.set("origVsync", o.enableVsync().get() ? 1 : 0);
        Config.set("origBlend", o.biomeBlendRadius().get());
        Config.set("origLeaves", o.cutoutLeaves().get() ? 1 : 0);
        Config.set("origSaved", 1);
        Config.save();
    }

    @SuppressWarnings("unchecked")
    private static <E extends Enum<E>> void pick(OptionInstance<E> option, int index) {
        E[] all = option.get().getDeclaringClass().getEnumConstants();
        option.set(all[Math.max(0, Math.min(all.length - 1, index))]);
    }

    private static void restore(Options o) {
        o.ambientOcclusion().set(Config.on("origAo"));
        pick(o.cloudStatus(), Config.get("origClouds"));
        o.entityShadows().set(Config.on("origShadows"));
        pick(o.particles(), Config.get("origParticles"));
        o.renderDistance().set(Config.get("origDist"));
        o.framerateLimit().set(Config.get("origFps"));
        o.enableVsync().set(Config.on("origVsync"));
        o.biomeBlendRadius().set(Config.get("origBlend"));
        o.cutoutLeaves().set(Config.on("origLeaves"));
    }

    private static void apply(Options o) {
        int mode = Config.get("optMode");
        if (Config.on("optFps")) o.framerateLimit().set(260);
        if (Config.on("optVsync")) o.enableVsync().set(false);
        o.entityShadows().set(false);
        if (mode >= 1) {
            o.ambientOcclusion().set(false);
            pick(o.cloudStatus(), 1);
            pick(o.particles(), 1);
            o.biomeBlendRadius().set(0);
            o.cutoutLeaves().set(false);
            o.renderDistance().set(Math.min(o.renderDistance().get(), Config.get("optDist")));
        }
        if (mode >= 2) {
            pick(o.cloudStatus(), 0);
            pick(o.particles(), 2);
            o.renderDistance().set(Math.min(o.renderDistance().get(), Math.max(4, Config.get("optDist") - 2)));
        }
    }
}
