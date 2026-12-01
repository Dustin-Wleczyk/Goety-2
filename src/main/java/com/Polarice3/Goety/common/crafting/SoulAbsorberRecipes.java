package com.Polarice3.Goety.common.crafting;

import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

public class SoulAbsorberRecipes implements Recipe<SingleRecipeInput> {
    private static final MapCodec<SoulAbsorberRecipes> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Ingredient.CODEC.fieldOf("ingredient").forGetter(recipe -> recipe.ingredient),
            Codec.INT.optionalFieldOf("soulIncrease", 25).forGetter(SoulAbsorberRecipes::getSoulIncrease),
            Codec.INT.optionalFieldOf("cookingtime", 200).forGetter(SoulAbsorberRecipes::getCookingTime)
    ).apply(instance, SoulAbsorberRecipes::new));
    public static final RecipeSerializer<SoulAbsorberRecipes> SERIALIZER = new RecipeSerializer<>(
            CODEC, ByteBufCodecs.fromCodecWithRegistries(CODEC.codec()));

    protected final Ingredient ingredient;
    protected final int soulIncrease;
    protected final int cookingTime;

    private SoulAbsorberRecipes(Ingredient pIngredient, int pSouls, int pCookingTime) {
        this.ingredient = pIngredient;
        this.soulIncrease = pSouls;
        this.cookingTime = pCookingTime;
    }

    public boolean matches(SingleRecipeInput input, Level level) {
        return this.ingredient.test(input.item());
    }

    @Override
    public ItemStack assemble(SingleRecipeInput input) {
        return ItemStack.EMPTY;
    }

    public String group() {
        return "";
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

    public int getCookingTime() {
        return this.cookingTime;
    }

    public int getSoulIncrease(){
        return this.soulIncrease;
    }

    public ItemStack getResultItem(RegistryAccess pAccess) {
        return ItemStack.EMPTY;
    }

    @Override
    public RecipeSerializer<SoulAbsorberRecipes> getSerializer() {
        return SERIALIZER;
    }

    @Override
    public RecipeType<SoulAbsorberRecipes> getType() {
        return ModRecipeSerializer.SOUL_ABSORBER.get();
    }
}
