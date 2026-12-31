package com.pashalle.tinkport.modifier;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import slimeknights.tconstruct.library.materials.MaterialRegistry;
import slimeknights.tconstruct.library.materials.definition.MaterialVariant;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.build.ToolStatsModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.ranged.BowAmmoModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap.Builder;
import slimeknights.tconstruct.library.tools.item.ModifiableArrowItem;
import slimeknights.tconstruct.library.tools.item.ranged.ModifiableLauncherItem;
import slimeknights.tconstruct.library.tools.nbt.IToolContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.library.tools.stat.ModifierStatsBuilder;
import slimeknights.tconstruct.library.tools.stat.ToolStats;
import slimeknights.tconstruct.tools.stats.GripMaterialStats;
import slimeknights.tconstruct.tools.stats.LimbMaterialStats;
import slimeknights.tconstruct.tools.stats.StatlessMaterialStats;

import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

/**
 * Restores the TCon 2 LongBow material calculations on TCon 3's four-part Longbow.
 *
 * The source LongBow uses two head/bow limbs, one ExtraMaterialStats large plate,
 * and one bowstring. TCon 3 uses two LimbMaterialStats parts, a GripMaterialStats
 * part, and a statless bowstring. This adapter maps the legacy four-part formula
 * without changing the newer Crossbow's different three-part design.
 */
public final class LegacyBowStatsModifier extends Modifier implements ToolStatsModifierHook, BowAmmoModifierHook {
    private record BowStats(int headDurability, int extraDurability,
                            float drawSpeed, float range, float bonusDamage) {}

    private static final Map<String, BowStats> LEGACY_STATS = Map.ofEntries(
            Map.entry("tconstruct:wood", new BowStats(35, 15, 1.00f, 1.00f, 0.0f)),
            Map.entry("tconstruct:rock", new BowStats(120, 20, 0.20f, 0.40f, -1.0f)),
            Map.entry("tconstruct:flint", new BowStats(150, 40, 0.20f, 0.40f, -1.0f)),
            Map.entry("tconstruct:cactus", new BowStats(210, 50, 1.05f, 0.90f, 0.0f)),
            Map.entry("tconstruct:bone", new BowStats(200, 65, 0.95f, 1.15f, 0.0f)),
            Map.entry("tconstruct:obsidian", new BowStats(139, 90, 0.20f, 0.40f, -1.0f)),
            Map.entry("tconstruct:prismarine", new BowStats(430, 100, 0.20f, 0.40f, -1.0f)),
            Map.entry("tconstruct:whitestone", new BowStats(420, 42, 0.20f, 0.40f, -1.0f)),
            Map.entry("tconstruct:paper", new BowStats(12, 15, 1.50f, 0.40f, -2.0f)),
            Map.entry("tinkport:sponge", new BowStats(1050, 250, 1.15f, 0.75f, 0.0f)),
            Map.entry("tconstruct:blazewood", new BowStats(550, 150, 1.00f, 1.00f, 0.0f)),
            Map.entry("tconstruct:earthslime", new BowStats(1000, 350, 0.85f, 1.30f, 0.0f)),
            Map.entry("tconstruct:skyslime", new BowStats(780, 200, 1.05f, 1.00f, 0.0f)),
            Map.entry("tconstruct:knightslime", new BowStats(850, 125, 0.40f, 2.00f, 2.0f)),
            Map.entry("tconstruct:magma", new BowStats(600, 150, 1.10f, 1.05f, 1.0f)),
            Map.entry("tconstruct:scorched_stone", new BowStats(270, 75, 0.20f, 0.40f, -1.0f)),
            Map.entry("tconstruct:cobalt", new BowStats(780, 300, 0.75f, 1.30f, 3.0f)),
            Map.entry("tinkport:ardite", new BowStats(990, 450, 0.45f, 0.80f, 1.0f)),
            Map.entry("tconstruct:manyullyn", new BowStats(820, 50, 0.65f, 1.20f, 4.0f)),
            Map.entry("tconstruct:iron", new BowStats(204, 50, 0.50f, 1.50f, 7.0f)),
            Map.entry("tconstruct:pig_iron", new BowStats(380, 170, 0.60f, 1.40f, 7.0f)),
            Map.entry("tconstruct:copper", new BowStats(210, 100, 0.60f, 1.45f, 5.0f)),
            Map.entry("tconstruct:bronze", new BowStats(430, 80, 0.55f, 1.50f, 6.0f)),
            Map.entry("tconstruct:lead", new BowStats(434, 100, 0.40f, 1.30f, 3.0f)),
            Map.entry("tconstruct:silver", new BowStats(250, 150, 1.20f, 0.80f, 2.0f)),
            Map.entry("tconstruct:electrum", new BowStats(50, 250, 1.50f, 1.00f, 4.0f)),
            Map.entry("tconstruct:steel", new BowStats(540, 25, 0.40f, 2.00f, 9.0f)));

