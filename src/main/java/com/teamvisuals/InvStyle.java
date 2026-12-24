package com.teamvisuals;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;

/** Стеклянный вид инвентаря: общий код для обычного и творческого. */
public final class InvStyle {
    public static void draw(GuiGraphics g, AbstractContainerScreen<?> screen, int x, int y, int w, int h,
                            int leftPos, int topPos, boolean playerFrame) {
        int alpha = Config.get("invAlpha") * 255 / 100;
        int panel = (alpha << 24) | Config.color("invPanel");
        int edge = 0xFF000000 | Config.color("invAccent");
        Draw.round(g, x - 4, y - 4, w + 8, h + 8, 9, (edge & 0xFFFFFF) | 0x44000000);
        Draw.round(g, x - 3, y - 3, w + 6, h + 6, 8, panel);
        if (playerFrame) Draw.round(g, x + 26, y + 8, 49, 70, 6, 0x66000000);
        if (Config.on("invSlots")) {
            for (Slot slot : screen.getMenu().slots) {
                Draw.round(g, leftPos + slot.x - 1, topPos + slot.y - 1, 18, 18, 4, 0x80000000);
            }
        }
        g.fill(x + 8, y - 4, x + w - 8, y - 2, edge);
        g.fill(x + 8, y + h + 2, x + w - 8, y + h + 4, edge);
    }
}
