package com.pashalle.tinkport.modifier;

import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.behavior.RepairFactorModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap.Builder;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

/** Restores TCon 2 Cheap's 5% bonus to durability repaired. */
public final class LegacyCheapModifier extends Modifier implements RepairFactorModifierHook {
    @Override
    protected void registerHooks(Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.REPAIR_FACTOR);
    }

    @Override
    public float getRepairFactor(IToolStackView tool, ModifierEntry modifier, float factor) {
        return factor * 1.05f;
    }
}
