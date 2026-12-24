package com.teamvisuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Слова песни в игре. Файл со словами лежит в teamvisuals_music рядом с песней и называется так же:
 * song.ogg -> song.lrc (со временем [мм:сс.хх]) или song.txt (просто строки на всю песню).
 */
public final class Lyrics {
    public static final String[] ANIMS = {"Fade", "Slide Up", "Typewriter", "Bounce", "Zoom", "Wave", "Karaoke", "Pulse"};

    private static final Pattern TIME = Pattern.compile("\\[(\\d+):(\\d+(?:[.:]\\d+)?)]");

    private record Line(double time, String text) { }

    private static String loadedFor = "";
    private static double loadedLength;
    private static final List<Line> LINES = new ArrayList<>();
    private static int lastIndex = -1;
    private static long changedAt;

    private static void load(String base) {
        loadedFor = base;
        loadedLength = Music.duration();
        LINES.clear();
        lastIndex = -1;
        if (base.isEmpty()) return;
        File lrc = new File(Music.folder(), base + ".lrc"), txt = new File(Music.folder(), base + ".txt");
        try {
            if (lrc.exists()) {
                for (String line : Files.readAllLines(lrc.toPath(), StandardCharsets.UTF_8)) {
                    Matcher m = TIME.matcher(line);
                    List<Double> stamps = new ArrayList<>();
                    int end = 0;
                    while (m.find()) {
                        stamps.add(Integer.parseInt(m.group(1)) * 60.0 + Double.parseDouble(m.group(2).replace(':', '.')));
                        end = m.end();
                    }
                    String text = line.substring(end).trim();
                    if (!text.isEmpty()) for (double t : stamps) LINES.add(new Line(t, text));
                }
                LINES.sort((a, b) -> Double.compare(a.time, b.time));
            } else if (txt.exists()) {
                List<String> all = new ArrayList<>(Files.readAllLines(txt.toPath(), StandardCharsets.UTF_8));
                all.removeIf(s -> s.trim().isEmpty());
                double length = Math.max(1.0, loadedLength);
                for (int i = 0; i < all.size(); i++) LINES.add(new Line(length * i / all.size(), all.get(i).trim()));
            }
        } catch (Exception e) {
            System.out.println("[TeamVisuals] lyrics error: " + e);
        }
    }

    public static void render(GuiGraphics g) {
        boolean editing = Hud.editing();
        if (!Music.playing() && !editing) return;
        String base = Music.currentBase();
        String key = base == null ? "" : base;
        if (!key.equals(loadedFor) || loadedLength != Music.duration()) load(key);

        int index = -1;
        double now = Music.seconds();
        for (int i = 0; i < LINES.size() && LINES.get(i).time <= now; i++) index = i;
        if (index != lastIndex) {
            lastIndex = index;
            changedAt = System.currentTimeMillis();
        }
        String current = index >= 0 ? LINES.get(index).text : (editing ? "Слова песни появятся здесь" : "");
        if (current.isEmpty()) return;

        Font font = Minecraft.getInstance().font;
        float size = Config.get("lyricSize") / 10f;
        int visible = Config.get("lyricLines");
        int boxW = Math.max(160, (int) (font.width(current) * size) + 24);
        int lineH = (int) (10 * size) + 4;
        int boxH = lineH * (visible > 1 ? 2 : 1) + 8;
        int[] pos = Hud.place(g, "lyrics", g.guiWidth() / 2 - boxW / 2, g.guiHeight() - 90 - boxH, boxW, boxH);
        Draw.panel(g, pos[0], pos[1], boxW, boxH);

        float age = (System.currentTimeMillis() - changedAt) / 1000f;
        line(g, font, current, pos[0] + boxW / 2f, pos[1] + 5, size, age, index, now, Config.get("lyricAnim"));
        if (visible > 1 && index + 1 < LINES.size()) {
            g.pose().pushMatrix();
            g.pose().translate(pos[0] + boxW / 2f, pos[1] + 5 + lineH);
            g.pose().scale(size * 0.8f, size * 0.8f);
            String next = LINES.get(index + 1).text;
            Draw.text(g, next, -font.width(next) / 2, 0, 0xFF888888);
            g.pose().popMatrix();
        }
        Hud.end(g);
    }

    private static void line(GuiGraphics g, Font font, String text, float cx, float y, float size, float age, int index, double now, int anim) {
        float in = Math.min(1f, age / 0.35f);
        int color = Config.color("lyricColor");
        int width = font.width(text);
        g.pose().pushMatrix();
        g.pose().translate(cx, y);
        if (anim == 1) g.pose().translate(0, (1f - in) * 10f);
        if (anim == 3) g.pose().translate(0, -(float) Math.abs(Math.sin(in * Math.PI * 2.5)) * 6f * (1f - in));
        float scale = size;
        if (anim == 4) scale = size * (0.4f + 0.6f * in);
        if (anim == 7) scale = size * (1f + 0.06f * (float) Math.sin(age * 6.0));
        g.pose().scale(scale, scale);
        int alpha = anim == 0 || anim == 1 || anim == 4 ? Math.max(8, (int) (255 * in)) : 255;

        if (anim == 2) {
            Draw.text(g, text.substring(0, Math.max(0, Math.min(text.length(), (int) (age * 28f)))), -width / 2, 0, 0xFF000000 | color);
        } else if (anim == 5 || anim == 6) {
            double start = index >= 0 ? LINES.get(index).time : now;
            double end = index + 1 < LINES.size() ? LINES.get(index + 1).time : start + 4.0;
            int done = (int) (text.length() * Math.max(0, Math.min(1, (now - start) / Math.max(0.5, end - start))));
            int x = -width / 2;
            for (int i = 0; i < text.length(); i++) {
                String letter = String.valueOf(text.charAt(i));
                float dy = anim == 5 ? (float) Math.sin(System.currentTimeMillis() / 220.0 + i * 0.5) * 2f : 0;
                int c = anim == 5 ? color : (i < done ? Config.color("accentColor") : 0x909090);
                g.pose().pushMatrix();
                g.pose().translate(0, dy);
                Draw.text(g, letter, x, 0, 0xFF000000 | c);
                g.pose().popMatrix();
                x += font.width(letter);
            }
        } else {
            Draw.text(g, text, -width / 2, 0, (alpha << 24) | color);
        }
        g.pose().popMatrix();
    }
}
