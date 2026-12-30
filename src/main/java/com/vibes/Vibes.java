package com.vibes;

import com.vibes.mixin.GameRendererAccessor;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.BiomeTags;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.LightType;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeKeys;
import org.joml.Vector3f;

public class Vibes implements ClientModInitializer {
    private static final Identifier COLORS = new Identifier("vibes", "shaders/post/colors.json");
    public static float fog = 1.0f;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private void tick(MinecraftClient client) {
        ClientWorld world = client.world;
        if (world == null || client.player == null || client.isPaused()) return;

        if (Settings.COLORS) {
            GameRendererAccessor renderer = (GameRendererAccessor) client.gameRenderer;
            if (renderer.vibes$getPostProcessor() == null) renderer.vibes$load(COLORS);
        }

        BlockPos center = client.player.getBlockPos();
        RegistryEntry<Biome> biome = world.getBiome(center);
        boolean desert = biome.matchesKey(BiomeKeys.DESERT) || biome.isIn(BiomeTags.IS_BADLANDS);
        boolean swamp = biome.matchesKey(BiomeKeys.SWAMP) || biome.matchesKey(BiomeKeys.MANGROVE_SWAMP);
        boolean forest = biome.isIn(BiomeTags.IS_FOREST) || biome.isIn(BiomeTags.IS_JUNGLE)
                || biome.isIn(BiomeTags.IS_TAIGA);

        float target = 1.0f;
        if (world.isSkyVisible(center)) {
            if (swamp) target = Settings.FOG_SWAMP;
            else if (forest) target = Settings.FOG_FOREST;
            else if (desert) target = Settings.FOG_DESERT;
        }
        fog += (target - fog) * 0.02f;

        Random random = world.random;

        // أوراق الشجر
        for (int i = 0; i < Settings.LEAVES * 20; i++) {
            BlockPos pos = around(center, random, 16, 12);
            BlockState state = world.getBlockState(pos);
            if (state.isIn(BlockTags.LEAVES) && world.getBlockState(pos.down()).isAir() && random.nextInt(8) == 0) {
                world.addParticle(new BlockStateParticleEffect(ParticleTypes.FALLING_DUST, state),
                        pos.getX() + random.nextDouble(), pos.getY() - 0.05,
                        pos.getZ() + random.nextDouble(), 0, 0, 0);
            }
        }

        // اليراعات
        if (world.isNight() && !world.isRaining() && (forest || swamp)) {
            for (int i = 0; i < Settings.FIREFLIES; i++) {
                if (random.nextInt(3) != 0) continue;
                BlockPos pos = around(center, random, 14, 4);
                if (world.getBlockState(pos).isAir() && world.getLightLevel(LightType.SKY, pos) > 4) {
                    world.addParticle(ParticleTypes.WAX_ON,
                            pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                            random.nextGaussian() * 0.3, random.nextGaussian() * 0.2,
                            random.nextGaussian() * 0.3);
                }
            }
        }

        // الغبار
        if (desert) {
            DustParticleEffect dust = new DustParticleEffect(
                    new Vector3f(Settings.DUST_R, Settings.DUST_G, Settings.DUST_B), 0.8f);
            for (int i = 0; i < Settings.DUST; i++) {
                BlockPos pos = around(center, random, 16, 6);
                if (world.getBlockState(pos).isAir() && world.isSkyVisible(pos)) {
                    world.addParticle(dust, pos.getX() + random.nextDouble(),
                            pos.getY() + random.nextDouble(), pos.getZ() + random.nextDouble(), 0, 0, 0);
                }
            }
        }
    }

    private static BlockPos around(BlockPos c, Random r, int wide, int high) {
        return c.add(r.nextInt(wide * 2 + 1) - wide, r.nextInt(high * 2 + 1) - high / 2,
                r.nextInt(wide * 2 + 1) - wide);
    }
}
