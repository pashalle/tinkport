package com.pashalle.tinkport;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import slimeknights.tconstruct.library.tools.definition.ToolDefinition;
import slimeknights.tconstruct.library.tools.item.ranged.ModifiableBowItem;

/**
 * Standalone items restored from Tinkers' Construct 2.
 */
public final class TinkPortItems {
    private static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, TinkPort.MOD_ID);
    private static final ToolDefinition SHORTBOW_DEFINITION =
            ToolDefinition.create(new ResourceLocation(TinkPort.MOD_ID, "shortbow"));

    public static final RegistryObject<ModifiableBowItem> SHORTBOW =
            ITEMS.register("shortbow", () -> new ModifiableBowItem(
                    new Item.Properties(), SHORTBOW_DEFINITION, true));

    public static final RegistryObject<Item> BLUE_SLIME_LEAVES =
            ITEMS.register("blue_slime_leaves", () -> new BlockItem(TinkPortBlocks.BLUE_SLIME_LEAVES.get(), new Item.Properties()));
    public static final RegistryObject<Item> ORANGE_SLIME_LEAVES =
            ITEMS.register("orange_slime_leaves", () -> new BlockItem(TinkPortBlocks.ORANGE_SLIME_LEAVES.get(), new Item.Properties()));
    public static final RegistryObject<Item> PURPLE_SLIME_LEAVES =
            ITEMS.register("purple_slime_leaves", () -> new BlockItem(TinkPortBlocks.PURPLE_SLIME_LEAVES.get(), new Item.Properties()));
    public static final RegistryObject<Item> BLUE_SLIME_SAPLING =
            ITEMS.register("blue_slime_sapling", () -> new BlockItem(TinkPortBlocks.BLUE_SLIME_SAPLING.get(), new Item.Properties()));
    public static final RegistryObject<Item> ORANGE_SLIME_SAPLING =
            ITEMS.register("orange_slime_sapling", () -> new BlockItem(TinkPortBlocks.ORANGE_SLIME_SAPLING.get(), new Item.Properties()));
    public static final RegistryObject<Item> PURPLE_SLIME_SAPLING =
            ITEMS.register("purple_slime_sapling", () -> new BlockItem(TinkPortBlocks.PURPLE_SLIME_SAPLING.get(), new Item.Properties()));

    public static final RegistryObject<Item> MOSS =
            ITEMS.register("moss", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> MENDING_MOSS =
            ITEMS.register("mending_moss", () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> LEGACY_SILKY_CLOTH =
            ITEMS.register("legacy_silky_cloth", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> LEGACY_SILKY_JEWEL =
            ITEMS.register("legacy_silky_jewel", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> LEGACY_CREATIVE_MODIFIER =
            ITEMS.register("legacy_creative_modifier", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> LEGACY_CONSECRATED_SOIL =
            ITEMS.register("legacy_consecrated_soil", () -> new Item(new Item.Properties()));

    private TinkPortItems() {}

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }
}
