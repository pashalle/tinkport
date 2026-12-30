package com.pashalle.tinkport.modifier;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.behavior.EnchantmentModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeHitModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.combat.MonsterMeleeHitModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.mining.BlockBreakModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap.Builder;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.context.ToolHarvestContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import java.util.Map;

/**
 * Restores TCon 2 Luck's use-driven progression.
 *
 * A successful block break is one progress attempt. A melee hit provides one
 * attempt per full two damage dealt. Every attempt has a 3% chance to add one
 * progress. The cumulative thresholds are 60, 180, and 360 progress.
 */
public final class LegacyLuckModifier extends Modifier
        implements MeleeHitModifierHook, MonsterMeleeHitModifierHook.RedirectAfter,
                   BlockBreakModifierHook, EnchantmentModifierHook {
    private static final ResourceLocation PROGRESS =
            TConstruct.getResource("legacy_luck_progress");
    private static final int MAX_PROGRESS = 360;
    private static final int MAX_LEVEL = 3;

    @Override
    protected void registerHooks(Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.MELEE_HIT,
                ModifierHooks.MONSTER_MELEE_HIT, ModifierHooks.BLOCK_BREAK,
                ModifierHooks.ENCHANTMENTS);
    }

    private static int getProgress(IToolStackView tool) {
        return Math.min(MAX_PROGRESS, Math.max(0, tool.getPersistentData().getInt(PROGRESS)));
    }

    private static int getLuckLevel(IToolStackView tool) {
        int progress = getProgress(tool);
        int level = 0;
        for (int next = 1; next <= MAX_LEVEL; next++) {
            int threshold = 60 * next * (next + 1) / 2;
            if (progress < threshold) {
                break;
            }
            level = next;
        }
        return level;
    }

    private static void rewardProgress(IToolStackView tool) {
        int progress = getProgress(tool);
        if (progress >= MAX_PROGRESS || RANDOM.nextFloat() > 0.03f) {
            return;
        }
        tool.getPersistentData().putInt(PROGRESS, progress + 1);
    }

    @Override
    public void afterMeleeHit(IToolStackView tool, ModifierEntry modifier,
                              ToolAttackContext context, float damageDealt) {
        if (context.getAttacker().level().isClientSide || damageDealt <= 0) {
            return;
        }
        // The old modifier made one independent 3% attempt per full heart
        // (two health points) of damage actually dealt.
        for (int attempts = (int)(damageDealt / 2.0f); attempts > 0; attempts--) {
            rewardProgress(tool);
        }
    }

    @Override
    public void afterBlockBreak(IToolStackView tool, ModifierEntry modifier,
                                ToolHarvestContext context) {
        rewardProgress(tool);
    }

    @Override
    public int updateEnchantmentLevel(IToolStackView tool, ModifierEntry modifier,
                                      Enchantment enchantment, int level) {
        int luck = getLuckLevel(tool);
        if (luck == 0) {
            return level;
        }
        if (enchantment == Enchantments.BLOCK_FORTUNE && tool.hasTag(TinkerTags.Items.HARVEST)) {
            return Math.max(level, luck);
        }
        if (enchantment == Enchantments.MOB_LOOTING && tool.hasTag(TinkerTags.Items.MELEE_WEAPON)) {
            return Math.max(level, luck);
        }
        return level;
    }

    @Override
    public void updateEnchantments(IToolStackView tool, ModifierEntry modifier,
                                   Map<Enchantment,Integer> enchantments) {
        int luck = getLuckLevel(tool);
        if (luck == 0) {
            return;
        }
        if (tool.hasTag(TinkerTags.Items.HARVEST)) {
            enchantments.merge(Enchantments.BLOCK_FORTUNE, luck, Math::max);
        }
        if (tool.hasTag(TinkerTags.Items.MELEE_WEAPON)) {
            enchantments.merge(Enchantments.MOB_LOOTING, luck, Math::max);
        }
    }
}
