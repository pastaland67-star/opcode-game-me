package com.teamvisuals;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;

/** Своё главное меню. */
public class TitleMenu extends Screen {
    // ширина и высота картинок: фон не растягивается, а обрезается по краям
    private static final int[][] SIZES = {{1024, 576}, {1024, 576}, {735, 736}, {736, 736}, {736, 414}};

    public TitleMenu() { super(Component.literal("Team Visuals")); }

    private void button(String text, int x, int y, int w, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(text), b -> action.run()).bounds(x, y, w, 20).build());
    }

    @Override
    protected void init() {
        int x = width / 2 - 100, y = height / 2 - 30;
        button("Singleplayer", x, y, 200, () -> minecraft.setScreen(new SelectWorldScreen(this)));
        button("Multiplayer", x, y + 24, 200, () -> minecraft.setScreen(new JoinMultiplayerScreen(this)));
        button("Options...", x, y + 48, 98, () -> minecraft.setScreen(new OptionsScreen(this, minecraft.options)));
        button("Quit Game", x + 102, y + 48, 98, () -> minecraft.stop());
        button("<", x - 24, y + 48, 20, () -> background(SIZES.length - 1));
        button(">", x + 204, y + 48, 20, () -> background(1));
        button("Alt Manager", width - 105, 5, 100, () -> minecraft.setScreen(new AltScreen(this)));
    }

    private void background(int step) {
        Config.set("background", Math.floorMod(Config.get("background") + step, SIZES.length));
        Config.save();
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        int i = Math.floorMod(Config.get("background"), SIZES.length);
        int tw = SIZES[i][0], th = SIZES[i][1];
        float screen = width / (float) height;
        int cw = tw, ch = th;
        if (tw / (float) th > screen) cw = (int) (th * screen);
        else ch = (int) (tw / screen);
        g.blit(RenderPipelines.GUI_TEXTURED, Draw.id("textures/gui/bg" + (i + 1) + ".png"), 0, 0,
                (tw - cw) / 2f, (th - ch) / 2f, width, height, cw, ch, tw, th);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        String title = "TEAMVISUALS";
        float scale = Math.min(4f, (width - 40f) / font.width("§l" + title));
        int titleY = Math.max(24, height / 2 - 88);
        g.pose().pushMatrix();
        g.pose().translate(width / 2f - font.width("§l" + title) * scale / 2f, titleY);
        g.pose().scale(scale, scale);
        Draw.gradient(g, title, 0, 0, 0);
        g.pose().popMatrix();
        String update = "NEW UPD BY KRIFER";
        Draw.gradient(g, update, width / 2 - font.width("§l" + update) / 2, titleY + (int) (8 * scale) + 8, 1.5);
        Draw.text(g, "Team Visuals 5.0", 4, height - 12, 0xFFFFFFFF);
        String welcome = "Welcome " + minecraft.getUser().getName();
        Draw.text(g, welcome, width - font.width(welcome) - 4, height - 12, 0xFFFFFFFF);
    }

    @Override
    public boolean shouldCloseOnEsc() { return false; }
}
