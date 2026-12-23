package com.pashalle.tinkport;

import com.pashalle.tinkport.modifier.EmbossmentModifier;
import net.minecraftforge.eventbus.api.IEventBus;
import slimeknights.tconstruct.library.modifiers.util.ModifierDeferredRegister;
import slimeknights.tconstruct.library.modifiers.util.StaticModifier;

/**
 * Tinkers' Construct modifier registrations owned by TinkPort.
 */
public final class TinkPortModifiers {
    private static final ModifierDeferredRegister MODIFIERS =
            ModifierDeferredRegister.create(TinkPort.MOD_ID);

    public static final StaticModifier<EmbossmentModifier> EMBOSSMENT =
            MODIFIERS.register("embossment", EmbossmentModifier::new);

    private TinkPortModifiers() {}

    public static void register(IEventBus modEventBus) {
        MODIFIERS.register(modEventBus);
    }
}
