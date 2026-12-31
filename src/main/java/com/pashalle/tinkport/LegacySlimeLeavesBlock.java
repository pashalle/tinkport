package com.pashalle.tinkport;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import slimeknights.tconstruct.world.block.FoliageType;
import slimeknights.tconstruct.world.block.SlimeLeavesBlock;

/** Restores the decay-only slime-ball drops of Tinkers' Construct 2 slime leaves. */
public class LegacySlimeLeavesBlock extends SlimeLeavesBlock {
    private static final ResourceLocation SKY_SLIME_BALL =
            new ResourceLocation("tconstruct", "sky_slime_ball");
    private static final ResourceLocation ENDER_SLIME_BALL =
            new ResourceLocation("tconstruct", "ender_slime_ball");

    public LegacySlimeLeavesBlock(Properties properties, FoliageType foliageType) {
        super(properties, foliageType);
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        boolean isDecaying = state.getValue(BlockStateProperties.DISTANCE) == 7
                && !state.getValue(BlockStateProperties.PERSISTENT);
        if (isDecaying && random.nextInt(200) == 0) {
            Item drop = switch (getFoliageType()) {
                case SKY -> random.nextInt(3) == 0
                        ? BuiltInRegistries.ITEM.get(SKY_SLIME_BALL) : Items.SLIME_BALL;
                case ENDER -> BuiltInRegistries.ITEM.get(ENDER_SLIME_BALL);
                case ICHOR, EARTH, BLOOD -> Items.AIR;
            };
            if (drop != Items.AIR) {
                popResource(level, pos, new ItemStack(drop));
            }
        }
        super.randomTick(state, level, pos, random);
    }
}
