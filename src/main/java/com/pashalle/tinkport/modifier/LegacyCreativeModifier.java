package com.pashalle.tinkport.modifier;

import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.build.VolatileDataModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap.Builder;
import slimeknights.tconstruct.library.tools.SlotType;
import slimeknights.tconstruct.library.tools.nbt.IToolContext;
import slimeknights.tconstruct.library.tools.nbt.ToolDataNBT;

/**
 * Restores the 1.12 Creative modifier's progressively increasing free
 * modifier capacity. The old applyEffect added the current modifier level
 * each time it was applied, yielding n(n+1)/2 slots at level n.
 */
public final class LegacyCreativeModifier extends Modifier implements VolatileDataModifierHook {
    @Override
    protected void registerHooks(Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.VOLATILE_DATA);
    }

    @Override
    public void addVolatileData(IToolContext context, ModifierEntry modifier, ToolDataNBT volatileData) {
        long level = Math.max(0, modifier.getLevel());
        long slots = level * (level + 1L) / 2L;
        volatileData.addSlots(SlotType.UPGRADE, (int)Math.min(Integer.MAX_VALUE, slots));
    }

    @Override
    public boolean shouldDisplay(slimeknights.tconstruct.library.modifiers.util.ModifierTooltip context) {
        return false;
    }
}
