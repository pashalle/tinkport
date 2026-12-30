package com.pashalle.tinkport.event;

import com.pashalle.tinkport.TinkPortModifiers;
import com.pashalle.tinkport.modifier.LegacyShockingModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

/** Restores Shocking's five-tick movement-charge update. */
public final class LegacyShockingEvents {
    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide) {
            return;
        }
        Player player = event.player;
        if (player.tickCount % 5 != 0) {
            return;
        }
        ItemStack stack = player.getMainHandItem();
        if (stack.isEmpty() || player.isUsingItem() && player.getUseItem() != stack) {
            return;
        }
        ToolStack tool = ToolStack.from(stack);
        if (tool.getModifierLevel(TinkPortModifiers.LEGACY_SHOCKING.get()) <= 0) {
            return;
        }
        if (tool.getPersistentData().getFloat(LegacyShockingModifier.CHARGE) >= 100.0f) {
            return;
        }

        double x = player.getX();
        double y = player.getY();
        double z = player.getZ();
        double dx = x - tool.getPersistentData().getDouble(LegacyShockingModifier.LAST_X);
        double dy = y - tool.getPersistentData().getDouble(LegacyShockingModifier.LAST_Y);
        double dz = z - tool.getPersistentData().getDouble(LegacyShockingModifier.LAST_Z);
        double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (distance < 0.1d) {
            return;
        }
        distance = Math.min(distance, 5.0d);
        float charge = tool.getPersistentData().getFloat(LegacyShockingModifier.CHARGE);
        tool.getPersistentData().putFloat(LegacyShockingModifier.CHARGE,
                charge + (float)(distance * 2.0d));
        tool.getPersistentData().putDouble(LegacyShockingModifier.LAST_X, x);
        tool.getPersistentData().putDouble(LegacyShockingModifier.LAST_Y, y);
        tool.getPersistentData().putDouble(LegacyShockingModifier.LAST_Z, z);
        if (charge < 100.0f && charge + distance * 2.0d >= 100.0d) {
            player.level().playSound(null, player.blockPosition(), slimeknights.tconstruct.common.Sounds.CHARGED.getSound(),
                    player.getSoundSource(), 0.8f, 0.8f + player.getRandom().nextFloat() * 0.2f);
        }
    }
}
