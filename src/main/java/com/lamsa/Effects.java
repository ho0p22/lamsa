package com.lamsa;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import org.joml.Vector3f;

public final class Effects {
    private static final DustParticleOptions SAND =
        new DustParticleOptions(new Vector3f(0.85f, 0.72f, 0.48f), 0.8f);

    public static void tick(Minecraft mc) {
        ClientLevel level = mc.level;
        if (level == null || mc.player == null || mc.isPaused()) return;
        if (level.dimension() != Level.OVERWORLD) return;
        RandomSource random = level.random;
        BlockPos center = mc.player.blockPosition();

        // أوراق الشجر
        for (int i = 0; i < Config.LEAVES * 8; i++) {
            BlockPos pos = center.offset(random.nextInt(33) - 16,
                random.nextInt(17) - 4, random.nextInt(33) - 16);
            BlockState state = level.getBlockState(pos);
            if (!state.is(BlockTags.LEAVES) || !level.getBlockState(pos.below()).isAir()) continue;
            if (random.nextInt(8) != 0) continue;
            mc.particleEngine.add(new LeafParticle(level,
                pos.getX() + random.nextDouble(), pos.getY() - 0.1,
                pos.getZ() + random.nextDouble(), state));
        }

        long time = level.getDayTime() % 24000;
        boolean night = time > 13000 && time < 23000;

        // اليراعات
        if (night && !level.isRaining()) {
            for (int i = 0; i < Config.FIREFLIES; i++) {
                BlockPos pos = surface(level, center, random);
                if (!isGreen(level, pos) || random.nextInt(3) != 0) continue;
                Particle p = mc.particleEngine.createParticle(ParticleTypes.END_ROD,
                    pos.getX() + 0.5, pos.getY() + 0.5 + random.nextDouble() * 2, pos.getZ() + 0.5,
                    (random.nextDouble() - 0.5) * 0.04, 0.02,
                    (random.nextDouble() - 0.5) * 0.04);
                if (p != null) {
                    p.setColor(0.75f, 1.0f, 0.3f);
                    p.scale(0.45f);
                }
            }
        }

        // الغبار
        for (int i = 0; i < Config.DUST; i++) {
            BlockPos pos = surface(level, center, random);
            if (!isDesert(level, pos)) continue;
            Particle p = mc.particleEngine.createParticle(SAND,
                pos.getX() + random.nextDouble(), pos.getY() + random.nextDouble() * 1.5,
                pos.getZ() + random.nextDouble(), 0, 0, 0);
            if (p != null) {
                p.setParticleSpeed(0.15, 0.005, 0.04);
                p.setLifetime(40);
            }
        }
    }

    private static BlockPos surface(ClientLevel level, BlockPos center, RandomSource random) {
        return level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING,
            center.offset(random.nextInt(33) - 16, 0, random.nextInt(33) - 16));
    }

    private static boolean isGreen(ClientLevel level, BlockPos pos) {
        var biome = level.getBiome(pos);
        return biome.is(BiomeTags.IS_FOREST) || biome.is(BiomeTags.IS_JUNGLE)
            || biome.is(Biomes.SWAMP) || biome.is(Biomes.PLAINS);
    }

    private static boolean isDesert(ClientLevel level, BlockPos pos) {
        var biome = level.getBiome(pos);
        return biome.is(Biomes.DESERT) || biome.is(BiomeTags.IS_BADLANDS);
    }
}
