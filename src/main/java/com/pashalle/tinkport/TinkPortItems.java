package com.pashalle.tinkport;

import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Standalone items restored from Tinkers' Construct 2.
 */
public final class TinkPortItems {
    private static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, TinkPort.MOD_ID);

    public static final RegistryObject<Item> MOSS =
            ITEMS.register("moss", () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> MENDING_MOSS =
            ITEMS.register("mending_moss", () -> new Item(new Item.Properties()));

    private TinkPortItems() {}

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }
}
