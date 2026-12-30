package com.lamsa;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.TerrainParticle;
import net.minecraft.world.level.block.state.BlockState;

public class LeafParticle extends TerrainParticle {
    public LeafParticle(ClientLevel level, double x, double y, double z, BlockState state) {
        super(level, x, y, z, 0, 0, 0, state);
        this.gravity = 0.06f;
        this.lifetime = 120;
        this.xd = 0;
        this.yd = 0;
        this.zd = 0;
    }

    @Override
    public void tick() {
        super.tick();
        this.xd = Math.sin(this.age * 0.12) * 0.025;
        this.zd = Math.cos(this.age * 0.09) * 0.02;
    }
}
