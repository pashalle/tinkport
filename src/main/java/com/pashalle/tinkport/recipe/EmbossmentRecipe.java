package com.pashalle.tinkport.recipe;

import com.pashalle.tinkport.TinkPort;
import com.pashalle.tinkport.TinkPortModifiers;
import com.pashalle.tinkport.TinkPortRecipes;
import com.pashalle.tinkport.modifier.EmbossmentModifier;
import net.minecraft.core.BuiltInRegistries;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import slimeknights.tconstruct.library.materials.MaterialRegistry;
import slimeknights.tconstruct.library.materials.definition.MaterialId;
import slimeknights.tconstruct.library.materials.definition.MaterialVariantId;
import slimeknights.tconstruct.library.materials.stats.MaterialStatsId;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierManager;
import slimeknights.tconstruct.library.recipe.RecipeResult;
import slimeknights.tconstruct.library.recipe.TinkerRecipeTypes;
import slimeknights.tconstruct.library.recipe.tinkerstation.IMutableTinkerStationContainer;
import slimeknights.tconstruct.library.recipe.tinkerstation.ITinkerStationContainer;
import slimeknights.tconstruct.library.recipe.tinkerstation.ITinkerStationRecipe;
import slimeknights.tconstruct.library.tools.definition.module.material.ToolPartsHook;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.LazyToolStack;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.library.tools.part.IToolPart;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * TCon 2 embossment recipe ported to the TCon 3 Tinker Station.
 *
 * Inputs are the selected tool part, the corresponding material's legacy
 * green/blue/magma crystal equivalents (earth/sky/ichor crystals in TCon 3),
 * and a gold block. One of each input is consumed.
 */
public final class EmbossmentRecipe implements ITinkerStationRecipe {
    private static final ResourceLocation EARTH_CRYSTAL =
            new ResourceLocation("tconstruct", "earth_slime_crystal");
    private static final ResourceLocation SKY_CRYSTAL =
            new ResourceLocation("tconstruct", "sky_slime_crystal");
    private static final ResourceLocation ICHOR_CRYSTAL =
            new ResourceLocation("tconstruct", "ichor_slime_crystal");

    private static final ResourceLocation FORBIDDEN_ENCHANTMENTS =
            new ResourceLocation(TinkPort.MOD_ID, "embossment_forbidden_enchantments");

    private final ResourceLocation id;

    public EmbossmentRecipe(ResourceLocation id) {
        this.id = id;
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return TinkPortRecipes.EMBOSSMENT.get();
    }

    @Override
    public boolean matches(ITinkerStationContainer inventory, Level level) {
        return findInputs(inventory) != null;
    }

    @Override
    public RecipeResult<LazyToolStack> getValidatedResult(ITinkerStationContainer inventory,
                                                           RegistryAccess access) {
        EmbossmentInputs inputs = findInputs(inventory);
        if (inputs == null) {
            return RecipeResult.pass();
        }

        ToolStack tool = ToolStack.copyFrom(inventory.getTinkerableStack());
        if (tool.getUpgrades().getLevel(TinkPortModifiers.EMBOSSMENT.getId()) > 0) {
            return RecipeResult.failure(
                    "modifier.tinkport.embossment.error.already_embossed");
        }

        // Preserve the selected material/part-stat pairing before adding the
        // wrapper modifier, because adding a modifier rebuilds the tool.
        tool.getPersistentData().putString(EmbossmentModifier.MATERIAL_KEY, inputs.material().toString());
        tool.getPersistentData().putString(EmbossmentModifier.STATS_KEY, inputs.stats().toString());

        // Preserve TCon 2's enchantment compatibility check through data tags.
        TagKey<Enchantment> enchantmentConflicts = TagKey.create(
                Registries.ENCHANTMENT,
                FORBIDDEN_ENCHANTMENTS);
        for (ModifierEntry trait : inputs.traits()) {
            TagKey<Enchantment> traitConflicts = TagKey.create(
                    Registries.ENCHANTMENT,
                    new ResourceLocation(TinkPort.MOD_ID,
                            "embossment_enchantment_conflicts/"
                                    + trait.getId().getNamespace() + "/" + trait.getId().getPath()));
            for (Enchantment enchantment : EnchantmentHelper.getEnchantments(inventory.getTinkerableStack()).keySet()) {
                if (enchantment.builtInRegistryHolder().is(enchantmentConflicts)
                        || enchantment.builtInRegistryHolder().is(traitConflicts)) {
                    return RecipeResult.failure(
                            "modifier.tinkport.embossment.error.incompatible_enchantment",
                            enchantment.getFullname(1));
                }
            }
        }

        tool.addModifier(TinkPortModifiers.EMBOSSMENT.getId(), 1);
        Component validationError = tool.tryValidate();
        if (validationError != null) {
            return RecipeResult.failure(validationError);
        }

        return ITinkerStationRecipe.success(tool, inventory);
    }

