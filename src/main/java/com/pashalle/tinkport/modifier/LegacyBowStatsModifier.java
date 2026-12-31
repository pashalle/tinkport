package com.pashalle.tinkport.modifier;

import com.google.common.collect.ImmutableMap;
import net.minecraft.world.item.Item;
import slimeknights.tconstruct.library.materials.MaterialRegistry;
import slimeknights.tconstruct.library.materials.definition.MaterialVariant;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.build.ToolStatsModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap.Builder;
import slimeknights.tconstruct.library.tools.item.ranged.ModifiableLauncherItem;
import slimeknights.tconstruct.library.tools.nbt.IToolContext;
import slimeknights.tconstruct.library.tools.stat.ModifierStatsBuilder;
import slimeknights.tconstruct.library.tools.stat.ToolStats;
import slimeknights.tconstruct.tools.stats.LimbMaterialStats;

import java.util.Map;

/**
 * Restores TCon 2 BowMaterialStats on TCon 3 launchers.
 *
 * TCon 2 averaged draw speed, range, and bonus damage across its two bow
 * limbs. TCon 3 accumulates limb contributions, so this hook converts the
 * assembled limb materials back to the legacy averages. It only runs on
 * TCon 3 launcher items; other tools that happen to contain a limb part are
 * left unchanged.
 */
public final class LegacyBowStatsModifier extends Modifier implements ToolStatsModifierHook {
    private record BowStats(float drawSpeed, float range, float bonusDamage) {}

    private static final Map<String, BowStats> LEGACY_STATS = ImmutableMap.<String, BowStats>builder()
            .put("tconstruct:wood", new BowStats(1.00f, 1.00f, 0.0f))
            .put("tconstruct:rock", new BowStats(0.20f, 0.40f, -1.0f))
            .put("tconstruct:flint", new BowStats(0.20f, 0.40f, -1.0f))
            .put("tconstruct:cactus", new BowStats(1.05f, 0.90f, 0.0f))
            .put("tconstruct:bone", new BowStats(0.95f, 1.15f, 0.0f))
            .put("tconstruct:obsidian", new BowStats(0.20f, 0.40f, -1.0f))
            .put("tconstruct:prismarine", new BowStats(0.20f, 0.40f, -1.0f))
            .put("tconstruct:whitestone", new BowStats(0.20f, 0.40f, -1.0f))
            .put("tconstruct:paper", new BowStats(1.50f, 0.40f, -2.0f))
            .put("tinkport:sponge", new BowStats(1.15f, 0.75f, 0.0f))
            .put("tconstruct:blazewood", new BowStats(1.00f, 1.00f, 0.0f))
            .put("tconstruct:earthslime", new BowStats(0.85f, 1.30f, 0.0f))
            .put("tconstruct:skyslime", new BowStats(1.05f, 1.00f, 0.0f))
            .put("tconstruct:knightslime", new BowStats(0.40f, 2.00f, 2.0f))
            .put("tconstruct:magma", new BowStats(1.10f, 1.05f, 1.0f))
            .put("tconstruct:scorched_stone", new BowStats(0.20f, 0.40f, -1.0f))
            .put("tconstruct:cobalt", new BowStats(0.75f, 1.30f, 3.0f))
            .put("tinkport:ardite", new BowStats(0.45f, 0.80f, 1.0f))
            .put("tconstruct:manyullyn", new BowStats(0.65f, 1.20f, 4.0f))
            .put("tconstruct:iron", new BowStats(0.50f, 1.50f, 7.0f))
            .put("tconstruct:pig_iron", new BowStats(0.60f, 1.40f, 7.0f))
            .put("tconstruct:copper", new BowStats(0.60f, 1.45f, 5.0f))
            .put("tconstruct:bronze", new BowStats(0.55f, 1.50f, 6.0f))
            .put("tconstruct:lead", new BowStats(0.40f, 1.30f, 3.0f))
            .put("tconstruct:silver", new BowStats(1.20f, 0.80f, 2.0f))
            .put("tconstruct:electrum", new BowStats(1.50f, 1.00f, 4.0f))
            .put("tconstruct:steel", new BowStats(0.40f, 2.00f, 9.0f))
            .build();

    @Override
    protected void registerHooks(Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.TOOL_STATS);
    }

    @Override
    public int getPriority() {
        // Convert the assembled material stats before ordinary modifiers apply.
        return 1000;
    }

    @Override
    public void addToolStats(IToolContext context, ModifierEntry modifier,
                             ModifierStatsBuilder builder) {
        Item item = context.getItem();
        if (!(item instanceof ModifiableLauncherItem)) {
            return;
        }

        // TCon 3's Crossbow has [limb, grip, string]; its Longbow has
        // [limb, limb, grip, string]. The last two parts are not bow limbs.
        int limbCount = context.getMaterials().size() - 2;
        if (limbCount < 1 || limbCount > 2) {
            return;
        }

        float drawSpeed = 0.0f;
        float range = 0.0f;
        float bonusDamage = 0.0f;

        for (int i = 0; i < limbCount; i++) {
            MaterialVariant material = context.getMaterials().get(i);
            if (MaterialRegistry.getInstance()
                    .getMaterialStats(material.getId(), LimbMaterialStats.ID).isEmpty()) {
                return;
            }

            BowStats stats = LEGACY_STATS.get(material.getId().toString());
            // Do not partially override a launcher containing a non-legacy material.
            if (stats == null) {
                return;
            }

            drawSpeed += stats.drawSpeed();
            range += stats.range();
            bonusDamage += stats.bonusDamage();
        }

        drawSpeed /= limbCount;
        range /= limbCount;
        bonusDamage /= limbCount;

        ToolStats.DRAW_SPEED.add(builder, drawSpeed - builder.getStat(ToolStats.DRAW_SPEED));
        ToolStats.VELOCITY.add(builder, range - builder.getStat(ToolStats.VELOCITY));
        ToolStats.PROJECTILE_DAMAGE.add(builder, bonusDamage);
    }
}