package com.teamvisuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

public final class Draw {
    public static final Identifier LOGO = id("textures/gui/logo.png");

    public static Identifier id(String path) { return Identifier.fromNamespaceAndPath("teamvisuals", path); }

    /** Закруглённый прямоугольник, color 0xAARRGGBB */
    public static void round(GuiGraphics g, int x, int y, int w, int h, int radius, int color) {
        if (w <= 0 || h <= 0) return;
        int r = Math.min(radius, Math.min(w, h) / 2);
        g.fill(x, y + r, x + w, y + h - r, color);
        for (int i = 0; i < r; i++) {
            double d = r - i - 0.5;
            int inset = r - (int) Math.round(Math.sqrt(r * r - d * d));
            g.fill(x + inset, y + i, x + w - inset, y + i + 1, color);
            g.fill(x + inset, y + h - i - 1, x + w - inset, y + h - i, color);
        }
    }

    private static int mix(int a, int b, float t) {
        int result = 0;
        for (int s = 0; s <= 24; s += 8) {
            int x = (a >>> s) & 0xFF, y = (b >>> s) & 0xFF;
            result |= (int) (x + (y - x) * t) << s;
        }
        return result;
    }

    private static int inset(int i, int h, int r) {
        int edge = Math.min(i, h - 1 - i);
        if (edge >= r) return 0;
        double d = r - edge - 0.5;
        return r - (int) Math.round(Math.sqrt(r * r - d * d));
    }

    /** Закруглённый прямоугольник с вертикальным градиентом, цвета 0xAARRGGBB */
    public static void roundGradient(GuiGraphics g, int x, int y, int w, int h, int radius, int top, int bottom) {
        if (w <= 0 || h <= 0) return;
        int r = Math.min(radius, Math.min(w, h) / 2);
        for (int i = 0; i < h; i++) {
            int in = inset(i, h, r);
            g.fill(x + in, y + i, x + w - in, y + i + 1, mix(top, bottom, i / (float) Math.max(1, h - 1)));
        }
    }

    /** Liquid glass: прозрачная подложка с градиентом, бликом сверху и кромкой */
    public static void glass(GuiGraphics g, int x, int y, int w, int h, int radius, int tint, int alpha, boolean border) {
        int top = (Math.min(255, alpha + 18) << 24) | (mix(tint, 0xFFFFFF, 0.14f) & 0xFFFFFF);
        int bottom = (Math.max(0, alpha - 18) << 24) | (tint & 0xFFFFFF);
        roundGradient(g, x, y, w, h, radius, top, bottom);
        roundGradient(g, x + 2, y + 1, w - 4, Math.min(h * 45 / 100, 30), Math.max(1, radius - 2), 0x30FFFFFF, 0x00FFFFFF);
        if (!border) return;
        int r = Math.min(radius, Math.min(w, h) / 2);
        for (int i = 0; i < h; i++) { // кромка ярче в левом верхнем и правом нижнем углу
            int in = inset(i, h, r);
            int step = i == 0 || i == h - 1 ? w - in * 2 : 1;
            float v = i / (float) h;
            if (i == 0 || i == h - 1) {
                for (int sx = in; sx < w - in; sx += 4) {
                    float t = (sx / (float) w + v) / 2f;
                    g.fill(x + sx, y + i, x + Math.min(w - in, sx + 4), y + i + 1, edge(t));
                }
            } else {
                g.fill(x + in, y + i, x + in + step, y + i + 1, edge(v / 2f));
                g.fill(x + w - in - 1, y + i, x + w - in, y + i + 1, edge((1 + v) / 2f));
            }
        }
    }

    private static int edge(float t) {
        float k = (float) Math.pow(Math.abs(t - 0.5f) * 2f, 1.6);
        return ((int) ((0.10f + 0.9f * k) * 150) << 24) | 0xFFFFFF;
    }

    /** Движущийся блик по стеклу */
    public static void sheen(GuiGraphics g, int x, int y, int w, int h) {
        double phase = (System.currentTimeMillis() % 7000L) / 7000.0;
        int band = w * 30 / 100, slant = h / 2;
        int px = (int) (x - band - slant + (w + band * 2 + slant) * phase);
        g.enableScissor(x + 2, y + 2, x + w - 2, y + h - 2);
        for (int row = 0; row < h; row += 3) {
            int sx = px + slant * (h - row) / h;
            for (int k = 0; k < 4; k++) {
                int inset = band * k / 9;
                g.fill(sx + inset, y + row, sx + band - inset, y + row + 3, 0x05FFFFFF);
            }
        }
        g.disableScissor();
    }

    /** Фон HUD: общий цвет, прозрачность и стекло */
    public static void panel(GuiGraphics g, int x, int y, int w, int h) {
        int alpha = (Config.get("hudAlpha") * 255 / 100) << 24;
        if (Config.on("hudGlass")) glass(g, x, y, w, h, 6, Config.color("hudColor"), alpha >>> 24, Config.on("lgBorder"));
        else round(g, x, y, w, h, 6, alpha | Config.color("hudColor"));
    }

    public static void text(GuiGraphics g, String s, int x, int y, int color) {
        g.drawString(Minecraft.getInstance().font, s, x, y, color, true);
    }

    public static void center(GuiGraphics g, String s, int x, int y, int color) {
        text(g, s, x - Minecraft.getInstance().font.width(s) / 2, y, color);
    }

    /** Надпись, где каждая буква своего оттенка */
    public static void gradient(GuiGraphics g, String s, int x, int y, double shift) {
        for (int i = 0; i < s.length(); i++) {
            String letter = "§l" + s.charAt(i);
            text(g, letter, x, y, Config.wave("accentColor", i * 0.3 + shift));
            x += Minecraft.getInstance().font.width(letter);
        }
    }

    public static void image(GuiGraphics g, Identifier texture, int x, int y, int w, int h) {
        g.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, 0, 0, w, h, w, h);
    }
}
