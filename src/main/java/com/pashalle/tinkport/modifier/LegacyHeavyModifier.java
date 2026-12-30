package com.pashalle.tinkport.modifier;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.behavior.AttributesModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap.Builder;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import java.util.UUID;
import java.util.function.BiConsumer;

/** Restores the old held-tool +1 knockback resistance from Heavy. */
public final class LegacyHeavyModifier extends Modifier implements AttributesModifierHook {
    private static final UUID KNOCKBACK_RESISTANCE =
            UUID.fromString("cca17597-84ae-44fe-bf98-ca08a9047079");
    private static final AttributeModifier MODIFIER = new AttributeModifier(
            KNOCKBACK_RESISTANCE, "TinkPort legacy heavy", 1.0,
            AttributeModifier.Operation.ADDITION);

    @Override
    protected void registerHooks(Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.ATTRIBUTES);
    }

    @Override
    public void addAttributes(IToolStackView tool, ModifierEntry modifier, EquipmentSlot slot,
                              BiConsumer<net.minecraft.world.entity.ai.attributes.Attribute,AttributeModifier> consumer) {
        if (slot == EquipmentSlot.MAINHAND || slot == EquipmentSlot.OFFHAND) {
            consumer.accept(Attributes.KNOCKBACK_RESISTANCE, MODIFIER);
        }
    }
}
