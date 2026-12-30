package com.pashalle.tinkport.modifier;

import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeHitModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap.Builder;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

/**
 * Restores the 1.12 Knockback trait's progress-based melee knockback.
 *
 * Each piston contributes 0.1 knockback. Ten pistons make one modifier
 * level; the old modifier allowed 99 levels. This is deliberately distinct
 * from TCon 3's same-named modifier, which uses a different per-level value
 * and also supports projectile and sling knockback.
 */
public final class LegacyKnockbackModifier extends Modifier implements MeleeHitModifierHook {
    private static final int ITEMS_PER_LEVEL = 10;
    private static final float KNOCKBACK_PER_ITEM = 0.1f;

    @Override
    protected void registerHooks(Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.MELEE_HIT);
    }

    private static int getTotalProgress(ModifierEntry modifier) {
        if (modifier.getNeeded() > 0) {
            return modifier.intEffectiveLevel() * ITEMS_PER_LEVEL + modifier.getAmount(0);
        }
        return modifier.getLevel() * ITEMS_PER_LEVEL;
    }

    @Override
    public float beforeMeleeHit(IToolStackView tool, ModifierEntry modifier,
                                ToolAttackContext context, float damage,
                                float baseKnockback, float knockback) {
        return knockback + getTotalProgress(modifier) * KNOCKBACK_PER_ITEM;
    }
}
