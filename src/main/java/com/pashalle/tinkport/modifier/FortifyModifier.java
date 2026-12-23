package com.pashalle.tinkport.modifier;

import com.pashalle.tinkport.TinkPort;
import net.minecraft.resources.ResourceLocation;
import slimeknights.tconstruct.library.materials.MaterialRegistry;
import slimeknights.tconstruct.library.materials.definition.MaterialId;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.build.ToolStatsModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap.Builder;
import slimeknights.tconstruct.library.tools.nbt.IToolContext;
import slimeknights.tconstruct.library.tools.stat.ModifierStatsBuilder;
import slimeknights.tconstruct.library.tools.stat.ToolStats;
import slimeknights.tconstruct.tools.stats.HeadMaterialStats;

/**
 * Port of Tinkers' Construct 2's material-specific Fortify modifier.
 *
 * The selected sharpening-kit material is stored on the tool. TCon 3 combines
 * harvest tiers using its maximum-tier stat merger, so Fortify can raise a
 * tool's tier but cannot lower a higher tier already supplied by its head.
 */
public final class FortifyModifier extends Modifier implements ToolStatsModifierHook {
    public static final ResourceLocation MATERIAL_KEY =
            new ResourceLocation(TinkPort.MOD_ID, "fortify_material");

    @Override
    protected void registerHooks(Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.TOOL_STATS);
    }

    @Override
    public void addToolStats(IToolContext context, ModifierEntry modifier, ModifierStatsBuilder builder) {
        MaterialId material = MaterialId.tryParse(context.getPersistentData().getString(MATERIAL_KEY));
        if (material == null || material.equals(MaterialId.UNKNOWN)) {
            return;
        }

        MaterialRegistry.getInstance()
                .<HeadMaterialStats>getMaterialStats(material, HeadMaterialStats.ID)
                .ifPresent(stats -> ToolStats.HARVEST_TIER.update(builder, stats.tier()));
    }
}
