package com.teamvisuals.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.teamvisuals.Config;
import com.teamvisuals.InvStyle;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** Инвентарь в стиле "стекло": скруглённая панель, тёмные скруглённые слоты, рамка для персонажа. */
@Mixin(InventoryScreen.class)
public abstract class InvMixin {
    @Shadow protected int leftPos;
    @Shadow protected int topPos;

    @WrapOperation(method = "renderBg", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;blit(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIII)V"))
    private void tv$bg(GuiGraphics g, RenderPipeline pipeline, Identifier texture, int x, int y, float u, float v,
                       int w, int h, int tw, int th, Operation<Void> original) {
        if (!Config.on("invColor")) {
            original.call(g, pipeline, texture, x, y, u, v, w, h, tw, th);
            return;
        }
        InvStyle.draw(g, (AbstractContainerScreen<?>) (Object) this, x, y, w, h, leftPos, topPos, true);
    }
}
