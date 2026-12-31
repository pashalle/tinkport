package com.pashalle.tinkport;

import com.pashalle.tinkport.modifier.EmbossmentModifier;
import com.pashalle.tinkport.modifier.FortifyModifier;
import com.pashalle.tinkport.modifier.LegacyAquadynamicModifier;
import com.pashalle.tinkport.modifier.LegacyAridiculousModifier;
import com.pashalle.tinkport.modifier.LegacyBaneOfArthropodsModifier;
import com.pashalle.tinkport.modifier.LegacyBlastingModifier;
import com.pashalle.tinkport.modifier.LegacyCheapskateModifier;
import com.pashalle.tinkport.modifier.LegacyCrudeModifier;
import com.pashalle.tinkport.modifier.LegacyBreakableModifier;
import com.pashalle.tinkport.modifier.LegacyHoveringModifier;
import com.pashalle.tinkport.modifier.LegacyEndspeedModifier;
import com.pashalle.tinkport.modifier.LegacySplittingModifier;
import com.pashalle.tinkport.modifier.LegacyAlienModifier;
import com.pashalle.tinkport.modifier.LegacyEnderferenceModifier;
import com.pashalle.tinkport.modifier.LegacyShockingModifier;
import com.pashalle.tinkport.modifier.LegacyWritableModifier;
import com.pashalle.tinkport.modifier.LegacyTastyModifier;
import com.pashalle.tinkport.modifier.LegacyMagneticModifier;
import com.pashalle.tinkport.modifier.LegacyMomentumModifier;
import com.pashalle.tinkport.modifier.LegacyUnnaturalModifier;
import com.pashalle.tinkport.modifier.LegacySplinteringModifier;
import com.pashalle.tinkport.modifier.LegacyInsatiableModifier;
import com.pashalle.tinkport.modifier.LegacyColdbloodedModifier;
import com.pashalle.tinkport.modifier.LegacyCreativeModifier;
import com.pashalle.tinkport.modifier.LegacyDepthdiggerModifier;
import com.pashalle.tinkport.modifier.LegacyCheapModifier;
import com.pashalle.tinkport.modifier.LegacyDenseModifier;
import com.pashalle.tinkport.modifier.LegacyDuritosModifier;
import com.pashalle.tinkport.modifier.LegacyEcologicalModifier;
import com.pashalle.tinkport.modifier.LegacyHeavyModifier;
import com.pashalle.tinkport.modifier.LegacyPoisonousModifier;
import com.pashalle.tinkport.modifier.LegacySuperheatModifier;
import com.pashalle.tinkport.modifier.LegacyBaconliciousModifier;
import com.pashalle.tinkport.modifier.LegacyBowStatsModifier;
import com.pashalle.tinkport.modifier.LegacyArrowShaftModifier;
import com.pashalle.tinkport.modifier.LegacyArrowHeadModifier;
import com.pashalle.tinkport.modifier.LegacyPetramorModifier;
import com.pashalle.tinkport.modifier.LegacyStiffModifier;
import com.pashalle.tinkport.modifier.LegacyEstablishedModifier;
import com.pashalle.tinkport.modifier.LegacyFlammableModifier;
import com.pashalle.tinkport.modifier.LegacyCrumblingModifier;
import com.pashalle.tinkport.modifier.LegacyStoneboundModifier;
import com.pashalle.tinkport.modifier.LegacyJaggedModifier;
import com.pashalle.tinkport.modifier.LegacyLightweightModifier;
import com.pashalle.tinkport.modifier.LegacyDiamondModifier;
import com.pashalle.tinkport.modifier.LegacyEmeraldModifier;
import com.pashalle.tinkport.modifier.LegacyFieryModifier;
import com.pashalle.tinkport.modifier.LegacyFreezingModifier;
import com.pashalle.tinkport.modifier.LegacyPricklyModifier;
import com.pashalle.tinkport.modifier.LegacySplintersModifier;
import com.pashalle.tinkport.modifier.LegacySqueakyModifier;
import com.pashalle.tinkport.modifier.LegacySlimeyGreenModifier;
import com.pashalle.tinkport.modifier.LegacySlimeyBlueModifier;
import com.pashalle.tinkport.modifier.LegacySpikyModifier;
import com.pashalle.tinkport.modifier.LegacyFinsModifier;
import com.pashalle.tinkport.modifier.LegacyFletchingModifier;
import com.pashalle.tinkport.modifier.LegacyFracturedModifier;
import com.pashalle.tinkport.modifier.LegacyGlowingModifier;
import com.pashalle.tinkport.modifier.LegacyHasteModifier;
import com.pashalle.tinkport.modifier.LegacyHellishModifier;
import com.pashalle.tinkport.modifier.LegacyHolyModifier;
import com.pashalle.tinkport.modifier.LegacyKnockbackModifier;
import com.pashalle.tinkport.modifier.LegacyLuckModifier;
import com.pashalle.tinkport.modifier.LegacyNecroticModifier;
import com.pashalle.tinkport.modifier.LegacyReinforcedModifier;
import com.pashalle.tinkport.modifier.LegacySharpnessModifier;
import com.pashalle.tinkport.modifier.LegacyShulkingModifier;
import com.pashalle.tinkport.modifier.LegacySilktouchModifier;
import com.pashalle.tinkport.modifier.LegacySmiteModifier;
import com.pashalle.tinkport.modifier.LegacySoulboundModifier;
import com.pashalle.tinkport.modifier.MendingMossModifier;
import com.pashalle.tinkport.modifier.WebbedModifier;
import net.minecraftforge.eventbus.api.IEventBus;
import slimeknights.tconstruct.library.modifiers.util.ModifierDeferredRegister;
import slimeknights.tconstruct.library.modifiers.util.StaticModifier;
import slimeknights.tconstruct.library.modifiers.util.DynamicModifier;

