package com.pashalle.tinkport;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.grower.AbstractTreeGrower;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;

/** Resolves a legacy slime sapling to its configured 1.20.1 tree feature. */
public final class LegacySlimeTreeGrower extends AbstractTreeGrower {
    private final ResourceKey<ConfiguredFeature<?, ?>> configuredFeature;

    public LegacySlimeTreeGrower(String featurePath) {
        this.configuredFeature = ResourceKey.create(
                Registries.CONFIGURED_FEATURE, new ResourceLocation(TinkPort.MOD_ID, featurePath));
    }

    @Override
    protected ResourceKey<ConfiguredFeature<?, ?>> getConfiguredFeature(RandomSource random, boolean largeHive) {
        return configuredFeature;
    }
}
