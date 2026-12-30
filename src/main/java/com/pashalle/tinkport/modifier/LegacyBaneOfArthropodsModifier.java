package com.pashalle.tinkport.modifier;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeDamageModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap.Builder;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

/** Restores TCon 2's progress-scaled bonus damage against arthropods. */
public final class LegacyBaneOfArthropodsModifier extends Modifier implements MeleeDamageModifierHook {
    private static final int ITEMS_PER_LEVEL = 24;
    private static final float DAMAGE_PER_ITEM = 7.0f / ITEMS_PER_LEVEL;

    @Override
    protected void registerHooks(Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.MELEE_DAMAGE, ModifierHooks.MONSTER_MELEE_DAMAGE);
    }

    private static int getTotalProgress(ModifierEntry modifier) {
        if (modifier.getNeeded() > 0) {
            return modifier.intEffectiveLevel() * ITEMS_PER_LEVEL + modifier.getAmount(0);
        }
        return modifier.getLevel() * ITEMS_PER_LEVEL;
    }

    @Override
    public float getMeleeDamage(IToolStackView tool, ModifierEntry modifier,
                                ToolAttackContext context, float baseDamage, float damage) {
        LivingEntity target = context.getLivingTarget();
        if (target != null && target.getMobType() == MobType.ARTHROPOD) {
            return damage + getTotalProgress(modifier) * DAMAGE_PER_ITEM;
        }
        return damage;
    }
}
