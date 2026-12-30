package com.pashalle.tinkport.modifier;

import net.minecraft.world.item.Tier;
import net.minecraftforge.common.TierSortingRegistry;
import slimeknights.tconstruct.library.materials.IMaterialRegistry;
import slimeknights.tconstruct.library.materials.MaterialRegistry;
import slimeknights.tconstruct.library.materials.stats.IRepairableMaterialStats;
import slimeknights.tconstruct.library.materials.stats.IMaterialStats;
import slimeknights.tconstruct.library.materials.stats.MaterialStatsId;
import slimeknights.tconstruct.library.tools.definition.module.ToolHooks;
import slimeknights.tconstruct.library.tools.definition.module.material.ToolMaterialHook;
import slimeknights.tconstruct.library.tools.nbt.IToolContext;

import java.util.List;

/** Shared material-stat helpers for restored TCon 2 modifiers. */
final class LegacyModifierStats {
    private LegacyModifierStats() {}

    /**
     * Computes the unmodified durability represented by a tool's original
     * material parts, including each part's TCon 3 scale factor.
     */
    static int getOriginalDurability(IToolContext context) {
        ToolMaterialHook materialHook = context.getHook(ToolHooks.TOOL_MATERIALS);
        List<MaterialStatsId> statTypes = materialHook.getStatTypes(context.getDefinition());
        IMaterialRegistry registry = MaterialRegistry.getInstance();
        float durability = 0;

        int count = Math.min(context.getMaterials().size(), statTypes.size());
        for (int i = 0; i < count; i++) {
            IMaterialStats stats = registry.getMaterialStats(context.getMaterial(i).getId(), statTypes.get(i)).orElse(null);
            if (stats instanceof IRepairableMaterialStats repairable) {
                durability += repairable.durability() * materialHook.scaleStats(context.getDefinition(), i);
            }
        }
        return (int)durability;
    }

    /**
     * Advances one place in Forge's registered tier order, bounded by the
     * legacy modifier's target cap. If either tier is not registered, leaves
     * the current tier unchanged rather than guessing an ordering.
     */
    static Tier advanceTier(Tier current, Tier cap) {
        List<Tier> tiers = TierSortingRegistry.getSortedTiers();
        int currentIndex = tiers.indexOf(current);
        int capIndex = tiers.indexOf(cap);
        if (currentIndex < 0 || capIndex < 0 || currentIndex >= capIndex) {
            return current;
        }
        return tiers.get(currentIndex + 1);
    }
}
