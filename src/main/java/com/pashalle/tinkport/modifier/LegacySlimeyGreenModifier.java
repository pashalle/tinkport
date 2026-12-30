package com.pashalle.tinkport.modifier;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Slime;

/** Restores TCon 2's green Slimey trait, which spawned ordinary small slimes. */
public final class LegacySlimeyGreenModifier extends LegacySlimeyModifier {
    @Override
    protected Slime createSlime(ServerLevel level) {
        return new Slime(EntityType.SLIME, level);
    }
}
