package com.pashalle.tinkport.modifier;

import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeDamageModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap.Builder;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

/**
 * Restores the TCon 2 Sharpness stat formula as a melee damage bonus.
 *
 * Legacy Sharpness used 72 quartz progress per level, up to five levels.
 * The per-piece bonus has diminishing returns based on original attack
 * damage; each complete level adds a further flat 0.25 attack damage.
 */
public final class LegacySharpnessModifier extends Modifier implements MeleeDamageModifierHook {
    private static final int ITEMS_PER_LEVEL = 72;

    @Override
    protected void registerHooks(Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.MELEE_DAMAGE);
    }

    private static int getTotalProgress(ModifierEntry modifier) {
        if (modifier.getNeeded() > 0) {
            return modifier.intEffectiveLevel() * ITEMS_PER_LEVEL + modifier.getAmount(0);
        }
        return modifier.getLevel() * ITEMS_PER_LEVEL;
    }

    private static float getLegacyBonus(float baseAttack, int progress) {
        float attack = baseAttack;
        for (int count = progress; count > 0; count--) {
            if (attack <= 10.0f) {
                attack += 0.05f - 0.025f * attack / 10.0f;
            } else if (attack <= 20.0f) {
                attack += 0.025f - 0.01f * attack / 20.0f;
            } else {
                // The 1.12 implementation adds 0.015 here (despite its comment saying 0.02).
                attack += 0.015f;
            }
        }
        attack += (progress / ITEMS_PER_LEVEL) * 0.25f;
        return attack - baseAttack;
    }

    @Override
    public float getMeleeDamage(IToolStackView tool, ModifierEntry modifier,
                                ToolAttackContext context, float baseDamage, float damage) {
        int progress = getTotalProgress(modifier);
        if (progress <= 0 || baseDamage <= 0) {
            return damage;
        }
        return damage + getLegacyBonus(baseDamage, progress);
    }
}
