package com.pashalle.tinkport.modifier;

import com.pashalle.tinkport.TinkPort;
import com.pashalle.tinkport.TinkPortModifiers;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import slimeknights.tconstruct.library.materials.MaterialRegistry;
import slimeknights.tconstruct.library.materials.definition.MaterialId;
import slimeknights.tconstruct.library.materials.stats.MaterialStatsId;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.ModifierManager;
import slimeknights.tconstruct.library.modifiers.hook.build.ModifierTraitHook;
import slimeknights.tconstruct.library.modifiers.hook.build.ValidateModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap.Builder;
import slimeknights.tconstruct.library.tools.nbt.IToolContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Recreates the TCon 2 extra-trait/embossment wrapper as one TCon 3 modifier.
 *
 * TCon 2 generated a different wrapper modifier for each material/trait set.
 * TCon 3 has a single modifier registry, so the selected material and part-stat
 * type are stored as persistent tool data and resolved by the trait rebuild hook.
 */
public final class EmbossmentModifier extends Modifier implements ModifierTraitHook, ValidateModifierHook {
    public static final ResourceLocation MATERIAL_KEY =
            new ResourceLocation(TinkPort.MOD_ID, "embossment_material");
    public static final ResourceLocation STATS_KEY =
            new ResourceLocation(TinkPort.MOD_ID, "embossment_stats");

    private static final TagKey<Modifier> FORBIDDEN_TRAITS = ModifierManager.getTag(
            new ResourceLocation(TinkPort.MOD_ID, "embossment_forbidden_traits"));

    @Override
    protected void registerHooks(Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.MODIFIER_TRAITS, ModifierHooks.VALIDATE);
    }

    @Override
    public void addTraits(IToolContext context, ModifierEntry modifier,
                          TraitBuilder builder, boolean firstEncounter) {
        if (!firstEncounter) {
            return;
        }

        MaterialId material = MaterialId.tryParse(context.getPersistentData().getString(MATERIAL_KEY));
        MaterialStatsId stats = MaterialStatsId.tryParse(context.getPersistentData().getString(STATS_KEY));
        if (material == null || stats == null) {
            return;
        }

        // TCon 2's ToolBuilder.addTrait() did not increase an existing trait's
        // level: it only applied the trait once if it was not already present.
        // ModifierNBT.Builder merges levels, so explicitly preserve that rule.
        List<ModifierEntry> traits = MaterialRegistry.getInstance().getTraits(material, stats);
        for (ModifierEntry trait : traits) {
            if (builder.build().getLevel(trait.getId()) == 0) {
                builder.add(trait);
            }
        }
    }

    @Nullable
    @Override
    public Component validate(IToolStackView tool, ModifierEntry modifier) {
        if (modifier.getLevel() != 1) {
            return Component.translatable("modifier.tinkport.embossment.error.already_embossed");
        }

        MaterialId material = MaterialId.tryParse(tool.getPersistentData().getString(MATERIAL_KEY));
        MaterialStatsId stats = MaterialStatsId.tryParse(tool.getPersistentData().getString(STATS_KEY));
        if (material == null || stats == null
                || MaterialRegistry.getInstance().getMaterialStats(material, stats).isEmpty()) {
            return Component.translatable("modifier.tinkport.embossment.error.invalid_data");
        }

        for (ModifierEntry trait : MaterialRegistry.getInstance().getTraits(material, stats)) {
            if (trait.matches(FORBIDDEN_TRAITS)) {
                return Component.translatable(
                        "modifier.tinkport.embossment.error.forbidden_trait",
                        trait.getModifier().getDisplayName());
            }

            // TCon 3 does not expose TCon 2's reciprocal canApplyTogether()
            // API. Pair-specific incompatibilities are therefore data-driven:
            // tags are named embossment_conflicts/<trait namespace>/<trait path>
            // and list modifiers that cannot coexist with the embossed trait.
            TagKey<Modifier> conflicts = ModifierManager.getTag(new ResourceLocation(
                    TinkPort.MOD_ID,
                    "embossment_conflicts/" + trait.getId().getNamespace() + "/" + trait.getId().getPath()));

            for (ModifierEntry existing : tool.getModifiers()) {
                if (existing.getId().equals(TinkPortModifiers.EMBOSSMENT.getId())
                        || existing.getId().equals(trait.getId())) {
                    continue;
                }
                if (existing.matches(conflicts)) {
                    return Component.translatable(
                            "modifier.tinkport.embossment.error.incompatible",
                            trait.getModifier().getDisplayName(),
                            existing.getDisplayName());
                }
            }
        }

        return null;
    }
}
