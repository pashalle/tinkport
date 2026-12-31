package com.pashalle.tinkport;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import slimeknights.tconstruct.world.block.FoliageType;
import slimeknights.tconstruct.world.block.SlimeSaplingBlock;

/** Registry for the legacy three-colour slime foliage. */
public final class TinkPortBlocks {
    private static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, TinkPort.MOD_ID);

    public static final RegistryObject<LegacySlimeLeavesBlock> BLUE_SLIME_LEAVES =
            BLOCKS.register("blue_slime_leaves", () -> new LegacySlimeLeavesBlock(
                    leavesProperties(FoliageType.SKY), FoliageType.SKY));
    public static final RegistryObject<LegacySlimeLeavesBlock> ORANGE_SLIME_LEAVES =
            BLOCKS.register("orange_slime_leaves", () -> new LegacySlimeLeavesBlock(
                    leavesProperties(FoliageType.ICHOR), FoliageType.ICHOR));
    public static final RegistryObject<LegacySlimeLeavesBlock> PURPLE_SLIME_LEAVES =
            BLOCKS.register("purple_slime_leaves", () -> new LegacySlimeLeavesBlock(
                    leavesProperties(FoliageType.ENDER), FoliageType.ENDER));

    public static final RegistryObject<SlimeSaplingBlock> BLUE_SLIME_SAPLING =
            BLOCKS.register("blue_slime_sapling", () -> new SlimeSaplingBlock(
                    new LegacySlimeTreeGrower("blue_slime_tree"), FoliageType.SKY,
                    saplingProperties(FoliageType.SKY)));
    public static final RegistryObject<SlimeSaplingBlock> ORANGE_SLIME_SAPLING =
            BLOCKS.register("orange_slime_sapling", () -> new SlimeSaplingBlock(
                    new LegacySlimeTreeGrower("orange_slime_tree"), FoliageType.ICHOR,
                    saplingProperties(FoliageType.ICHOR)));
    public static final RegistryObject<SlimeSaplingBlock> PURPLE_SLIME_SAPLING =
            BLOCKS.register("purple_slime_sapling", () -> new SlimeSaplingBlock(
                    new LegacySlimeTreeGrower("purple_slime_tree"), FoliageType.ENDER,
                    saplingProperties(FoliageType.ENDER)));

    private TinkPortBlocks() {}

    private static BlockBehaviour.Properties leavesProperties(FoliageType type) {
        return BlockBehaviour.Properties.copy(Blocks.OAK_LEAVES)
                .mapColor(type.getMapColor())
                .strength(1.0F)
                .randomTicks()
                .noOcclusion()
                .isValidSpawn((state, level, pos, entityType) -> false)
                .isSuffocating((state, level, pos) -> false)
                .isViewBlocking((state, level, pos) -> false)
                .pushReaction(PushReaction.DESTROY)
                .isRedstoneConductor((state, level, pos) -> false);
    }

    private static BlockBehaviour.Properties saplingProperties(FoliageType type) {
        return BlockBehaviour.Properties.of()
                .mapColor(type.getMapColor())
                .sound(type.isNether() ? SoundType.FUNGUS : SoundType.GRASS)
                .instabreak()
                .noCollission()
                .pushReaction(PushReaction.DESTROY)
                .randomTicks();
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
    }
}
