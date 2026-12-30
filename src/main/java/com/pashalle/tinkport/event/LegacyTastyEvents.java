package com.pashalle.tinkport.event;

import com.pashalle.tinkport.TinkPortModifiers;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import slimeknights.tconstruct.library.tools.helper.ToolDamageUtil;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.library.tools.stat.ToolStats;

import java.util.Random;

/** Restores TCon 2 Tasty's passive random nibbling while the tool is selected. */
public final class LegacyTastyEvents {
    private static final Random RANDOM = new Random();

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide) {
            return;
        }
        Player player = event.player;
        ItemStack stack = player.getMainHandItem();
        if (stack.isEmpty() || !stack.isDamageableItem()
                || !ToolStack.from(stack).getModifiers().getLevel(TinkPortModifiers.LEGACY_TASTY.get().getId()).equals(1)) {
            return;
        }

        FoodData food = player.getFoodData();
        if (!food.needsFood()) {
            return;
        }

        float chance = 0.01f;
        if (player.getHealth() < player.getMaxHealth()) {
            chance += 0.02f;
        }
        if (food.getFoodLevel() <= 10) {
            chance += (10 - food.getFoodLevel()) * 0.0025f;
            chance -= food.getSaturationLevel() * 0.005f;
        }
        if (RANDOM.nextFloat() >= chance) {
            return;
        }

        var tool = ToolStack.from(stack);
        int durability = tool.getStats().getInt(ToolStats.DURABILITY);
        if (tool.isBroken() || durability - tool.getDamage() < 5) {
            return;
        }

        food.eat(1, 0.0f);
        player.level().playSound(null, player.blockPosition(), SoundEvents.GENERIC_EAT,
                SoundSource.PLAYERS, 0.8f, 1.0f);
        ToolDamageUtil.damage(tool, 5, player, stack);
    }
}
