package com.pashalle.tinkport.modifier;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.monster.Slime;
import com.pashalle.tinkport.TinkPortEntities;

/** Restores TCon 2's blue Slimey trait using an addon blue-slime entity. */
public final class LegacySlimeyBlueModifier extends LegacySlimeyModifier {
    @Override
    protected Slime createSlime(ServerLevel level) {
        return new LegacyBlueSlimeEntity(TinkPortEntities.LEGACY_BLUE_SLIME.get(), level);
    }
}
