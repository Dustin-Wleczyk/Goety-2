package com.Polarice3.Goety.common.crafting;

import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

public abstract class ModCookingRecipe implements Recipe<SingleRecipeInput> {
    protected final RecipeType<? extends Recipe<SingleRecipeInput>> type;
    protected final String group;
    protected final Ingredient ingredient;
    protected final ItemStackTemplate result;
    protected final float experience;
    protected final int cookingTime;

    public ModCookingRecipe(RecipeType<? extends Recipe<SingleRecipeInput>> pType, String pGroup, Ingredient pIngredient, ItemStackTemplate pResult, float pExperience, int pCookingTime) {
        this.type = pType;
        this.group = pGroup;
        this.ingredient = pIngredient;
        this.result = pResult;
        this.experience = pExperience;
        this.cookingTime = pCookingTime;
    }

    public boolean matches(SingleRecipeInput input, Level level) {
        return this.ingredient.test(input.item());
    }

    public ItemStack assemble(SingleRecipeInput input) {
        return this.result.create();
    }

    public boolean isSpecial() {
        return true;
    }

    public boolean showNotification() {
        return false;
    }

    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.NOT_PLACEABLE;
    }

    public RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.FURNACE_MISC;
    }

    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> nonnulllist = NonNullList.create();
        nonnulllist.add(this.ingredient);
        return nonnulllist;
    }

    public float getExperience() {
        return this.experience;
    }

    public ItemStack getResultItem(RegistryAccess pAccess) {
        return this.result.create();
    }

    public String group() {
        return this.group;
    }

    public int getCookingTime() {
        return this.cookingTime;
    }

    public RecipeType<? extends Recipe<SingleRecipeInput>> getType() {
        return this.type;
    }
}
