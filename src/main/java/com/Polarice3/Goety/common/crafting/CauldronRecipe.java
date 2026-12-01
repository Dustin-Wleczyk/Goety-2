package com.Polarice3.Goety.common.crafting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

import java.util.List;

public class CauldronRecipe implements Recipe<CraftingInput> {
    private static final MapCodec<CauldronRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            ItemStackTemplate.CODEC.fieldOf("result").forGetter(recipe -> recipe.result),
            Ingredient.CODEC.listOf(1, Integer.MAX_VALUE).fieldOf("ingredients").forGetter(recipe -> recipe.ingredients),
            Ingredient.CODEC.fieldOf("take_with").forGetter(CauldronRecipe::getTakeWith),
            Codec.INT.optionalFieldOf("levelLeft", 3).forGetter(CauldronRecipe::getLevelLeft),
            Codec.INT.optionalFieldOf("soulCost", 0).forGetter(CauldronRecipe::getSoulCost),
            Codec.INT.optionalFieldOf("color", 0x3F76E4).forGetter(CauldronRecipe::getColor)
    ).apply(instance, CauldronRecipe::new));
    public static final RecipeSerializer<CauldronRecipe> SERIALIZER = new RecipeSerializer<>(
            CODEC, ByteBufCodecs.fromCodecWithRegistries(CODEC.codec()));

    public final ItemStackTemplate result;
    public final List<Ingredient> ingredients;
    public final Ingredient takeWith;
    public final int levelLeft;
    public final int soulCost;
    public final int color;

    protected CauldronRecipe(ItemStackTemplate result, List<Ingredient> ingredients, Ingredient takeWith, int levelLeft, int soulCost, int color) {
        this.result = result;
        this.ingredients = List.copyOf(ingredients);
        this.takeWith = takeWith;
        this.levelLeft = Mth.clamp(levelLeft, 1, 3);
        this.soulCost = soulCost;
        this.color = color;
    }

    /**
     * Based on Runic Altar Recipe code by @Vazkii
     */
    @Override
    public boolean matches(CraftingInput input, Level p_44003_) {
        List<Ingredient> missingIngredients = new ArrayList<>(this.ingredients);

        for (int i = 0; i < input.size(); i++) {
            ItemStack itemStack = input.getItem(i);
            if (itemStack.isEmpty()) {
                break;
            }

            int index = -1;

            for (int j = 0; j < missingIngredients.size(); j++) {
                Ingredient ingredient = missingIngredients.get(j);
                if (ingredient.test(itemStack)) {
                    index = j;
                    break;
                }
            }

            if (index == -1) {
                return false;
            } else {
                missingIngredients.remove(index);
            }
        }

        return missingIngredients.isEmpty();
    }

    @Override
    public ItemStack assemble(CraftingInput input) {
        return this.result.create();
    }

    public NonNullList<Ingredient> getIngredients() {
        var copy = NonNullList.<Ingredient>createWithCapacity(this.ingredients.size());
        copy.addAll(this.ingredients);
        return copy;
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
        return this.result.create();
    }

    @Override
    public RecipeSerializer<? extends CauldronRecipe> getSerializer() {
        return SERIALIZER;
    }

    @Override
    public RecipeType<CauldronRecipe> getType() {
        return ModRecipeSerializer.CAULDRON_TYPE.get();
    }

    public Ingredient getTakeWith() {
        return this.takeWith;
    }

    public int getLevelLeft() {
        return this.levelLeft;
    }

    public int getSoulCost() {
        return this.soulCost;
    }

    public int getColor() {
        return this.color;
    }

    public boolean couldMatch(CraftingInput input, Level level) {
        List<Ingredient> remainingIngredients = new ArrayList<>(this.ingredients);

        for (int i = 0; i < input.size(); i++) {
            ItemStack itemStack = input.getItem(i);
            if (itemStack.isEmpty()) {
                continue;
            }

            int index = -1;
            for (int j = 0; j < remainingIngredients.size(); j++) {
                if (remainingIngredients.get(j).test(itemStack)) {
                    index = j;
                    break;
                }
            }
            if (index == -1) {
                return false;
            }
            remainingIngredients.remove(index);
        }
        return true;
    }

}
