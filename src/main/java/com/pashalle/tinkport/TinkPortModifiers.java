package com.pashalle.tinkport;

import com.pashalle.tinkport.modifier.EmbossmentModifier;
import net.minecraftforge.eventbus.api.IEventBus;
import com.pashalle.tinkport.modifier.WebbedModifier;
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

    /** Data-driven port of the TCon 2 Webbed modifier. */
    public static final StaticModifier<WebbedModifier> WEBBED =
            MODIFIERS.register("webbed", WebbedModifier::new);

    private TinkPortModifiers() {}

    public static void register(IEventBus modEventBus) {
        MODIFIERS.register(modEventBus);
    }
}
