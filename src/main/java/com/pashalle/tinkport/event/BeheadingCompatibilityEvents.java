package com.pashalle.tinkport.event;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import slimeknights.tconstruct.library.recipe.modifiers.severing.SeveringRecipe;
import slimeknights.tconstruct.library.recipe.modifiers.severing.SeveringRecipeCache;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.tools.TinkerModifiers;
import slimeknights.tconstruct.tools.entity.ToolProjectile;
import slimeknights.tconstruct.tools.recipe.severing.PlayerBeheadingRecipe;

import java.util.List;

/**
 * Restores TCon 2's keepInventory player-head drop special case.
 *
 * TCon 3 already implements ordinary beheading through its severing modifier
 * and player_beheading recipe. This adapter only handles the case where
 * keepInventory suppresses the normal loot path entirely.
 */
public final class BeheadingCompatibilityEvents {
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onPlayerDeathWithKeepInventory(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof Player player) || player.level().isClientSide
                || !player.level().getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY)) {
            return;
        }

        int level = getSeveringLevel(event.getSource());
        if (level <= 0 || player.level().random.nextInt(10) >= level) {
            return;
        }

        List<SeveringRecipe> recipes = SeveringRecipeCache.findRecipe(
                player.level().getRecipeManager(), player.getType());
        for (SeveringRecipe recipe : recipes) {
            if (recipe instanceof PlayerBeheadingRecipe) {
                ItemStack head = recipe.getOutput(player);
                if (!head.isEmpty()) {
                    player.spawnAtLocation(head);
                }
                return;
            }
        }
    }

    /**
     * Prefer the tool stored on a Tinkers projectile, then fall back to the
     * attacker's main-hand tool, matching the order of the old modifier.
     */
    private static int getSeveringLevel(DamageSource source) {
        Entity direct = source.getDirectEntity();
        if (direct instanceof ToolProjectile projectile) {
            int level = getLevel(projectile.getDisplayTool());
            if (level > 0) {
                return level;
            }
        }

        Entity attacker = source.getEntity();
        if (attacker instanceof LivingEntity living) {
            return getLevel(living.getMainHandItem());
        }
        return 0;
    }

    private static int getLevel(ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof IModifiable)) {
            return 0;
        }
        ToolStack tool = ToolStack.from(stack);
        return tool.getModifiers().getLevel(TinkerModifiers.severing.getId());
    }
}
