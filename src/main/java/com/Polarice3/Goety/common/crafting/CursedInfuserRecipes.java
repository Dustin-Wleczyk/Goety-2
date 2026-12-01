package com.Polarice3.Goety.common.crafting;

import com.Polarice3.Goety.common.blocks.ModBlocks;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;

public class CursedInfuserRecipes extends ModCookingRecipe {
    private static final MapCodec<CursedInfuserRecipes> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.STRING.optionalFieldOf("group", "").forGetter(CursedInfuserRecipes::group),
            Ingredient.CODEC.fieldOf("ingredient").forGetter(recipe -> recipe.ingredient),
            ItemStackTemplate.CODEC.fieldOf("result").forGetter(recipe -> recipe.result),
            Codec.INT.optionalFieldOf("cookingTime", 60).forGetter(CursedInfuserRecipes::getCookingTime),
            Codec.BOOL.optionalFieldOf("grim", false).forGetter(CursedInfuserRecipes::isGrim)
    ).apply(instance, CursedInfuserRecipes::new));
    public static final RecipeSerializer<CursedInfuserRecipes> SERIALIZER = new RecipeSerializer<>(
            CODEC, ByteBufCodecs.fromCodecWithRegistries(CODEC.codec()));

    private final boolean grim;

    private CursedInfuserRecipes(String group, Ingredient ingredient, ItemStackTemplate result, int cookingTime, boolean grim) {
        super(ModRecipeSerializer.CURSED_INFUSER.get(), group, ingredient, result, 0.0F, cookingTime);
        this.grim = grim;
    }

    public ItemStack getToastSymbol() {
        return new ItemStack(ModBlocks.CURSED_INFUSER.get());
    }

    public boolean isGrim() {
        return this.grim;
    }

    public RecipeSerializer<CursedInfuserRecipes> getSerializer() {
        return SERIALIZER;
    }
}
