package com.pashalle.tinkport.modifier;

import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import slimeknights.tconstruct.common.Sounds;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.behavior.EnchantmentModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeDamageModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeHitModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.combat.MonsterMeleeHitModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap.Builder;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

/** Restores Squeaky's Silk Touch, zero melee damage, and toy squeak. */
public final class LegacySqueakyModifier extends Modifier implements EnchantmentModifierHook.SingleEnchantment,
        MeleeDamageModifierHook, MeleeHitModifierHook, MonsterMeleeHitModifierHook.RedirectAfter {
    @Override
    protected void registerHooks(Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.ENCHANTMENTS, ModifierHooks.MELEE_DAMAGE,
                ModifierHooks.MONSTER_MELEE_DAMAGE, ModifierHooks.MELEE_HIT, ModifierHooks.MONSTER_MELEE_HIT);
    }

    @Override
    public Enchantment getEnchantment(IToolStackView tool, ModifierEntry modifier) {
        return Enchantments.SILK_TOUCH;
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
