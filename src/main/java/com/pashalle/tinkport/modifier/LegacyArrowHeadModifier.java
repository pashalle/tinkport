package com.pashalle.tinkport.modifier;

import com.google.common.collect.ImmutableMap;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.build.ToolStatsModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap.Builder;
import slimeknights.tconstruct.library.tools.item.ModifiableArrowItem;
import slimeknights.tconstruct.library.tools.nbt.IToolContext;
import slimeknights.tconstruct.library.tools.stat.ModifierStatsBuilder;
import slimeknights.tconstruct.library.tools.stat.ToolStats;

import java.util.Map;

/**
 * Restores the TCon 2 Arrow head's attack stat.
 *
 * The 1.12 Arrow builds its ProjectileNBT from the head's HeadMaterialStats,
 * then adds a fixed 2 damage. TCon 3 stores that base projectile damage in
 * ToolStats.PROJECTILE_DAMAGE, whose default is already 2, so the adapter
 * sets the final stat to legacy head attack + 2 for actual modifiable arrows.
 */
public final class LegacyArrowHeadModifier extends Modifier implements ToolStatsModifierHook {
    private static final Map<String,Float> LEGACY_HEAD_ATTACK = ImmutableMap.<String,Float>builder()
            .put("tconstruct:wood", 2.00f)
            .put("tconstruct:rock", 3.00f)
            .put("tconstruct:flint", 2.90f)
            .put("tconstruct:cactus", 3.40f)
            .put("tconstruct:bone", 2.50f)
            .put("tconstruct:obsidian", 4.20f)
            .put("tconstruct:prismarine", 6.20f)
            .put("tconstruct:whitestone", 3.23f)
            .put("tconstruct:paper", 0.05f)
            .put("tinkport:sponge", 0.00f)
            .put("tconstruct:blazewood", 5.50f)
            .put("tconstruct:earthslime", 1.80f)
            .put("tconstruct:skyslime", 1.80f)
            .put("tconstruct:knightslime", 5.10f)
            .put("tconstruct:magma", 7.00f)
            .put("tconstruct:scorched_stone", 3.00f)
            .put("tconstruct:cobalt", 4.10f)
            .put("tinkport:ardite", 3.60f)
            .put("tconstruct:manyullyn", 8.72f)
            .put("tconstruct:iron", 4.00f)
            .put("tconstruct:pig_iron", 4.50f)
            .put("tconstruct:copper", 3.00f)
            .put("tconstruct:bronze", 3.50f)
            .put("tconstruct:lead", 3.50f)
            .put("tconstruct:silver", 5.00f)
            .put("tconstruct:electrum", 3.00f)
            .put("tconstruct:steel", 6.00f)
            .build();

    private static final float LEGACY_ARROW_BASE_DAMAGE = 2.0f;

    @Override
    protected void registerHooks(Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.TOOL_STATS);
    }

    @Override
    public int getPriority() {
        // Normalize the base projectile stat after material and definition stats.
        return 1000;
    }

    @Override
    public void addToolStats(IToolContext context, ModifierEntry modifier,
                             ModifierStatsBuilder builder) {
        if (!(context.getItem() instanceof ModifiableArrowItem)
                || context.getMaterials().isEmpty()) {
            return;
        }

        String headId = context.getMaterials().get(0).getId().toString();
        Float legacyAttack = LEGACY_HEAD_ATTACK.get(headId);
        if (legacyAttack == null) {
            return;
        }

        float legacyProjectileDamage = legacyAttack + LEGACY_ARROW_BASE_DAMAGE;
        ToolStats.PROJECTILE_DAMAGE.add(builder,
                legacyProjectileDamage - builder.getStat(ToolStats.PROJECTILE_DAMAGE));
    }
}