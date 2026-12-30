package com.pashalle.tinkport.modifier;

import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootContextParams;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.behavior.ProcessLootModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.mining.BlockBreakModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.mining.BreakSpeedContext;
import slimeknights.tconstruct.library.modifiers.hook.mining.BreakSpeedModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap.Builder;
import slimeknights.tconstruct.library.tools.context.ToolHarvestContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.stat.ToolStats;

import java.util.Iterator;
import java.util.List;

/**
 * Restores TCon 2 Blasting's mining-speed blend, reduced drop chance, and
 * explosion particles. TCon 3's native blasting only partially overlaps.
 */
public final class LegacyBlastingModifier extends Modifier implements BreakSpeedModifierHook,
        BlockBreakModifierHook, ProcessLootModifierHook {
    private static final int MAX_LEVEL = 3;

    @Override
    protected void registerHooks(Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.BREAK_SPEED,
                ModifierHooks.BLOCK_BREAK, ModifierHooks.PROCESS_LOOT);
    }

    /** Deprecated callback is unused; the modern contextual overload is implemented below. */
    @Override
    @Deprecated
    public void onBreakSpeed(IToolStackView tool, ModifierEntry modifier,
                             net.minecraftforge.event.entity.player.PlayerEvent.BreakSpeed event,
                             Direction sideHit, boolean isEffective, float miningSpeedModifier) {
    }

    @Override
    public float modifyBreakSpeed(IToolStackView tool, ModifierEntry modifier,
                                  BreakSpeedContext context, float speed) {
        int level = Math.min(modifier.getLevel(), MAX_LEVEL);
        if (level <= 0 || context.pos() == null) {
            return speed;
        }

        float hardness = context.state().getDestroySpeed(context.player().level(), context.pos());
        if (hardness <= 0.0f) {
            // Zero-hardness blocks already instabreak; do not slow them down.
            return speed;
        }

        float divisor = level >= 3 ? 1.1f : level == 2 ? 5.0f : 10.0f;
        float toolSpeed = tool.getStats().get(ToolStats.MINING_SPEED);
        float blastSpeed = toolSpeed * hardness / divisor;
        float blastWeight = (float)level / MAX_LEVEL;

        // TCon 2 blended against Forge's original speed rather than another
        // modifier's changed return value. Preserve that ordering here.
        return blastSpeed * blastWeight + context.originalSpeed() * (1.0f - blastWeight);
    }

    @Override
    public void afterBlockBreak(IToolStackView tool, ModifierEntry modifier, ToolHarvestContext context) {
        ParticleOptions particle = Modifier.RANDOM.nextInt(20) == 0
                ? ParticleTypes.EXPLOSION_EMITTER
                : ParticleTypes.EXPLOSION;
        context.getWorld().sendParticles(particle,
                context.getPos().getX() + 0.5,
                context.getPos().getY() + 0.5,
                context.getPos().getZ() + 0.5,
                1, 0.0, 0.0, 0.0, 0.0);
    }

    @Override
    public void processLoot(IToolStackView tool, ModifierEntry modifier,
                            List<ItemStack> generatedLoot, LootContext context) {
        // Legacy HarvestDropsEvent changed only block drop chance. Do not
        // suppress entity loot when this tool is also used in combat.
        if (!context.hasParam(LootContextParams.BLOCK_STATE)) {
            return;
        }

        float removeChance = Math.min(modifier.getLevel(), MAX_LEVEL) / (float)MAX_LEVEL;
        if (removeChance <= 0.0f) {
            return;
        }
        Iterator<ItemStack> iterator = generatedLoot.iterator();
        while (iterator.hasNext()) {
            iterator.next();
            if (Modifier.RANDOM.nextFloat() < removeChance) {
                iterator.remove();
            }
        }
    }
}
