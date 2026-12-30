package com.pashalle.tinkport.modifier;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.modifiers.hook.behavior.EnchantmentModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeHitModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.mining.BlockBreakModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap.Builder;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.context.ToolHarvestContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

import java.util.Map;

/**
 * Restores TCon 2 Luck's fortune/looting effect and probabilistic progress.
 *
 * The old progress thresholds were 60, 180, and 360 total increments. Each
 * block break has a 3% chance to add one progress; each full heart of melee
 * damage dealt gives another independent 3% chance.
 */
public final class LegacyLuckModifier extends Modifier implements EnchantmentModifierHook,
        BlockBreakModifierHook, MeleeHitModifierHook {
    private static final int BASE_PROGRESS = 60;
    private static final int MAX_LEVEL = 3;
    private static final float REWARD_CHANCE = 0.03f;
    private static final ResourceLocation EXTRA_PROGRESS =
            TConstruct.getResource("legacy_luck_extra_progress");
    public static final ModifierId ID = new ModifierId("tinkport", "legacy_luck");

    @Override
    protected void registerHooks(Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.ENCHANTMENTS,
                ModifierHooks.BLOCK_BREAK, ModifierHooks.MELEE_HIT);
    }

    private static int effectiveLuck(IToolStackView tool, ModifierEntry modifier) {
        return Math.min(MAX_LEVEL, modifier.getLevel());
    }

    @Override
    public int updateEnchantmentLevel(IToolStackView tool, ModifierEntry modifier,
                                      Enchantment enchantment, int level) {
        if (tool.hasTag(TinkerTags.Items.HARVEST) && enchantment == Enchantments.BLOCK_FORTUNE) {
            return level + effectiveLuck(tool, modifier);
        }
        if (tool.hasTag(TinkerTags.Items.MELEE) && enchantment == Enchantments.MOB_LOOTING) {
            return level + effectiveLuck(tool, modifier);
        }
        return level;
    }

    @Override
    public void updateEnchantments(IToolStackView tool, ModifierEntry modifier,
                                   Map<Enchantment,Integer> enchantments) {
        if (tool.hasTag(TinkerTags.Items.HARVEST)) {
            EnchantmentModifierHook.addEnchantment(enchantments, Enchantments.BLOCK_FORTUNE,
                    effectiveLuck(tool, modifier));
        }
        if (tool.hasTag(TinkerTags.Items.MELEE)) {
            EnchantmentModifierHook.addEnchantment(enchantments, Enchantments.MOB_LOOTING,
                    effectiveLuck(tool, modifier));
        }
    }

    @Override
    public void afterBlockBreak(IToolStackView tool, ModifierEntry modifier, ToolHarvestContext context) {
        LivingEntity living = context.getLiving();
        if (living != null && !living.level().isClientSide) {
            reward(living.getItemInHand(InteractionHand.MAIN_HAND));
        }
    }

    @Override
    public void afterMeleeHit(IToolStackView tool, ModifierEntry modifier,
                              ToolAttackContext context, float damageDealt) {
        if (context.getLevel().isClientSide || damageDealt <= 0) {
            return;
        }
        ItemStack stack = context.getAttacker().getItemInHand(context.getHand());
        int chances = (int)(damageDealt / 2.0f);
        for (int i = 0; i < chances; i++) {
            reward(stack);
        }
    }

    private static void reward(ItemStack stack) {
        if (stack.isEmpty() || Modifier.RANDOM.nextFloat() >= REWARD_CHANCE) {
            return;
        }

        ToolStack mutableTool = ToolStack.from(stack);
        ModifierEntry entry = mutableTool.getModifier(ID);
        int currentLevel = entry.getLevel();
        if (currentLevel <= 0 || currentLevel >= MAX_LEVEL) {
            return;
        }

        int progress = mutableTool.getPersistentData().getInt(EXTRA_PROGRESS) + 1;
        int needed = BASE_PROGRESS * (currentLevel + 1);
        if (progress >= needed) {
            progress -= needed;
            mutableTool.addModifier(ID, 1);
        }
        mutableTool.getPersistentData().putInt(EXTRA_PROGRESS, progress);
    }
}
