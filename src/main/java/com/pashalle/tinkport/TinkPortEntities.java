package com.pashalle.tinkport;

import com.pashalle.tinkport.modifier.LegacyBlueSlimeEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.monster.Monster;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Entity registrations for legacy Tinkers' Construct mobs. */
public final class TinkPortEntities {
    private static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, TinkPort.MOD_ID);

    public static final RegistryObject<EntityType<LegacyBlueSlimeEntity>> LEGACY_BLUE_SLIME =
            ENTITY_TYPES.register("legacy_blue_slime", () ->
                    EntityType.Builder.of(LegacyBlueSlimeEntity::new, MobCategory.MONSTER)
                            .sized(2.04F, 2.04F)
                            .clientTrackingRange(10)
                            .build("tinkport:legacy_blue_slime"));

    private TinkPortEntities() {}

    public static void register(IEventBus modEventBus) {
        ENTITY_TYPES.register(modEventBus);
        modEventBus.addListener(TinkPortEntities::registerAttributes);
    }

    private static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(LEGACY_BLUE_SLIME.get(), Monster.createMonsterAttributes().build());
    }
}
