package com.pashalle.tinkport.modifier;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeHitModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.combat.MonsterMeleeHitModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.mining.BlockBreakModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap.Builder;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.context.ToolHarvestContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.shared.TinkerCommons;

/** Restores the legacy Baconlicious random bacon drops. */
public final class LegacyBaconliciousModifier extends Modifier implements BlockBreakModifierHook,
        MeleeHitModifierHook, MonsterMeleeHitModifierHook.RedirectAfter {
    @Override
    protected void registerHooks(Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.BLOCK_BREAK,
                ModifierHooks.MELEE_HIT, ModifierHooks.MONSTER_MELEE_HIT);
    }

    private static void dropBacon(net.minecraft.server.level.ServerLevel level,
                                  double x, double y, double z, float chance) {
        if (Modifier.RANDOM.nextFloat() < chance) {
            ItemStack bacon = TinkerCommons.bacon.get().getDefaultInstance();
            level.addFreshEntity(new ItemEntity(level, x, y, z, bacon));
        }
    }

    @Override
    public void afterBlockBreak(IToolStackView tool, ModifierEntry modifier, ToolHarvestContext context) {
        dropBacon(context.getWorld(), context.getPos().getX(), context.getPos().getY(),
                context.getPos().getZ(), 0.005f);
    }

    @Override
    public void afterMeleeHit(IToolStackView tool, ModifierEntry modifier,
                              ToolAttackContext context, float damageDealt) {
        LivingEntity target = context.getLivingTarget();
        if (target != null && !target.isAlive()) {
            dropBacon((net.minecraft.server.level.ServerLevel)target.level(),
                    target.getX(), target.getY(), target.getZ(), 0.05f);
        }
    }
}
