package com.pashalle.tinkport.modifier;

import com.pashalle.tinkport.event.LegacyTimedEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.modifiers.hook.behavior.ToolDamageModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeDamageModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeHitModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.combat.MonsterMeleeHitModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap.Builder;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import javax.annotation.Nullable;

/** Restores the original 100-tick, 10-stage Insatiable buff and its wear cost. */
public final class LegacyInsatiableModifier extends Modifier implements ToolDamageModifierHook,
        MeleeDamageModifierHook, MeleeHitModifierHook, MonsterMeleeHitModifierHook.RedirectAfter {
    @Override
    protected void registerHooks(Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.TOOL_DAMAGE,
                ModifierHooks.MELEE_DAMAGE, ModifierHooks.MONSTER_MELEE_DAMAGE,
                ModifierHooks.MELEE_HIT, ModifierHooks.MONSTER_MELEE_HIT);
    }

    @Override
    public float getMeleeDamage(IToolStackView tool, ModifierEntry modifier,
                                ToolAttackContext context, float baseDamage, float damage) {
        return damage + LegacyTimedEffects.getLevel(context.getAttacker(), "insatiable") / 3.0f;
    }

    @Override
    public void afterMeleeHit(IToolStackView tool, ModifierEntry modifier,
                              ToolAttackContext context, float damageDealt) {
        LegacyTimedEffects.increase(context.getAttacker(), "insatiable", 100, 1, 10);
    }

    @Override
    public int onDamageTool(IToolStackView tool, ModifierEntry modifier, int amount,
                            @Nullable LivingEntity holder) {
        return amount;
    }

    @Override
    public int beforeDamageTool(IToolStackView tool, ModifierEntry modifier, int amount,
                                @Nullable LivingEntity holder, @Nullable ItemStack stack,
                                ModifierId cause) {
        if (holder == null || amount <= 0) {
            return amount;
        }
        return amount + LegacyTimedEffects.getLevel(holder, "insatiable") / 3;
    }
}