/** Registrations for TinkPort's restored TCon 2 modifiers. */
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
    public static final StaticModifier<LegacySmiteModifier> LEGACY_SMITE =
            MODIFIERS.register("legacy_smite", LegacySmiteModifier::new);
    public static final StaticModifier<LegacyKnockbackModifier> LEGACY_KNOCKBACK =
            MODIFIERS.register("legacy_knockback", LegacyKnockbackModifier::new);
    public static final StaticModifier<LegacyLuckModifier> LEGACY_LUCK =
            MODIFIERS.register("legacy_luck", LegacyLuckModifier::new);
    public static final StaticModifier<LegacyReinforcedModifier> LEGACY_REINFORCED =
            MODIFIERS.register("legacy_reinforced", LegacyReinforcedModifier::new);
    public static final StaticModifier<LegacySharpnessModifier> LEGACY_SHARPNESS =
            MODIFIERS.register("legacy_sharpness", LegacySharpnessModifier::new);
    public static final StaticModifier<LegacyFieryModifier> LEGACY_FIERY =
            MODIFIERS.register("legacy_fiery", LegacyFieryModifier::new);
    public static final StaticModifier<LegacyDiamondModifier> LEGACY_DIAMOND =
            MODIFIERS.register("legacy_diamond", LegacyDiamondModifier::new);
    public static final StaticModifier<LegacyEmeraldModifier> LEGACY_EMERALD =
            MODIFIERS.register("legacy_emerald", LegacyEmeraldModifier::new);
    public static final StaticModifier<LegacyHasteModifier> LEGACY_HASTE =
            MODIFIERS.register("legacy_haste", LegacyHasteModifier::new);
    public static final StaticModifier<LegacySoulboundModifier> LEGACY_SOULBOUND =
            MODIFIERS.register("legacy_soulbound", LegacySoulboundModifier::new);
    public static final StaticModifier<LegacySilktouchModifier> LEGACY_SILKTOUCH =
            MODIFIERS.register("legacy_silktouch", LegacySilktouchModifier::new);
    public static final StaticModifier<LegacyBlastingModifier> LEGACY_BLASTING =
            MODIFIERS.register("legacy_blasting", LegacyBlastingModifier::new);
    public static final StaticModifier<LegacyCreativeModifier> LEGACY_CREATIVE =
            MODIFIERS.register("legacy_creative", LegacyCreativeModifier::new);
    public static final StaticModifier<LegacyBowStatsModifier> LEGACY_BOW_STATS =
            MODIFIERS.register("legacy_bow_stats", LegacyBowStatsModifier::new);
    public static final StaticModifier<LegacyArrowShaftModifier> LEGACY_ARROW_SHAFT =
            MODIFIERS.register("legacy_arrow_shaft", LegacyArrowShaftModifier::new);
    public static final StaticModifier<LegacyArrowHeadModifier> LEGACY_ARROW_HEAD =
            MODIFIERS.register("legacy_arrow_head", LegacyArrowHeadModifier::new);
    public static final StaticModifier<LegacyFinsModifier> LEGACY_FINS =
            MODIFIERS.register("legacy_fins", LegacyFinsModifier::new);
    public static final StaticModifier<LegacyFletchingModifier> LEGACY_FLETCHING_FEATHER =
            MODIFIERS.register("legacy_fletching_feather",
                    () -> new LegacyFletchingModifier(1.0f, 1.0f));
    public static final StaticModifier<LegacyFletchingModifier> LEGACY_FLETCHING_LEAVES =
            MODIFIERS.register("legacy_fletching_leaves",
                    () -> new LegacyFletchingModifier(0.5f, 1.5f));
    public static final StaticModifier<LegacyFletchingModifier> LEGACY_FLETCHING_SLIMELEAF =
            MODIFIERS.register("legacy_fletching_slimeleaf",
                    () -> new LegacyFletchingModifier(0.8f, 1.25f));
    public static final StaticModifier<LegacyBreakableModifier> LEGACY_BREAKABLE =
            MODIFIERS.register("legacy_breakable", LegacyBreakableModifier::new);

    // Datapack-defined traits used by the restored Ardite and Sponge material stats.
    public static final DynamicModifier LEGACY_ARDITE_HANDLE_DURABILITY =
            MODIFIERS.registerDynamic("legacy_ardite_handle_durability");
    public static final DynamicModifier LEGACY_ARDITE_EXTRA_DURABILITY =
            MODIFIERS.registerDynamic("legacy_ardite_extra_durability");
    public static final DynamicModifier LEGACY_SPONGE_HANDLE_DURABILITY =
            MODIFIERS.registerDynamic("legacy_sponge_handle_durability");
    public static final DynamicModifier LEGACY_SPONGE_EXTRA_DURABILITY =
            MODIFIERS.registerDynamic("legacy_sponge_extra_durability");
    // Handle and binding durability compensation for restored legacy melee materials.
    public static final DynamicModifier LEGACY_OBSIDIAN_HANDLE_DURABILITY =
            MODIFIERS.registerDynamic("legacy_obsidian_handle_durability");
    public static final DynamicModifier LEGACY_OBSIDIAN_EXTRA_DURABILITY =
            MODIFIERS.registerDynamic("legacy_obsidian_extra_durability");
    public static final DynamicModifier LEGACY_PRISMARINE_HANDLE_DURABILITY =
            MODIFIERS.registerDynamic("legacy_prismarine_handle_durability");
    public static final DynamicModifier LEGACY_PRISMARINE_EXTRA_DURABILITY =
            MODIFIERS.registerDynamic("legacy_prismarine_extra_durability");
    public static final DynamicModifier LEGACY_MAGMA_HANDLE_DURABILITY =
            MODIFIERS.registerDynamic("legacy_magma_handle_durability");
    public static final DynamicModifier LEGACY_MAGMA_EXTRA_DURABILITY =
            MODIFIERS.registerDynamic("legacy_magma_extra_durability");
    public static final DynamicModifier LEGACY_EARTHSLIME_HANDLE_DURABILITY =
            MODIFIERS.registerDynamic("legacy_earthslime_handle_durability");
    public static final DynamicModifier LEGACY_EARTHSLIME_EXTRA_DURABILITY =
            MODIFIERS.registerDynamic("legacy_earthslime_extra_durability");
    public static final DynamicModifier LEGACY_SKYSLIME_HANDLE_DURABILITY =
            MODIFIERS.registerDynamic("legacy_skyslime_handle_durability");
    public static final DynamicModifier LEGACY_SKYSLIME_EXTRA_DURABILITY =
            MODIFIERS.registerDynamic("legacy_skyslime_extra_durability");
    public static final DynamicModifier LEGACY_BLAZEWOOD_HANDLE_DURABILITY =
            MODIFIERS.registerDynamic("legacy_blazewood_handle_durability");
    public static final DynamicModifier LEGACY_BLAZEWOOD_EXTRA_DURABILITY =
            MODIFIERS.registerDynamic("legacy_blazewood_extra_durability");
    // Legacy material durability adapters for restored 1.12 stat triplets.
    public static final DynamicModifier LEGACY_WOOD_HANDLE_DURABILITY =
            MODIFIERS.registerDynamic("legacy_wood_handle_durability");
    public static final DynamicModifier LEGACY_WOOD_EXTRA_DURABILITY =
            MODIFIERS.registerDynamic("legacy_wood_extra_durability");
    public static final DynamicModifier LEGACY_ROCK_HANDLE_DURABILITY =
            MODIFIERS.registerDynamic("legacy_rock_handle_durability");
    public static final DynamicModifier LEGACY_ROCK_EXTRA_DURABILITY =
            MODIFIERS.registerDynamic("legacy_rock_extra_durability");
    public static final DynamicModifier LEGACY_FLINT_HANDLE_DURABILITY =
            MODIFIERS.registerDynamic("legacy_flint_handle_durability");
    public static final DynamicModifier LEGACY_FLINT_EXTRA_DURABILITY =
            MODIFIERS.registerDynamic("legacy_flint_extra_durability");
    public static final DynamicModifier LEGACY_CACTUS_HANDLE_DURABILITY =
            MODIFIERS.registerDynamic("legacy_cactus_handle_durability");
    public static final DynamicModifier LEGACY_CACTUS_EXTRA_DURABILITY =
            MODIFIERS.registerDynamic("legacy_cactus_extra_durability");
    public static final DynamicModifier LEGACY_BONE_HANDLE_DURABILITY =
            MODIFIERS.registerDynamic("legacy_bone_handle_durability");
    public static final DynamicModifier LEGACY_BONE_EXTRA_DURABILITY =
            MODIFIERS.registerDynamic("legacy_bone_extra_durability");
    public static final DynamicModifier LEGACY_WHITESTONE_HANDLE_DURABILITY =
            MODIFIERS.registerDynamic("legacy_whitestone_handle_durability");
    public static final DynamicModifier LEGACY_WHITESTONE_EXTRA_DURABILITY =
            MODIFIERS.registerDynamic("legacy_whitestone_extra_durability");
    public static final DynamicModifier LEGACY_PAPER_HANDLE_DURABILITY =
            MODIFIERS.registerDynamic("legacy_paper_handle_durability");
    public static final DynamicModifier LEGACY_PAPER_EXTRA_DURABILITY =
            MODIFIERS.registerDynamic("legacy_paper_extra_durability");
    public static final DynamicModifier LEGACY_KNIGHTSLIME_HANDLE_DURABILITY =
            MODIFIERS.registerDynamic("legacy_knightslime_handle_durability");
    public static final DynamicModifier LEGACY_KNIGHTSLIME_EXTRA_DURABILITY =
            MODIFIERS.registerDynamic("legacy_knightslime_extra_durability");
    public static final DynamicModifier LEGACY_SCORCHED_STONE_HANDLE_DURABILITY =
            MODIFIERS.registerDynamic("legacy_scorched_stone_handle_durability");
    public static final DynamicModifier LEGACY_SCORCHED_STONE_EXTRA_DURABILITY =
            MODIFIERS.registerDynamic("legacy_scorched_stone_extra_durability");
    public static final DynamicModifier LEGACY_COBALT_HANDLE_DURABILITY =
            MODIFIERS.registerDynamic("legacy_cobalt_handle_durability");
    public static final DynamicModifier LEGACY_COBALT_EXTRA_DURABILITY =
            MODIFIERS.registerDynamic("legacy_cobalt_extra_durability");
    public static final DynamicModifier LEGACY_MANYULLYN_HANDLE_DURABILITY =
            MODIFIERS.registerDynamic("legacy_manyullyn_handle_durability");
    public static final DynamicModifier LEGACY_MANYULLYN_EXTRA_DURABILITY =
            MODIFIERS.registerDynamic("legacy_manyullyn_extra_durability");
    public static final DynamicModifier LEGACY_IRON_HANDLE_DURABILITY =
            MODIFIERS.registerDynamic("legacy_iron_handle_durability");
    public static final DynamicModifier LEGACY_IRON_EXTRA_DURABILITY =
            MODIFIERS.registerDynamic("legacy_iron_extra_durability");
    public static final DynamicModifier LEGACY_PIG_IRON_HANDLE_DURABILITY =
            MODIFIERS.registerDynamic("legacy_pig_iron_handle_durability");
    public static final DynamicModifier LEGACY_PIG_IRON_EXTRA_DURABILITY =
            MODIFIERS.registerDynamic("legacy_pig_iron_extra_durability");
    public static final DynamicModifier LEGACY_COPPER_HANDLE_DURABILITY =
            MODIFIERS.registerDynamic("legacy_copper_handle_durability");
    public static final DynamicModifier LEGACY_COPPER_EXTRA_DURABILITY =
            MODIFIERS.registerDynamic("legacy_copper_extra_durability");
    public static final DynamicModifier LEGACY_BRONZE_HANDLE_DURABILITY =
            MODIFIERS.registerDynamic("legacy_bronze_handle_durability");
    public static final DynamicModifier LEGACY_BRONZE_EXTRA_DURABILITY =
            MODIFIERS.registerDynamic("legacy_bronze_extra_durability");
    public static final DynamicModifier LEGACY_LEAD_HANDLE_DURABILITY =
            MODIFIERS.registerDynamic("legacy_lead_handle_durability");
    public static final DynamicModifier LEGACY_LEAD_EXTRA_DURABILITY =
            MODIFIERS.registerDynamic("legacy_lead_extra_durability");
    public static final DynamicModifier LEGACY_SILVER_HANDLE_DURABILITY =
            MODIFIERS.registerDynamic("legacy_silver_handle_durability");
    public static final DynamicModifier LEGACY_SILVER_EXTRA_DURABILITY =
            MODIFIERS.registerDynamic("legacy_silver_extra_durability");
    public static final DynamicModifier LEGACY_ELECTRUM_HANDLE_DURABILITY =
            MODIFIERS.registerDynamic("legacy_electrum_handle_durability");
    public static final DynamicModifier LEGACY_ELECTRUM_EXTRA_DURABILITY =
            MODIFIERS.registerDynamic("legacy_electrum_extra_durability");
    public static final DynamicModifier LEGACY_STEEL_HANDLE_DURABILITY =
            MODIFIERS.registerDynamic("legacy_steel_handle_durability");
    public static final DynamicModifier LEGACY_STEEL_EXTRA_DURABILITY =
            MODIFIERS.registerDynamic("legacy_steel_extra_durability");
    public static final StaticModifier<LegacyHoveringModifier> LEGACY_HOVERING =
            MODIFIERS.register("legacy_hovering", LegacyHoveringModifier::new);
    public static final StaticModifier<LegacyEndspeedModifier> LEGACY_ENDSPEED =
            MODIFIERS.register("legacy_endspeed", LegacyEndspeedModifier::new);
    public static final StaticModifier<LegacySplittingModifier> LEGACY_SPLITTING =
            MODIFIERS.register("legacy_splitting", LegacySplittingModifier::new);
    public static final StaticModifier<LegacyAlienModifier> LEGACY_ALIEN =
            MODIFIERS.register("legacy_alien", LegacyAlienModifier::new);
    public static final StaticModifier<LegacyEnderferenceModifier> LEGACY_ENDERFERENCE =
            MODIFIERS.register("legacy_enderference", LegacyEnderferenceModifier::new);
    public static final StaticModifier<LegacyShockingModifier> LEGACY_SHOCKING =
            MODIFIERS.register("legacy_shocking", LegacyShockingModifier::new);

    public static final StaticModifier<LegacyAquadynamicModifier> LEGACY_AQUADYNAMIC =
            MODIFIERS.register("legacy_aquadynamic", LegacyAquadynamicModifier::new);
    public static final StaticModifier<LegacyAridiculousModifier> LEGACY_ARIDICULOUS =
            MODIFIERS.register("legacy_aridiculous", LegacyAridiculousModifier::new);
    public static final StaticModifier<LegacyColdbloodedModifier> LEGACY_COLDBLOODED =
            MODIFIERS.register("legacy_coldblooded", LegacyColdbloodedModifier::new);
    public static final StaticModifier<LegacyCheapskateModifier> LEGACY_CHEAPSKATE =
            MODIFIERS.register("legacy_cheapskate", LegacyCheapskateModifier::new);
    public static final StaticModifier<LegacyCrudeModifier> LEGACY_CRUDE =
            MODIFIERS.register("legacy_crude", LegacyCrudeModifier::new);
    public static final StaticModifier<LegacyWritableModifier> LEGACY_WRITABLE =
            MODIFIERS.register("legacy_writable", LegacyWritableModifier::new);
    public static final StaticModifier<LegacyTastyModifier> LEGACY_TASTY =
            MODIFIERS.register("legacy_tasty", LegacyTastyModifier::new);
    public static final StaticModifier<LegacyMagneticModifier> LEGACY_MAGNETIC =
            MODIFIERS.register("legacy_magnetic", LegacyMagneticModifier::new);
    public static final StaticModifier<LegacyMomentumModifier> LEGACY_MOMENTUM =
            MODIFIERS.register("legacy_momentum", LegacyMomentumModifier::new);
    public static final StaticModifier<LegacyInsatiableModifier> LEGACY_INSATIABLE =
            MODIFIERS.register("legacy_insatiable", LegacyInsatiableModifier::new);
    public static final StaticModifier<LegacyUnnaturalModifier> LEGACY_UNNATURAL =
            MODIFIERS.register("legacy_unnatural", LegacyUnnaturalModifier::new);
    public static final StaticModifier<LegacySplinteringModifier> LEGACY_SPLINTERING =
            MODIFIERS.register("legacy_splintering", LegacySplinteringModifier::new);
    public static final StaticModifier<LegacyFracturedModifier> LEGACY_FRACTURED =
            MODIFIERS.register("legacy_fractured", LegacyFracturedModifier::new);
    public static final StaticModifier<LegacyDepthdiggerModifier> LEGACY_DEPTHDIGGER =
            MODIFIERS.register("legacy_depthdigger", LegacyDepthdiggerModifier::new);
    public static final StaticModifier<LegacyCheapModifier> LEGACY_CHEAP =
            MODIFIERS.register("legacy_cheap", LegacyCheapModifier::new);
    public static final StaticModifier<LegacyDenseModifier> LEGACY_DENSE =
            MODIFIERS.register("legacy_dense", LegacyDenseModifier::new);
    public static final StaticModifier<LegacyDuritosModifier> LEGACY_DURITOS =
            MODIFIERS.register("legacy_duritos", LegacyDuritosModifier::new);
    public static final StaticModifier<LegacyCrumblingModifier> LEGACY_CRUMBLING =
            MODIFIERS.register("legacy_crumbling", LegacyCrumblingModifier::new);
    public static final StaticModifier<LegacyStoneboundModifier> LEGACY_STONEBOUND =
            MODIFIERS.register("legacy_stonebound", LegacyStoneboundModifier::new);
    public static final StaticModifier<LegacyJaggedModifier> LEGACY_JAGGED =
            MODIFIERS.register("legacy_jagged", LegacyJaggedModifier::new);
    public static final StaticModifier<LegacyLightweightModifier> LEGACY_LIGHTWEIGHT =
            MODIFIERS.register("legacy_lightweight", LegacyLightweightModifier::new);
    public static final StaticModifier<LegacyEcologicalModifier> LEGACY_ECOLOGICAL =
            MODIFIERS.register("legacy_ecological", LegacyEcologicalModifier::new);
    public static final StaticModifier<LegacyHeavyModifier> LEGACY_HEAVY =
            MODIFIERS.register("legacy_heavy", LegacyHeavyModifier::new);
    public static final StaticModifier<LegacyPoisonousModifier> LEGACY_POISONOUS =
            MODIFIERS.register("legacy_poisonous", LegacyPoisonousModifier::new);
    public static final StaticModifier<LegacySuperheatModifier> LEGACY_SUPERHEAT =
            MODIFIERS.register("legacy_superheat", LegacySuperheatModifier::new);
    public static final StaticModifier<LegacyFreezingModifier> LEGACY_FREEZING =
            MODIFIERS.register("legacy_freezing", LegacyFreezingModifier::new);
    public static final StaticModifier<LegacyPricklyModifier> LEGACY_PRICKLY =
            MODIFIERS.register("legacy_prickly", LegacyPricklyModifier::new);
    public static final StaticModifier<LegacySplintersModifier> LEGACY_SPLINTERS =
            MODIFIERS.register("legacy_splinters", LegacySplintersModifier::new);
    public static final StaticModifier<LegacySqueakyModifier> LEGACY_SQUEAKY =
            MODIFIERS.register("legacy_squeaky", LegacySqueakyModifier::new);

    public static final StaticModifier<LegacySlimeyGreenModifier> LEGACY_SLIMEY_GREEN =
            MODIFIERS.register("legacy_slimey_green", LegacySlimeyGreenModifier::new);
    public static final StaticModifier<LegacySlimeyBlueModifier> LEGACY_SLIMEY_BLUE =
            MODIFIERS.register("legacy_slimey_blue", LegacySlimeyBlueModifier::new);
    public static final StaticModifier<LegacySpikyModifier> LEGACY_SPIKY =
            MODIFIERS.register("legacy_spiky", LegacySpikyModifier::new);
    public static final StaticModifier<LegacyBaconliciousModifier> LEGACY_BACONLICIOUS =
            MODIFIERS.register("legacy_baconlicious", LegacyBaconliciousModifier::new);
    public static final StaticModifier<LegacyPetramorModifier> LEGACY_PETRAMOR =
            MODIFIERS.register("legacy_petramor", LegacyPetramorModifier::new);
    public static final StaticModifier<LegacyStiffModifier> LEGACY_STIFF =
            MODIFIERS.register("legacy_stiff", LegacyStiffModifier::new);
    public static final StaticModifier<LegacyEstablishedModifier> LEGACY_ESTABLISHED =
            MODIFIERS.register("legacy_established", LegacyEstablishedModifier::new);
    public static final StaticModifier<LegacyFlammableModifier> LEGACY_FLAMMABLE =
            MODIFIERS.register("legacy_flammable", LegacyFlammableModifier::new);
    public static final StaticModifier<LegacyHellishModifier> LEGACY_HELLISH =
            MODIFIERS.register("legacy_hellish", LegacyHellishModifier::new);
    public static final StaticModifier<LegacyHolyModifier> LEGACY_HOLY =
            MODIFIERS.register("legacy_holy", LegacyHolyModifier::new);

    public static final StaticModifier<MendingMossModifier> MENDING_MOSS =
            MODIFIERS.register("mending_moss", MendingMossModifier::new);
    public static final StaticModifier<WebbedModifier> WEBBED =
            MODIFIERS.register("webbed", WebbedModifier::new);

    private TinkPortModifiers() {}

    public static void register(IEventBus modEventBus) {
        MODIFIERS.register(modEventBus);
    }
}
