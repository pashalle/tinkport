package com.pashalle.tinkport.event;

import com.pashalle.tinkport.TinkPortModifiers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.tools.helper.ToolDamageUtil;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.shared.TinkerCommons;

/**
 * Restores TCon 2's selected-tool light placement. This is deliberately
 * separate from TCon 3's "glowing" right-click modifier: the old behavior
 * periodically placed a temporary light around the holder in darkness.
 */
public final class LegacyGlowingEvents {
    private static final int MAX_LIGHT_LEVEL = 7;

    @SubscribeEvent
    public void onLivingTick(LivingEvent.LivingTickEvent event) {
        LivingEntity holder = event.getEntity();
        Level level = holder.level();
        if (level.isClientSide) {
            return;
        }

        ItemStack stack = holder.getMainHandItem();
        if (stack.isEmpty() || !stack.is(TinkerTags.Items.MODIFIABLE)) {
            return;
        }

        ToolStack tool = ToolStack.from(stack);
        if (tool.isBroken()
                || tool.getModifiers().getLevel(TinkPortModifiers.LEGACY_GLOWING.getId()) <= 0) {
            return;
        }

        BlockPos origin = holder.blockPosition();
        if (level.getMaxLocalRawBrightness(origin) > MAX_LIGHT_LEVEL) {
            return;
        }

        // Preserve the legacy search order: feet, head, north, east, south,
        // west, then below. The old block helper tries alternate faces.
        BlockPos[] candidates = {
                origin,
                origin.above(),
                origin.north(),
                origin.east(),
                origin.south(),
                origin.west(),
                origin.below()
        };

        for (BlockPos candidate : candidates) {
            Direction face = Direction.values()[level.random.nextInt(Direction.values().length)];
            if (TinkerCommons.glowBlock.get().addGlow(level, candidate, face)) {
                // The original modifier did not damage creative players' tools.
                if (!(holder instanceof Player player) || !player.getAbilities().instabuild) {
                    ToolDamageUtil.damage(tool, 1, holder, stack,
                            TinkPortModifiers.LEGACY_GLOWING.getId());
                }
                return;
            }
        }
    }
}
