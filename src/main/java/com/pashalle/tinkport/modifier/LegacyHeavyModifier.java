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

/** Restores the old 100% knockback resistance while a Heavy tool is held. */
public final class LegacyHeavyModifier extends Modifier implements AttributesModifierHook {
    private static final UUID MAIN_HAND = UUID.fromString("4d69e7f3-c5b1-4a3b-8ae4-02e36a3a2a11");
    private static final UUID OFF_HAND = UUID.fromString("a22d4458-3c29-4ba0-a7a8-fb8d8d2e3bd1");

    @Override
    protected void registerHooks(Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.ATTRIBUTES);
    }

    @Override
    public void addAttributes(IToolStackView tool, ModifierEntry modifier, EquipmentSlot slot,
                              BiConsumer<net.minecraft.world.entity.ai.attributes.Attribute, AttributeModifier> consumer) {
        if (slot == EquipmentSlot.MAINHAND) {
            consumer.accept(Attributes.KNOCKBACK_RESISTANCE,
                    new AttributeModifier(MAIN_HAND, "TinkPort legacy Heavy", 1.0, AttributeModifier.Operation.ADDITION));
        } else if (slot == EquipmentSlot.OFFHAND) {
            consumer.accept(Attributes.KNOCKBACK_RESISTANCE,
                    new AttributeModifier(OFF_HAND, "TinkPort legacy Heavy", 1.0, AttributeModifier.Operation.ADDITION));
        }
    }
}
