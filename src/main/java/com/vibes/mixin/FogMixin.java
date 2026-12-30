package com.vibes.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import com.vibes.Vibes;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.CameraSubmersionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BackgroundRenderer.class)
public class FogMixin {
    @Inject(method = "applyFog", at = @At("TAIL"))
    private static void vibes$fog(Camera camera, BackgroundRenderer.FogType type, float viewDistance,
                                  boolean thickFog, float tickDelta, CallbackInfo ci) {
        if (type != BackgroundRenderer.FogType.FOG_TERRAIN || thickFog || Vibes.fog > 0.99f
                || camera.getSubmersionType() != CameraSubmersionType.NONE) return;
        RenderSystem.setShaderFogStart(viewDistance * (Vibes.fog - 0.35f));
        RenderSystem.setShaderFogEnd(viewDistance * (0.5f + Vibes.fog * 0.5f));
    }
}
