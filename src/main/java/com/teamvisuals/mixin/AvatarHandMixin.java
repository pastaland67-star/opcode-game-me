package com.teamvisuals.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.teamvisuals.HandGlow;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Hand Glow: свечение поверх руки от первого лица. */
@Mixin(AvatarRenderer.class)
public class AvatarHandMixin {
    @Inject(method = "renderHand", at = @At("TAIL"))
    private void tv$glow(PoseStack pose, SubmitNodeCollector collector, int light, Identifier skin, ModelPart arm,
                         boolean sleeve, CallbackInfo ci) {
        HandGlow.draw(pose, collector, arm);
    }
}
