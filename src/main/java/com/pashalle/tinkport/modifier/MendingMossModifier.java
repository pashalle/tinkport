package com.pashalle.tinkport.modifier;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.nbt.LongTag;
import net.minecraft.resources.ResourceLocation;
import slimeknights.mantle.client.TooltipKey;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.display.TooltipModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap.Builder;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Tinkers' Construct 2 Mending Moss behaviour.
 *
 * XP is stored by the event handler in the tool's persistent data and is
 * gradually consumed to repair durability while the tool is held.
 */
public final class MendingMossModifier extends Modifier implements TooltipModifierHook {
    public static final ResourceLocation STORED_XP =
            new ResourceLocation("tinkport", "mending_moss_stored_xp");
    public static final ResourceLocation LAST_HEAL =
            new ResourceLocation("tinkport", "mending_moss_last_heal");

    @Override
    protected void registerHooks(Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.TOOLTIP);
    }

    @Override
    public void addTooltip(IToolStackView tool, ModifierEntry modifier, @Nullable Player player,
                           List<Component> tooltip, TooltipKey tooltipKey, TooltipFlag tooltipFlag) {
        if (tooltipKey == TooltipKey.SHIFT) {
            int stored = tool.getPersistentData().getInt(STORED_XP);
            tooltip.add(Component.translatable("modifier.tinkport.mending_moss.stored_xp", stored)
                    .withStyle(ChatFormatting.GRAY));
        }
    }
}
