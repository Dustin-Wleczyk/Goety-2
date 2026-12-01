package com.Polarice3.Goety.utils;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapedCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public final class ServantCrafting {
    private ServantCrafting() {
    }

    public static Stream<CraftingRecipe> recipes(ServerLevel level) {
        return level.recipeAccess().recipeMap().byType(RecipeType.CRAFTING).stream().map(RecipeHolder::value);
    }

    public static ItemStack preview(CraftingRecipe recipe) {
        for (RecipeDisplay display : recipe.display()) {
            if (display.result() instanceof SlotDisplay.ItemStackSlotDisplay result) {
                return result.stack().create();
            }
            if (display.result() instanceof SlotDisplay.ItemSlotDisplay result) {
                return new ItemStack(result.item());
            }
        }
        return ItemStack.EMPTY;
    }

    public static ItemStack smelt(ItemStack stack, ServerLevel level) {
        SingleRecipeInput input = new SingleRecipeInput(stack.copyWithCount(1));
        return level.recipeAccess().getRecipeFor(RecipeType.SMELTING, input, level)
                .map(recipe -> recipe.value().assemble(input))
                .orElse(ItemStack.EMPTY);
    }

    public static boolean canCraft(CraftingRecipe recipe, Container inventory) {
        return chooseIngredients(recipe.placementInfo(), inventory, null);
    }

    public static boolean craft(CraftingRecipe recipe, SimpleContainer inventory, ServerLevel level) {
        PlacementInfo placement = recipe.placementInfo();
        SimpleContainer working = new SimpleContainer(inventory.getContainerSize());
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            working.setItem(slot, inventory.getItem(slot).copy());
        }
        List<Source> sources = new ArrayList<>();
        if (!chooseIngredients(placement, working, sources::add)) {
            return false;
        }

        List<ItemStack> grid = new ArrayList<>();
        for (int index : placement.slotsToIngredientIndex()) {
            grid.add(index == PlacementInfo.EMPTY_SLOT ? ItemStack.EMPTY : sources.get(index).stack().copyWithCount(1));
        }
        int width = grid.size();
        int height = 1;
        for (RecipeDisplay display : recipe.display()) {
            if (display instanceof ShapedCraftingRecipeDisplay shaped) {
                width = shaped.width();
                height = shaped.height();
                break;
            }
        }
        if (width * height != grid.size()) {
            return false;
        }
        CraftingInput.Positioned positioned = CraftingInput.ofPositioned(width, height, grid);
        CraftingInput input = positioned.input();
        if (input.isEmpty() || !recipe.matches(input, level)) {
            return false;
        }
        ItemStack result = recipe.assemble(input);
        if (result.isEmpty()) {
            return false;
        }

        for (Source source : sources) {
            source.stack().shrink(1);
        }
        List<ItemStack> remainders = recipe.getRemainingItems(input);
        for (int i = 0; i < remainders.size(); i++) {
            ItemStack remainder = remainders.get(i);
            if (!remainder.isEmpty()) {
                int x = i % input.width() + positioned.left();
                int y = i / input.width() + positioned.top();
                int index = placement.slotsToIngredientIndex().getInt(y * width + x);
                if (index == PlacementInfo.EMPTY_SLOT) {
                    if (!working.addItem(remainder).isEmpty()) {
                        return false;
                    }
                    continue;
                }
                Source source = sources.get(index);
                if (working.getItem(source.slot()).isEmpty()) {
                    working.setItem(source.slot(), remainder);
                } else if (!working.addItem(remainder).isEmpty()) {
                    return false;
                }
            }
        }
        if (!working.addItem(result).isEmpty()) {
            return false;
        }
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            inventory.setItem(slot, working.getItem(slot), true);
        }
        inventory.setChanged();
        return true;
    }

    private static boolean chooseIngredients(PlacementInfo placement, Container inventory, StackedContents.Output<Source> output) {
        if (placement.isImpossibleToPlace()) {
            return false;
        }
        StackedContents<Source> contents = new StackedContents<>();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (!stack.isEmpty()) {
                contents.account(new Source(slot, stack), stack.getCount());
            }
        }
        List<StackedContents.IngredientInfo<Source>> ingredients = new ArrayList<>();
        for (Ingredient ingredient : placement.ingredients()) {
            ingredients.add(source -> ingredient.test(source.stack()));
        }
        return contents.tryPick(ingredients, 1, output);
    }

    private record Source(int slot, ItemStack stack) {
    }
}