    private static final Set<String> LEGACY_BOWSTRINGS = Set.of(
            "tconstruct:string", "tconstruct:vine",
            "tconstruct:skyslime_vine", "tconstruct:enderslime_vine");

    private static final float LEGACY_LONG_BOW_DRAW_TIME = 30.0f;
    private static final float TCON3_DRAW_TIME = 20.0f;
    private static final float LEGACY_LONG_BOW_SPEED = 5.5f;
    private static final float TCON3_ARROW_SPEED = 3.0f;
    private static final float LEGACY_LONG_BOW_BASE_DAMAGE = 2.5f;
    private static final float LEGACY_LONG_BOW_DAMAGE_MULTIPLIER = 1.25f;
    private static final float LEGACY_LONG_BOW_INACCURACY = 1.2f;
    private static final float LEGACY_LONG_BOW_DURABILITY_MULTIPLIER = 1.4f;
    private static final float TCON3_LONG_BOW_INTERNAL_DURABILITY_MULTIPLIER = 1.5f;
    private static final float TCON3_LONG_BOW_BASE_DURABILITY = 120.0f;

    @Override
    protected void registerHooks(Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.TOOL_STATS, ModifierHooks.BOW_AMMO);
    }

    /** Legacy head durability used by the old TCon 2 Arrow quiver calculation. */
    static int getLegacyHeadDurability(String materialId) {
        BowStats stats = LEGACY_STATS.get(materialId);
        return stats == null ? -1 : stats.headDurability();
    }

    /** True only for the original four-part TCon 2-style Longbow material layout. */
    private static boolean isLegacyLongbow(IToolStackView tool) {
        if (!(tool.getItem() instanceof ModifiableLauncherItem) || tool.getMaterials().size() != 4) {
            return false;
        }
        return LEGACY_STATS.containsKey(tool.getMaterials().get(0).getId().toString())
                && LEGACY_STATS.containsKey(tool.getMaterials().get(1).getId().toString())
                && LEGACY_STATS.containsKey(tool.getMaterials().get(2).getId().toString())
                && LEGACY_BOWSTRINGS.contains(tool.getMaterials().get(3).getId().toString());
    }

    @Override
    public ItemStack findAmmo(IToolStackView tool, ModifierEntry modifier, LivingEntity shooter,
                              ItemStack standardAmmo, Predicate<ItemStack> ammoPredicate) {
        if (!isLegacyLongbow(tool) || standardAmmo.isEmpty()
                || !(standardAmmo.getItem() instanceof ModifiableArrowItem)
                || !ammoPredicate.test(standardAmmo)) {
            return ItemStack.EMPTY;
        }

        int capacity = ToolStack.from(standardAmmo).getStats().getInt(ToolStats.DURABILITY);
        return capacity > 1 ? standardAmmo : ItemStack.EMPTY;
    }

    @Override
    public void shrinkAmmo(IToolStackView tool, ModifierEntry modifier, LivingEntity shooter,
                           ItemStack ammo, int needed) {
        if (ammo.isEmpty() || needed <= 0 || !(ammo.getItem() instanceof ModifiableArrowItem)) {
            return;
        }

        ToolStack arrow = ToolStack.from(ammo);
        int capacity = arrow.getStats().getInt(ToolStats.DURABILITY);
        if (capacity <= 1) {
            ammo.shrink(needed);
            return;
        }

        var data = arrow.getPersistentData();
        int spent = Math.max(0, data.getInt(LegacyArrowShaftModifier.SPENT_KEY));
        long totalSpent = (long)spent + needed;
        int consumed = (int)Math.min(ammo.getCount(), totalSpent / capacity);
        int remaining = (int)(totalSpent % capacity);

        if (consumed > 0) {
            ammo.shrink(consumed);
        }
        if (ammo.isEmpty() || remaining == 0) {
            data.remove(LegacyArrowShaftModifier.SPENT_KEY);
        } else {
            data.putInt(LegacyArrowShaftModifier.SPENT_KEY, remaining);
        }
    }

    @Override
    public int getPriority() {
        // Normalize the Longbow's part and definition stats before other modifiers run.
        return 1000;
    }

    @Override
    public void addToolStats(IToolContext context, ModifierEntry modifier,
                             ModifierStatsBuilder builder) {
        if (!(context.getItem() instanceof ModifiableLauncherItem)
                || context.getMaterials().size() != 4) {
            return;
        }

        MaterialVariant firstLimb = context.getMaterials().get(0);
        MaterialVariant secondLimb = context.getMaterials().get(1);
        MaterialVariant largePlate = context.getMaterials().get(2);
        MaterialVariant bowstring = context.getMaterials().get(3);

        BowStats first = LEGACY_STATS.get(firstLimb.getId().toString());
        BowStats second = LEGACY_STATS.get(secondLimb.getId().toString());
        BowStats grip = LEGACY_STATS.get(largePlate.getId().toString());
        if (first == null || second == null || grip == null
                || !LEGACY_BOWSTRINGS.contains(bowstring.getId().toString())) {
            // Keep native TCon 3 stats for mixed or non-legacy material combinations.
            return;
        }

        var registry = MaterialRegistry.getInstance();
        var firstLimbStat = registry.getMaterialStats(firstLimb.getId(), LimbMaterialStats.ID);
        var secondLimbStat = registry.getMaterialStats(secondLimb.getId(), LimbMaterialStats.ID);
        var gripStat = registry.getMaterialStats(largePlate.getId(), GripMaterialStats.ID);
        var stringStat = registry.getMaterialStats(
                bowstring.getId(), StatlessMaterialStats.BOWSTRING.getType().getId());
        if (firstLimbStat.isEmpty() || secondLimbStat.isEmpty()
                || gripStat.isEmpty() || stringStat.isEmpty()) {
            return;
        }

        LimbMaterialStats firstData = (LimbMaterialStats)firstLimbStat.get();
        LimbMaterialStats secondData = (LimbMaterialStats)secondLimbStat.get();
        GripMaterialStats gripData = (GripMaterialStats)gripStat.get();

        float averageDrawSpeed = (first.drawSpeed() + second.drawSpeed()) / 2.0f;
        float averageRange = (first.range() + second.range()) / 2.0f;
        float averageBonusDamage = (first.bonusDamage() + second.bonusDamage()) / 2.0f;

        // TCon 2 draws over 30 ticks. TCon 3 uses a 20-tick base drawtime.
        float targetDrawSpeed = averageDrawSpeed * TCON3_DRAW_TIME / LEGACY_LONG_BOW_DRAW_TIME;
        float currentDrawSpeed = builder.getStat(ToolStats.DRAW_SPEED);
        ToolStats.DRAW_SPEED.add(builder, targetDrawSpeed - currentDrawSpeed);

        // TCon 2 launches at 5.5 * range. TCon 3 multiplies velocity by 3.
        float targetVelocity = LEGACY_LONG_BOW_SPEED / TCON3_ARROW_SPEED * averageRange;
        float currentVelocity = builder.getStat(ToolStats.VELOCITY);
        ToolStats.VELOCITY.add(builder, targetVelocity - currentVelocity);

        // TCon 2 uses a fixed base inaccuracy of 1.2; convert it to TCon 3 accuracy.
        float targetAccuracy = 1.0f / (1.0f + LEGACY_LONG_BOW_INACCURACY / 3.0f);
        ToolStats.ACCURACY.add(builder, targetAccuracy - builder.getStat(ToolStats.ACCURACY));

        // TCon 2 adds limb bonus damage to its 2.5 base, then applies 1.25x damage.
        float targetProjectileDamage = LEGACY_LONG_BOW_BASE_DAMAGE + averageBonusDamage;
        ToolStats.PROJECTILE_DAMAGE.add(builder,
                targetProjectileDamage - builder.getStat(ToolStats.PROJECTILE_DAMAGE));
        float currentDamageMultiplier = builder.getMultiplier(ToolStats.PROJECTILE_DAMAGE);
        if (currentDamageMultiplier > 0) {
            builder.multiplier(ToolStats.PROJECTILE_DAMAGE,
                    LEGACY_LONG_BOW_DAMAGE_MULTIPLIER / currentDamageMultiplier);
        }

        // TCon 2: (average head durability + one large-plate extra) * 1.4.
        // Remove TCon 3's two limb contributions, grip percentage, base 120,
        // local 1.5x multiplier, and global 1.5x multiplier.
        ToolStats.DURABILITY.percent(builder, -gripData.durability());
        ToolStats.DURABILITY.multiply(builder, 1.0f / TCON3_LONG_BOW_INTERNAL_DURABILITY_MULTIPLIER);
        ToolStats.DURABILITY.add(builder, -firstData.durability() - secondData.durability()
                - TCON3_LONG_BOW_BASE_DURABILITY);
        int averageHeadDurability = (first.headDurability() + second.headDurability()) / 2;
        // Let TCon 3's final integer stat read truncate the same 1.4 multiplication
        // that TCon 2 applied with compound assignment to its integer durability.
        ToolStats.DURABILITY.add(builder, averageHeadDurability + grip.extraDurability());

        float currentDurabilityMultiplier = builder.getMultiplier(ToolStats.DURABILITY);
        if (currentDurabilityMultiplier > 0) {
            builder.multiplier(ToolStats.DURABILITY,
                    LEGACY_LONG_BOW_DURABILITY_MULTIPLIER / currentDurabilityMultiplier);
        }
    }
}