package com.pashalle.tinkport.recipe;

import com.pashalle.tinkport.TinkPortModifiers;
import com.pashalle.tinkport.TinkPortRecipes;
import com.pashalle.tinkport.modifier.FortifyModifier;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.Tags;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.materials.MaterialRegistry;
import slimeknights.tconstruct.library.materials.definition.MaterialId;
import slimeknights.tconstruct.library.materials.definition.MaterialVariantId;
import slimeknights.tconstruct.library.materials.stats.MaterialStatsId;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.recipe.RecipeResult;
import slimeknights.tconstruct.library.recipe.tinkerstation.IMutableTinkerStationContainer;
import slimeknights.tconstruct.library.recipe.tinkerstation.ITinkerStationContainer;
import slimeknights.tconstruct.library.recipe.tinkerstation.ITinkerStationRecipe;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.LazyToolStack;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.library.tools.part.IRepairKitItem;
import slimeknights.tconstruct.tools.stats.HeadMaterialStats;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * TCon 2 Fortify used a material-specific Sharpening Kit plus flint.
 *
 * TCon 3 no longer has Sharpening Kits. Its material-bearing Repair Kit is the
 * closest supported equivalent: it stores a material ID and accepts materials
 * with repairable stats. This recipe further requires HEAD stats, matching the
 * old SharpeningKit's material restriction.
 */
public final class FortifyRecipe implements ITinkerStationRecipe {
    private final ResourceLocation id;

    public FortifyRecipe(ResourceLocation id) {
        this.id = id;
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return TinkPortRecipes.FORTIFY.get();
    }

    @Override
    public boolean matches(ITinkerStationContainer inventory, Level level) {
        return findInputs(inventory) != null;
    }

    @Override
    public RecipeResult<LazyToolStack> getValidatedResult(ITinkerStationContainer inventory,
                                                            RegistryAccess access) {
        FortifyInputs inputs = findInputs(inventory);
        if (inputs == null) {
            return RecipeResult.pass();
        }

        ItemStack original = inventory.getTinkerableStack();
        if (original.isEmpty() || !original.is(TinkerTags.Items.HARVEST)
                || !(original.getItem() instanceof IModifiable)) {
            return RecipeResult.failure("modifier.tinkport.fortify.error.harvest_tool_only");
        }

        ToolStack tool = ToolStack.copyFrom(original);
        tool.getPersistentData().putString(FortifyModifier.MATERIAL_KEY, inputs.material().toString());

        // One wrapper represents the last selected material-specific Fortify.
        // Reapplying with another kit replaces its stored material, as the 1.12
        // implementation removed earlier Fortify variants before applying the
        // newly selected one.
        if (tool.getUpgrades().getLevel(TinkPortModifiers.FORTIFY.getId()) == 0) {
            tool.addModifier(TinkPortModifiers.FORTIFY.getId(), 1);
        } else {
            tool.rebuildStats();
        }

        Component validationError = tool.tryValidate();
        if (validationError != null) {
            return RecipeResult.failure(validationError);
        }
        return ITinkerStationRecipe.success(tool, inventory);
    }

    @Override
    public void updateInputs(LazyToolStack result, IMutableTinkerStationContainer inventory,
                             boolean isServer) {
        FortifyInputs inputs = findInputs(inventory);
        if (inputs == null) {
            return;
        }
        for (int slot : inputs.consumedSlots()) {
            inventory.shrinkInput(slot, 1);
        }
    }

    @Nullable
    private static FortifyInputs findInputs(ITinkerStationContainer inventory) {
        int kitSlot = -1;
        int flintSlot = -1;
        MaterialId selectedMaterial = null;

        for (int slot = 0; slot < inventory.getInputCount(); slot++) {
            ItemStack input = inventory.getInput(slot);
            if (input.isEmpty()) {
                continue;
            }

            if (input.getItem() instanceof IRepairKitItem kit) {
                if (kitSlot >= 0) {
                    return null;
                }
                MaterialVariantId variant = kit.getMaterial(input);
                MaterialId material = variant.getId();
                if (material.equals(MaterialId.UNKNOWN)
                        || MaterialRegistry.getInstance()
                                .getMaterialStats(material, HeadMaterialStats.ID).isEmpty()) {
                    return null;
                }
                selectedMaterial = material;
                kitSlot = slot;
            } else if (input.is(Items.FLINT)) {
                if (flintSlot >= 0) {
                    return null;
                }
                flintSlot = slot;
            } else {
                return null;
            }
        }

        if (kitSlot < 0 || flintSlot < 0 || selectedMaterial == null) {
            return null;
        }

        List<Integer> consumed = new ArrayList<>(2);
        consumed.add(kitSlot);
        consumed.add(flintSlot);
        return new FortifyInputs(selectedMaterial,
                consumed.stream().mapToInt(Integer::intValue).toArray());
    }

    private record FortifyInputs(MaterialId material, int[] consumedSlots) {}
}
