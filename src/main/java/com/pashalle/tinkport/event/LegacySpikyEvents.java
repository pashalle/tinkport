package com.pashalle.tinkport.event;

import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import slimeknights.tconstruct.common.TinkerDamageTypes;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.tools.item.ModifiableItem;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

import com.pashalle.tinkport.modifier.LegacySpikyModifier;

/** Implements the 1.12 Spiky reflection while holding a Cactus-derived tool. */
public final class LegacySpikyEvents {
    private static final ModifierId LEGACY_SPIKY = new ModifierId("tinkport", "legacy_spiky");
    private static final ThreadLocal<Boolean> REFLECTING = ThreadLocal.withInitial(() -> false);

    @SubscribeEvent
    public void onLivingHurt(LivingHurtEvent event) {
        if (REFLECTING.get() || event.getEntity().level().isClientSide
                || event.getSource().is(DamageTypes.THORNS)
                || !(event.getEntity() instanceof Player player)
                || !(event.getSource().getEntity() instanceof LivingEntity attacker)
                || attacker == player || !attacker.isAlive()) {
            return;
        }

        ItemStack toolStack = findSpikyTool(player);
        if (toolStack.isEmpty()) {
            return;
        }

        // The old trait reflected its full actual tool damage while blocking,
        // and half while the player was otherwise taking damage.
        float reflectedDamage = (float)player.getAttributeValue(Attributes.ATTACK_DAMAGE);
        if (!player.isBlocking()) {
            reflectedDamage *= 0.5f;
        }
        if (reflectedDamage <= 0 || !Float.isFinite(reflectedDamage)) {
            return;
        }

        int oldInvulnerability = attacker.invulnerableTime;
        REFLECTING.set(true);
        try {
            attacker.invulnerableTime = 0;
            attacker.hurt(TinkerDamageTypes.source(attacker.level().registryAccess(),
                    TinkerDamageTypes.PIERCING, player, player), reflectedDamage);
            attacker.invulnerableTime = oldInvulnerability;
        } finally {
            attacker.invulnerableTime = oldInvulnerability;
            REFLECTING.set(false);
        }
    }

    private static ItemStack findSpikyTool(Player player) {
        ItemStack main = player.getMainHandItem();
        if (hasLegacySpiky(main)) {
            return main;
        }
        ItemStack off = player.getOffhandItem();
        return hasLegacySpiky(off) ? off : ItemStack.EMPTY;
    }

    private static boolean hasLegacySpiky(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() instanceof ModifiableItem
                && ToolStack.from(stack).getModifiers().getLevel(LEGACY_SPIKY) > 0;
    }
}
