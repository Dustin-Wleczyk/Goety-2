package com.Polarice3.Goety.common.crafting;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.level.Level;

import java.util.List;

public final class ModShapelessRecipe implements CraftingRecipe {
    public static final RecipeSerializer<ModShapelessRecipe> SERIALIZER = new RecipeSerializer<>(
            ShapelessRecipe.MAP_CODEC.xmap(ModShapelessRecipe::new, recipe -> recipe.delegate),
            ShapelessRecipe.STREAM_CODEC.map(ModShapelessRecipe::new, recipe -> recipe.delegate));

    private final ShapelessRecipe delegate;

    private ModShapelessRecipe(ShapelessRecipe delegate) {
        this.delegate = delegate;
    }

    @Override
    public RecipeSerializer<ModShapelessRecipe> getSerializer() {
        return SERIALIZER;
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return this.delegate.matches(input, level);
    }

    @Override
    public ItemStack assemble(CraftingInput input) {
        return this.delegate.assemble(input);
    }

    @Override
    public boolean showNotification() {
        return this.delegate.showNotification();
    }

    @Override
    public String group() {
        return this.delegate.group();
    }

    @Override
    public CraftingBookCategory category() {
        return this.delegate.category();
    }

    @Override
    public PlacementInfo placementInfo() {
        return this.delegate.placementInfo();
    }

    @Override
    public List<RecipeDisplay> display() {
        return this.delegate.display();
    }
}
