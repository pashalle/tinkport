package com.pashalle.tinkport.event;

import com.pashalle.tinkport.TinkPortItems;
import com.pashalle.tinkport.TinkPortModifiers;
import com.pashalle.tinkport.modifier.MendingMossModifier;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.LongTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.PlayerXpEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.tools.helper.ToolDamageUtil;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

public final class MendingMossEvents {
    private static final int CONVERSION_LEVEL_COST = 10;
    private static final long REPAIR_DELAY_TICKS = 20L * 7L + 10L;

    /**
     * Stores XP from an orb in the player's main-hand and then off-hand tool,
     * matching the order used by the 1.12 implementation.
     *
     * Forge 1.20.1 exposes the orb value as read-only on PickupXp. If only part
     * of an orb is stored, the original orb is replaced with a new orb holding
     * the unconsumed remainder.
     */
    @SubscribeEvent
    public void onPickupXp(PlayerXpEvent.PickupXp event) {
        Player player = event.getEntity();
        if (player.level().isClientSide) {
            return;
        }

        ExperienceOrb orb = event.getOrb();
        int originalValue = orb.getValue();
        int remaining = originalValue;
        remaining -= storeXp(player.getMainHandItem(), remaining);
        if (remaining > 0) {
            remaining -= storeXp(player.getOffhandItem(), remaining);
        }

        if (remaining == originalValue) {
            return;
        }

        event.setCanceled(true);
        if (remaining > 0) {
            ExperienceOrb remainder = new ExperienceOrb(
                    player.level(), orb.getX(), orb.getY(), orb.getZ(), remaining);
            remainder.setDeltaMovement(orb.getDeltaMovement());
            player.level().addFreshEntity(remainder);
        }
        orb.discard();
    }

    /**
     * Mirrors Item#onUpdate from TCon 2: all player hotbar slots and offhand,
     * or both held slots for non-player living entities, are eligible.
     */
    @SubscribeEvent
    public void onLivingTick(LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();
        Level level = entity.level();
        if (level.isClientSide) {
            return;
        }

        long gameTime = level.getGameTime();
        if (entity instanceof Player player) {
            for (int slot = 0; slot < 9; slot++) {
                repairHeldTool(player.getInventory().getItem(slot), entity, gameTime);
            }
            repairHeldTool(player.getOffhandItem(), entity, gameTime);
        } else {
            repairHeldTool(entity.getMainHandItem(), entity, gameTime);
            repairHeldTool(entity.getOffhandItem(), entity, gameTime);
        }
    }

    /**
     * Right-clicking a block that provides enchanting power converts one Moss
     * into Mending Moss at the original 10-player-level cost.
     */
    @SubscribeEvent
    public void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        ItemStack held = event.getItemStack();
        if (held.isEmpty() || !held.is(TinkPortItems.MOSS.get())) {
            return;
        }

        Player player = event.getEntity();
        Level level = player.level();
        if (level.isClientSide) {
            return;
        }

        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);
        if (state.getEnchantPowerBonus(level, pos) < 1.0f) {
            return;
        }

        if (player.experienceLevel < CONVERSION_LEVEL_COST) {
            player.displayClientMessage(
                    net.minecraft.network.chat.Component.translatable(
                            "message.tinkport.mending_moss.not_enough_levels",
                            CONVERSION_LEVEL_COST),
                    true);
            return;
        }

        held.shrink(1);
        player.giveExperienceLevels(-CONVERSION_LEVEL_COST);
        ItemStack reward = new ItemStack(TinkPortItems.MENDING_MOSS.get());
        if (!player.getInventory().add(reward) && !reward.isEmpty()) {
            player.drop(reward, false);
        }
        level.playSound(null, player.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP,
                SoundSource.PLAYERS, 1.0f, 1.0f);

        event.setUseBlock(Event.Result.DENY);
        event.setUseItem(Event.Result.DENY);
        event.setCanceled(true);
    }

    private static int storeXp(ItemStack stack, int amount) {
        if (amount <= 0 || stack.isEmpty() || !stack.is(TinkerTags.Items.MODIFIABLE)) {
            return 0;
        }

        ToolStack tool = ToolStack.from(stack);
        int level = tool.getModifiers().getLevel(TinkPortModifiers.MENDING_MOSS.getId());
        if (level <= 0) {
            return 0;
        }

        int stored = tool.getPersistentData().getInt(MendingMossModifier.STORED_XP);
        int maxStored = maxStoredXp(level);
        int accepted = Math.min(amount, Math.max(0, maxStored - stored));
        if (accepted > 0) {
            tool.getPersistentData().putInt(MendingMossModifier.STORED_XP, stored + accepted);
        }
        return accepted;
    }

    private static int maxStoredXp(int level) {
        int max = 100;
        for (int i = 1; i < level; i++) {
            max *= 3;
        }
        return max;
    }

    private static void repairHeldTool(ItemStack stack, LivingEntity holder, long gameTime) {
        if (stack.isEmpty() || !stack.is(TinkerTags.Items.MODIFIABLE)) {
            return;
        }

        ToolStack tool = ToolStack.from(stack);
        int level = tool.getModifiers().getLevel(TinkPortModifiers.MENDING_MOSS.getId());
        if (level <= 0 || tool.isBroken() || tool.getDamage() <= 0) {
            return;
        }

        int stored = tool.getPersistentData().getInt(MendingMossModifier.STORED_XP);
        long lastHeal = tool.getPersistentData().get(MendingMossModifier.LAST_HEAL, net.minecraft.nbt.CompoundTag::getLong);
        if (stored <= 0 || gameTime - lastHeal <= REPAIR_DELAY_TICKS) {
            return;
        }

        tool.getPersistentData().putInt(MendingMossModifier.STORED_XP, stored - 1);
        tool.getPersistentData().put(MendingMossModifier.LAST_HEAL, LongTag.valueOf(gameTime));
        ToolDamageUtil.repair(tool, 2 + level);
    }
}
