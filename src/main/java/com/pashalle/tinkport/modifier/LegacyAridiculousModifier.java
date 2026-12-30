package com.pashalle.tinkport.modifier;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraftforge.event.entity.player.PlayerEvent;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeDamageModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.mining.BreakSpeedContext;
import slimeknights.tconstruct.library.modifiers.hook.mining.BreakSpeedModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap.Builder;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

/** Restores the 1.12 temperature/rainfall-dependent Aridiculous formulas. */
public final class LegacyAridiculousModifier extends Modifier
        implements BreakSpeedModifierHook, MeleeDamageModifierHook {
    @Override
    protected void registerHooks(Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.BREAK_SPEED,
                ModifierHooks.MELEE_DAMAGE, ModifierHooks.MONSTER_MELEE_DAMAGE);
    }

    private static float coefficient(Level level, BlockPos pos) {
        Biome biome = level.getBiome(pos).value();
        float rainfall = biome.getDownfall();
        float temperature = biome.getBaseTemperature();
        float rainPenalty = level.isRaining() ? rainfall / 2.0f : 0.0f;
        return (float)(Math.pow(1.25, 3.0 * (0.5f + temperature - rainfall)) - 1.25) - rainPenalty;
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
        if (context.pos() == null) {
            return speed;
        }
        float value = coefficient(context.player().level(), context.pos());
        return speed + context.originalSpeed() * value / 10.0f;
    }

    @Override
    public float getMeleeDamage(IToolStackView tool, ModifierEntry modifier,
                                ToolAttackContext context, float baseDamage, float damage) {
        LivingEntity attacker = context.getAttacker();
        float value = coefficient(attacker.level(), attacker.blockPosition());
        return damage + 2.0f * value;
    }
}
