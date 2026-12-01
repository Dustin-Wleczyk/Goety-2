package com.Polarice3.Goety.common.crafting;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.Optional;

public final class PulverizeRecipe implements Recipe<SingleRecipeInput> {
    private static final MapCodec<PulverizeRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Ingredient.CODEC.fieldOf("ingredient").forGetter(recipe -> recipe.ingredient),
            ItemStackTemplate.CODEC.optionalFieldOf("item_result").forGetter(recipe -> recipe.itemResult),
            BuiltInRegistries.BLOCK.byNameCodec().optionalFieldOf("block_result", Blocks.CAVE_AIR).forGetter(PulverizeRecipe::getBlockResult)
    ).apply(instance, PulverizeRecipe::new));
    public static final RecipeSerializer<PulverizeRecipe> SERIALIZER = new RecipeSerializer<>(
            CODEC, ByteBufCodecs.fromCodecWithRegistries(CODEC.codec()));

    private final Ingredient ingredient;
    private final Optional<ItemStackTemplate> itemResult;
    private final Block blockResult;

    private PulverizeRecipe(Ingredient ingredient, Optional<ItemStackTemplate> itemResult, Block blockResult) {
        this.ingredient = ingredient;
        this.itemResult = itemResult;
        this.blockResult = blockResult;
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return this.ingredient.test(input.item());
    }

    @Override
    public ItemStack assemble(SingleRecipeInput input) {
        return this.itemResult.map(ItemStackTemplate::create).orElse(ItemStack.EMPTY);
    }

    @Override
    public String group() {
        return "";
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public boolean showNotification() {
        return false;
    }

    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.NOT_PLACEABLE;
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.CRAFTING_MISC;
    }

    public ItemStack getResultItem(RegistryAccess registries) {
        return this.itemResult.map(ItemStackTemplate::create).orElse(ItemStack.EMPTY);
    }

    public NonNullList<Ingredient> getIngredients() {
        var result = NonNullList.<Ingredient>createWithCapacity(1);
        result.add(this.ingredient);
        return result;
    }

    public Block getBlockResult() {
        return this.blockResult;
    }

    @Override
    public RecipeSerializer<PulverizeRecipe> getSerializer() {
        return SERIALIZER;
    }

    @Override
    public RecipeType<PulverizeRecipe> getType() {
        return ModRecipeSerializer.PULVERIZE_TYPE.get();
    }
}
