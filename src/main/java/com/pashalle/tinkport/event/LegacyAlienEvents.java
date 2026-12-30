package com.pashalle.tinkport.event;

import com.pashalle.tinkport.TinkPortModifiers;
import com.pashalle.tinkport.modifier.LegacyAlienModifier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.common.util.FakePlayer;
import slimeknights.tconstruct.library.tools.item.ModifiableItem;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

import java.util.ArrayList;
import java.util.List;

/** Server-side 72-tick distributor for the legacy Alien material trait. */
public final class LegacyAlienEvents {
    private static final ResourceLocation POOL_DURABILITY = new ResourceLocation("tinkport", "legacy_alien_pool_durability");
    private static final ResourceLocation POOL_SPEED = new ResourceLocation("tinkport", "legacy_alien_pool_speed");
    private static final ResourceLocation POOL_ATTACK = new ResourceLocation("tinkport", "legacy_alien_pool_attack");

    @SubscribeEvent
    public void onLivingTick(LivingEvent.LivingTickEvent event) {
        LivingEntity living = event.getEntity();
        if (living.level().isClientSide || living instanceof FakePlayer || living.tickCount % 72 != 0) {
            return;
        }

        for (ItemStack stack : inventoryStacks(living)) {
            if (stack.isEmpty() || !(stack.getItem() instanceof ModifiableItem)
                    || stack == living.getUseItem()) {
                continue;
            }
            ToolStack tool = ToolStack.from(stack);
            if (tool.getModifierLevel(TinkPortModifiers.LEGACY_ALIEN.get()) <= 0) {
                continue;
            }
            distributeOne(tool, living);
        }
    }

    private static List<ItemStack> inventoryStacks(LivingEntity living) {
        List<ItemStack> stacks = new ArrayList<>();
        if (living instanceof Player player) {
            stacks.addAll(player.getInventory().items);
            stacks.addAll(player.getInventory().armor);
            stacks.addAll(player.getInventory().offhand);
        } else {
            living.getHandSlots().forEach(stacks::add);
            living.getArmorSlots().forEach(stacks::add);
        }
        return stacks;
    }

    private static void distributeOne(ToolStack tool, LivingEntity living) {
        var data = tool.getPersistentData();
        if (!data.contains(POOL_DURABILITY)) {
            int durability = 0;
            int speed = 0;
            int attack = 0;
            for (int i = 0; i < 800; i++) {
                switch (living.getRandom().nextInt(3)) {
                    case 0 -> durability++;
                    case 1 -> speed++;
                    default -> attack++;
                }
            }
            data.putInt(POOL_DURABILITY, durability);
            data.putInt(POOL_SPEED, speed);
            data.putInt(POOL_ATTACK, attack);
        }

        boolean changed = false;
        int applied;
        if (living.tickCount % (72 * 3) == 0) {
            applied = data.getInt(LegacyAlienModifier.APPLIED_ATTACK);
            if (applied < data.getInt(POOL_ATTACK)) {
                data.putInt(LegacyAlienModifier.APPLIED_ATTACK, applied + 1);
                changed = true;
            }
        } else if (living.tickCount % (72 * 2) == 0) {
            applied = data.getInt(LegacyAlienModifier.APPLIED_SPEED);
            if (applied < data.getInt(POOL_SPEED)) {
                data.putInt(LegacyAlienModifier.APPLIED_SPEED, applied + 1);
                changed = true;
            }
        } else {
            applied = data.getInt(LegacyAlienModifier.APPLIED_DURABILITY);
            if (applied < data.getInt(POOL_DURABILITY)) {
                data.putInt(LegacyAlienModifier.APPLIED_DURABILITY, applied + 1);
                changed = true;
            }
        }

        if (changed) {
            tool.rebuildStats();
        }
    }
}
