package com.pashalle.tinkport.modifier;

import net.minecraft.world.level.biome.Biome;
import net.minecraftforge.event.entity.player.PlayerEvent;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.mining.BreakSpeedContext;
import slimeknights.tconstruct.library.modifiers.hook.mining.BreakSpeedModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap.Builder;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

/** Restores the 1.12 Aquadynamic mining-speed calculation. */
public final class LegacyAquadynamicModifier extends Modifier implements BreakSpeedModifierHook {
    @Override
    protected void registerHooks(Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.BREAK_SPEED);
    }

    @Override
    @Deprecated
    public void onBreakSpeed(IToolStackView tool, ModifierEntry modifier, PlayerEvent.BreakSpeed event,
                             net.minecraft.core.Direction sideHit, boolean isEffective, float miningSpeedModifier) {
        // The contextual hook below contains the complete calculation.
    }

    @Override
    public float modifyBreakSpeed(IToolStackView tool, ModifierEntry modifier,
                                  BreakSpeedContext context, float speed) {
        float coefficient = 1.0f;
        if (context.player().isInWater()) {
            coefficient += 5.5f;
        }
        if (context.player().level().isRaining() && context.pos() != null) {
            Biome biome = context.player().level().getBiome(context.pos()).value();
            coefficient += biome.getDownfall() / 1.6f;
        }
        return speed + context.originalSpeed() * coefficient;
    }
}
