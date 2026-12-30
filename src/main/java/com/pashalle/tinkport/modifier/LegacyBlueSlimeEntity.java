package com.pashalle.tinkport.modifier;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.level.Level;
import slimeknights.tconstruct.world.TinkerWorld;

/** Small TCon 2-style blue slime; uses TCon 3's sky-slime particles and item. */
public final class LegacyBlueSlimeEntity extends Slime {
    public LegacyBlueSlimeEntity(EntityType<? extends LegacyBlueSlimeEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected ParticleOptions getParticleType() {
        return TinkerWorld.skySlimeParticle.get();
    }
}
