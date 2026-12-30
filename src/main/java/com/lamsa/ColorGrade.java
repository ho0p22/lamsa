package com.lamsa;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.resources.ResourceLocation;

public final class ColorGrade {
    private static PostChain chain;
    private static boolean failed;
    private static int width, height;

    public static void reset() {
        if (chain != null) chain.close();
        chain = null;
        failed = false;
    }

    public static void render(float partialTick) {
        if (failed) return;
        Minecraft mc = Minecraft.getInstance();
        int w = mc.getWindow().getWidth();
        int h = mc.getWindow().getHeight();
        try {
            if (chain == null) {
                chain = new PostChain(mc.getTextureManager(), mc.getResourceManager(),
                    mc.getMainRenderTarget(),
                    new ResourceLocation("shaders/post/lamsa_color.json"));
                width = 0;
            }
            if (w != width || h != height) {
                chain.resize(w, h);
                width = w;
                height = h;
            }
            RenderSystem.disableBlend();
            RenderSystem.disableDepthTest();
            RenderSystem.resetTextureMatrix();
            chain.process(partialTick);
        } catch (Exception e) {
            failed = true;
            System.err.println("[Lamsa] color shader failed: " + e);
        }
        mc.getMainRenderTarget().bindWrite(false);
    }
}
