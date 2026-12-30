package com.lamsa.mixin;

import com.lamsa.Config;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.material.FogType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FogRenderer.class)
public class FogRendererMixin {
    @Unique
    private static float lamsa$density = 1.0f;

    @Inject(method = "setupFog", at = @At("TAIL"))
    private static void lamsa$fog(Camera camera, FogRenderer.FogMode mode, float far,
                                  boolean thick, float partialTick, CallbackInfo ci) {
        var level = Minecraft.getInstance().level;
        if (level == null || level.dimension() != Level.OVERWORLD) return;
        if (mode != FogRenderer.FogMode.FOG_TERRAIN || camera.getFluidInCamera() != FogType.NONE) return;

        var biome = level.getBiome(camera.getBlockPosition());
        float target = 1.0f;
        if (biome.is(Biomes.SWAMP) || biome.is(Biomes.MANGROVE_SWAMP)) target = Config.FOG_SWAMP;
        else if (biome.is(BiomeTags.IS_FOREST) || biome.is(BiomeTags.IS_TAIGA)) target = Config.FOG_FOREST;
        else if (biome.is(Biomes.DESERT)) target = Config.FOG_DESERT;

        lamsa$density += (target - lamsa$density) * 0.01f;
        if (lamsa$density > 0.99f) return;
        RenderSystem.setShaderFogStart(RenderSystem.getShaderFogStart() * lamsa$density * 0.5f);
        RenderSystem.setShaderFogEnd(RenderSystem.getShaderFogEnd() * lamsa$density);
    }
}
