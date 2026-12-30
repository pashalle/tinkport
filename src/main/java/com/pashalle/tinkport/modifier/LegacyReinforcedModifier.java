package com.pashalle.tinkport.modifier;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.behavior.ToolDamageModifierHook;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import javax.annotation.Nullable;

/**
 * Restores the 1.12 Reinforced chance to negate incoming tool damage.
 *
 * The old modifier grants 20% damage negation per level. At level five it
 * sets the legacy Unbreakable flag; here the hook cancels every TCon-managed
 * durability damage operation instead, preserving the gameplay result without
 * writing an unmanaged vanilla NBT flag.
 */
public final class LegacyReinforcedModifier extends Modifier implements ToolDamageModifierHook {
    private static final float CHANCE_PER_LEVEL = 0.20f;

    @Override
    protected void registerHooks(slimeknights.tconstruct.library.module.ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.TOOL_DAMAGE);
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
        if (amount <= 0) {
            return amount;
        }
        float chance = Math.min(1.0f, modifier.getLevel() * CHANCE_PER_LEVEL);
        return Modifier.RANDOM.nextFloat() < chance ? 0 : amount;
    }
}
