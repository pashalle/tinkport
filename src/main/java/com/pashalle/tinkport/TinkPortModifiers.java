package com.pashalle.tinkport;

import com.pashalle.tinkport.modifier.EmbossmentModifier;
import com.pashalle.tinkport.modifier.FortifyModifier;
import com.pashalle.tinkport.modifier.LegacyBaneOfArthropodsModifier;\nimport com.pashalle.tinkport.modifier.LegacyFieryModifier;\nimport com.pashalle.tinkport.modifier.LegacyDiamondModifier;\nimport com.pashalle.tinkport.modifier.LegacyHasteModifier;\nimport com.pashalle.tinkport.modifier.LegacySoulboundModifier;\nimport com.pashalle.tinkport.modifier.LegacySilktouchModifier;\nimport com.pashalle.tinkport.modifier.LegacyBlastingModifier;\nimport com.pashalle.tinkport.modifier.LegacyCreativeModifier;\nimport com.pashalle.tinkport.modifier.LegacyFinsModifier;\nimport com.pashalle.tinkport.modifier.LegacyEmeraldModifier;
import com.pashalle.tinkport.modifier.LegacyNecroticModifier;\nimport com.pashalle.tinkport.modifier.LegacyReinforcedModifier;\nimport com.pashalle.tinkport.modifier.LegacySharpnessModifier;\nimport com.pashalle.tinkport.modifier.LegacyKnockbackModifier;
import com.pashalle.tinkport.modifier.LegacyShulkingModifier;
import com.pashalle.tinkport.modifier.LegacyGlowingModifier;
import com.pashalle.tinkport.modifier.MendingMossModifier;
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

    public static final StaticModifier<FortifyModifier> FORTIFY =
            MODIFIERS.register("fortify", FortifyModifier::new);

    public static final StaticModifier<LegacyShulkingModifier> LEGACY_SHULKING =
            MODIFIERS.register("legacy_shulking", LegacyShulkingModifier::new);

    public static final StaticModifier<LegacyGlowingModifier> LEGACY_GLOWING =
            MODIFIERS.register("legacy_glowing", LegacyGlowingModifier::new);

    public static final StaticModifier<LegacyNecroticModifier> LEGACY_NECROTIC =
            MODIFIERS.register("legacy_necrotic", LegacyNecroticModifier::new);

    public static final StaticModifier<LegacyBaneOfArthropodsModifier> LEGACY_BANE_OF_ARTHROPODS =
            MODIFIERS.register("legacy_bane_of_arthropods", LegacyBaneOfArthropodsModifier::new);

    public static final StaticModifier<MendingMossModifier> MENDING_MOSS =
            MODIFIERS.register("mending_moss", MendingMossModifier::new);

    /** Data-driven port of the TCon 2 Webbed modifier. */
    public static final StaticModifier<WebbedModifier> WEBBED =
            MODIFIERS.register("webbed", WebbedModifier::new);

    private TinkPortModifiers() {}

    public static void register(IEventBus modEventBus) {
        MODIFIERS.register(modEventBus);
    }
}
