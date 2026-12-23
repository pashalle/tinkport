package com.pashalle.tinkport;

import com.pashalle.tinkport.recipe.EmbossmentRecipe;
import com.pashalle.tinkport.recipe.FortifyRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import slimeknights.mantle.recipe.helper.SimpleRecipeSerializer;

/**
 * Custom recipe serializers for features that cannot be represented by the
 * stock data-driven Tinkers' Construct modifier recipe format.
 */
public final class TinkPortRecipes {
    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, TinkPort.MOD_ID);

    public static final RegistryObject<RecipeSerializer<FortifyRecipe>> FORTIFY =
            SERIALIZERS.register("fortify", () -> new SimpleRecipeSerializer<>(FortifyRecipe::new));

    public static final RegistryObject<RecipeSerializer<EmbossmentRecipe>> EMBOSSMENT =
            SERIALIZERS.register("embossment", () -> new SimpleRecipeSerializer<>(EmbossmentRecipe::new));

    private TinkPortRecipes() {}

    public static void register(IEventBus modEventBus) {
        SERIALIZERS.register(modEventBus);
    }
}