    @Override
    public void updateInputs(LazyToolStack result, IMutableTinkerStationContainer inventory,
                             boolean isServer) {
        EmbossmentInputs inputs = findInputs(inventory);
        if (inputs == null) {
            return;
        }
        for (int slot : inputs.consumedSlots()) {
            inventory.shrinkInput(slot, 1);
        }
    }

    private static ItemStack registeredItem(ResourceLocation id) {
        return BuiltInRegistries.ITEM.getOptional(id)
                .map(item -> new ItemStack(item))
                .orElse(ItemStack.EMPTY);
    }

    @Nullable
    private static EmbossmentInputs findInputs(ITinkerStationContainer inventory) {
        ItemStack toolStack = inventory.getTinkerableStack();
        if (toolStack.isEmpty() || !(toolStack.getItem() instanceof IModifiable modifiable)) {
            return null;
        }

        List<IToolPart> toolParts = ToolPartsHook.parts(modifiable.getToolDefinition());
        if (toolParts.isEmpty()) {
            return null;
        }

        ItemStack earthCrystal = registeredItem(EARTH_CRYSTAL);
        ItemStack skyCrystal = registeredItem(SKY_CRYSTAL);
        ItemStack ichorCrystal = registeredItem(ICHOR_CRYSTAL);
        if (earthCrystal.isEmpty() || skyCrystal.isEmpty() || ichorCrystal.isEmpty()) {
            return null;
        }

        int partSlot = -1;
        int earthSlot = -1;
        int skySlot = -1;
        int ichorSlot = -1;
        int goldSlot = -1;
        IToolPart selectedPart = null;
        MaterialId selectedMaterial = null;
        MaterialStatsId selectedStats = null;

        for (int slot = 0; slot < inventory.getInputCount(); slot++) {
            ItemStack input = inventory.getInput(slot);
            if (input.isEmpty()) {
                continue;
            }

            if (input.getItem() instanceof IToolPart part) {
                if (partSlot >= 0 || !toolParts.contains(part)) {
                    return null;
                }
                MaterialVariantId variant = part.getMaterial(input);
                MaterialId material = variant.getId();
                MaterialStatsId stats = part.getStatType();
                if (material.equals(MaterialId.UNKNOWN)
                        || MaterialRegistry.getInstance().getMaterialStats(material, stats).isEmpty()) {
                    return null;
                }
                selectedPart = part;
                selectedMaterial = material;
                selectedStats = stats;
                partSlot = slot;
            } else if (input.is(earthCrystal.getItem())) {
                if (earthSlot >= 0) return null;
                earthSlot = slot;
            } else if (input.is(skyCrystal.getItem())) {
                if (skySlot >= 0) return null;
                skySlot = slot;
            } else if (input.is(ichorCrystal.getItem())) {
                if (ichorSlot >= 0) return null;
                ichorSlot = slot;
            } else if (input.is(Items.GOLD_BLOCK)) {
                if (goldSlot >= 0) return null;
                goldSlot = slot;
            } else {
                return null;
            }
        }

        if (partSlot < 0 || earthSlot < 0 || skySlot < 0 || ichorSlot < 0 || goldSlot < 0
                || selectedPart == null || selectedMaterial == null || selectedStats == null) {
            return null;
        }

        List<ModifierEntry> traits = MaterialRegistry.getInstance().getTraits(selectedMaterial, selectedStats);
        if (traits.isEmpty()) {
            return null;
        }

        List<Integer> consumed = new ArrayList<>(5);
        consumed.add(partSlot);
        consumed.add(earthSlot);
        consumed.add(skySlot);
        consumed.add(ichorSlot);
        consumed.add(goldSlot);
        return new EmbossmentInputs(selectedMaterial, selectedStats, List.copyOf(traits),
                consumed.stream().mapToInt(Integer::intValue).toArray());
    }

    private record EmbossmentInputs(MaterialId material, MaterialStatsId stats,
                                    List<ModifierEntry> traits, int[] consumedSlots) {}
}
