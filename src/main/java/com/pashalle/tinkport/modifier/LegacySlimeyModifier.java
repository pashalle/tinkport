package com.pashalle.tinkport.modifier;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Slime;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.mining.BlockBreakModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap.Builder;
import slimeknights.tconstruct.library.tools.context.ToolHarvestContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

/**
 * Shared 1.12 Slimey behavior. Subclasses supply the legacy slime variant.
 * A small slime has a 0.33% chance to appear after an effective block break.
 * Kill-triggered spawning is handled by LegacySlimeyEvents so it runs only
 * after the target has actually died.
 */
public abstract class LegacySlimeyModifier extends Modifier implements BlockBreakModifierHook {
    private static final float SPAWN_CHANCE = 0.0033F;

    protected abstract Slime createSlime(ServerLevel level);

    @Override
    protected void registerHooks(Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.BLOCK_BREAK);
    }

    @Override
    public void afterBlockBreak(IToolStackView tool, ModifierEntry modifier, ToolHarvestContext context) {
        if (!context.isEffective() || Modifier.RANDOM.nextFloat() >= SPAWN_CHANCE) {
            return;
        }
        spawn(context.getWorld(), context.getPos().getX() + 0.5D,
                context.getPos().getY(), context.getPos().getZ() + 0.5D,
                context.getLiving());
    }

    public final void trySpawnAfterKill(ServerLevel level, LivingEntity owner,
                                        double x, double y, double z) {
        if (Modifier.RANDOM.nextFloat() < SPAWN_CHANCE) {
            spawn(level, x, y, z, owner);
        }
    }

    private void spawn(ServerLevel level, double x, double y, double z, LivingEntity owner) {
        Slime slime = createSlime(level);
        slime.setSize(1, true);
        slime.moveTo(x, y, z, level.random.nextFloat() * 360.0F, 0.0F);
        slime.setTarget(owner);
        level.addFreshEntity(slime);
        slime.playAmbientSound();
    }
}
