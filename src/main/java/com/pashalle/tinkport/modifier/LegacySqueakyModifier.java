package com.pashalle.tinkport.modifier;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import slimeknights.tconstruct.common.Sounds;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.modifiers.hook.behavior.EnchantmentModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.build.ValidateModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeDamageModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeHitModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.combat.MonsterMeleeHitModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap.Builder;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import javax.annotation.Nullable;
import java.util.Map;

/**
 * Restores Squeaky's Silk Touch, zero melee damage, toy squeak, and
 * incompatibilities with Luck, Silk Touch, Fortune, and Looting.
 */
public final class LegacySqueakyModifier extends Modifier implements EnchantmentModifierHook,
        ValidateModifierHook, MeleeDamageModifierHook, MeleeHitModifierHook,
        MonsterMeleeHitModifierHook.RedirectAfter {
    private static final ModifierId LEGACY_SILK_TOUCH =
            new ModifierId("tinkport", "legacy_silktouch");
    private static final ModifierId NATIVE_LUCK =
            new ModifierId("tconstruct", "luck");
    private static final ModifierId NATIVE_SILKY =
            new ModifierId("tconstruct", "silky");
    private static final ModifierId NATIVE_FORTUNE =
            new ModifierId("tconstruct", "fortune");
    private static final ModifierId NATIVE_LOOTING =
            new ModifierId("tconstruct", "looting");

    @Override
    protected void registerHooks(Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.ENCHANTMENTS, ModifierHooks.VALIDATE,
                ModifierHooks.MELEE_DAMAGE, ModifierHooks.MONSTER_MELEE_DAMAGE,
                ModifierHooks.MELEE_HIT, ModifierHooks.MONSTER_MELEE_HIT);
    }

    @Override
    public int getPriority() {
        // Run after ordinary enchantment providers so incompatible enchants are removed.
        return 0;
    }

    @Override
    public int updateEnchantmentLevel(IToolStackView tool, ModifierEntry modifier,
                                     Enchantment enchantment, int level) {
        if (enchantment == Enchantments.SILK_TOUCH) {
            return level + modifier.getLevel();
        }
        if (enchantment == Enchantments.BLOCK_FORTUNE
                || enchantment == Enchantments.MOB_LOOTING) {
            return 0;
        }
        return level;
    }

    @Override
    public void updateEnchantments(IToolStackView tool, ModifierEntry modifier,
                                   Map<Enchantment,Integer> enchantments) {
        EnchantmentModifierHook.addEnchantment(
                enchantments, Enchantments.SILK_TOUCH, modifier.getLevel());
        enchantments.remove(Enchantments.BLOCK_FORTUNE);
        enchantments.remove(Enchantments.MOB_LOOTING);
    }

    @Nullable
    @Override
    public Component validate(IToolStackView tool, ModifierEntry modifier) {
        ModifierId[] incompatible = {
                LegacyLuckModifier.ID,
                NATIVE_LUCK,
                LEGACY_SILK_TOUCH,
                NATIVE_SILKY,
                NATIVE_FORTUNE,
                NATIVE_LOOTING
        };
        for (ModifierId id : incompatible) {
            ModifierEntry existing = tool.getModifier(id);
            if (existing.getLevel() > 0 && !existing.getId().equals(modifier.getId())) {
                return Component.translatable(
                        "modifier.tinkport.legacy_squeaky.error.incompatible",
                        existing.getDisplayName());
            }
        }
        return null;
    }

    @Override
    public float getMeleeDamage(IToolStackView tool, ModifierEntry modifier,
                                ToolAttackContext context, float baseDamage, float damage) {
        return 0.0f;
    }

    @Override
    public void afterMeleeHit(IToolStackView tool, ModifierEntry modifier,
                              ToolAttackContext context, float damageDealt) {
        squeak(context.getAttacker());
    }

    @Override
    public void failedMeleeHit(IToolStackView tool, ModifierEntry modifier,
                               ToolAttackContext context, float damageAttempted) {
        squeak(context.getAttacker());
    }

    private static void squeak(LivingEntity attacker) {
        attacker.playSound(Sounds.TOY_SQUEAK.getSound(), 1.0f,
                0.8f + Modifier.RANDOM.nextFloat() * 0.4f);
    }
}