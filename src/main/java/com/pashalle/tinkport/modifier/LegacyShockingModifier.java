package com.pashalle.tinkport.modifier;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.common.Sounds;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeHitModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.mining.BlockBreakModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap.Builder;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.context.ToolHarvestContext;
import slimeknights.tconstruct.library.tools.helper.ToolAttackUtil;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

public final class LegacyShockingModifier extends Modifier implements MeleeHitModifierHook, BlockBreakModifierHook {
    public static final ResourceLocation CHARGE = TConstruct.getResource("legacy_shocking_charge");
    public static final ResourceLocation LAST_X = TConstruct.getResource("legacy_shocking_x");
    public static final ResourceLocation LAST_Y = TConstruct.getResource("legacy_shocking_y");
    public static final ResourceLocation LAST_Z = TConstruct.getResource("legacy_shocking_z");

    @Override
    protected void registerHooks(Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.MELEE_HIT, ModifierHooks.BLOCK_BREAK);
    }

    private static float charge(IToolStackView tool) {
        return tool.getPersistentData().getFloat(CHARGE);
    }

    private static void addCharge(IToolStackView tool, LivingEntity holder, float amount) {
        float old = charge(tool);
        if (old >= 100.0f || amount <= 0.0f) {
            return;
        }
        float next = old + amount;
        tool.getPersistentData().putFloat(CHARGE, next);
        if (old < 100.0f && next >= 100.0f && holder instanceof Player player) {
            player.level().playSound(null, player.blockPosition(), Sounds.CHARGED.getSound(),
                    player.getSoundSource(), 0.8f, 0.8f + player.getRandom().nextFloat() * 0.2f);
        }
    }

    private static void discharge(IToolStackView tool, LivingEntity holder) {
        tool.getPersistentData().putFloat(CHARGE, 0.0f);
        holder.level().playSound(null, holder.blockPosition(), Sounds.DISCHARGE.getSound(),
                holder.getSoundSource(), 1.0f, 1.0f);
    }

    @Override
    public float beforeMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context,
                               float damage, float baseKnockback, float knockback) {
        LivingEntity attacker = context.getAttacker();
        if (!(attacker instanceof Player player)) {
            return knockback;
        }
        LivingEntity target = context.getLivingTarget();
        if (charge(tool) >= 100.0f) {
            if (target != null && ToolAttackUtil.attackEntitySecondary(
                    attacker.damageSources().lightningBolt(), 5.0f, target, target, true)) {
                discharge(tool, attacker);
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 50, 5));
            }
        } else {
            addCharge(tool, attacker, 15.0f * context.getCooldown());
        }
        return knockback;
    }

    @Override
    public void afterBlockBreak(IToolStackView tool, ModifierEntry modifier, ToolHarvestContext context, int harvested) {
        LivingEntity holder = context.getLiving();
        addCharge(tool, holder, 15.0f);
        if (charge(tool) >= 100.0f) {
            discharge(tool, holder);
            holder.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 50, 2));
        }
    }
}
