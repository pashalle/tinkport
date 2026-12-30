package com.pashalle.tinkport.modifier;

import net.minecraft.world.entity.LivingEntity;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeHitModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.combat.MonsterMeleeHitModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap.Builder;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

/**
 * Restores Tinkers' Construct 2's Necrotic modifier.
 *
 * Legacy Necrotic healed the attacker for 10% of successful damage per level.
 * It had ten levels and did not consume tool durability. TCon 3's native
 * Necrotic uses a different healing percentage and a durability cost, so this
 * compatibility modifier intentionally has its own ID.
 */
public final class LegacyNecroticModifier extends Modifier implements MeleeHitModifierHook, MonsterMeleeHitModifierHook.RedirectAfter {
    private static final float HEAL_PER_LEVEL = 0.10f;

    @Override
    protected void registerHooks(Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.MELEE_HIT, ModifierHooks.MONSTER_MELEE_HIT);
    }

    private static void heal(ModifierEntry modifier, LivingEntity attacker, float damageDealt) {
        if (damageDealt <= 0 || attacker.level().isClientSide || !attacker.isAlive()) {
            return;
        }
        attacker.heal(damageDealt * HEAL_PER_LEVEL * modifier.getLevel());
    }

    @Override
    public void afterMeleeHit(IToolStackView tool, ModifierEntry modifier,
                              ToolAttackContext context, float damageDealt) {
        heal(modifier, context.getAttacker(), damageDealt);
    }
}
