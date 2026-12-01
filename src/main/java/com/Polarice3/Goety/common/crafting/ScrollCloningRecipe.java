package com.Polarice3.Goety.common.crafting;

import com.Polarice3.Goety.init.ModTags;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

public class ScrollCloningRecipe extends CustomRecipe {
    private static final MapCodec<ScrollCloningRecipe> CODEC = CraftingBookCategory.CODEC
            .optionalFieldOf("category", CraftingBookCategory.MISC)
            .xmap(ScrollCloningRecipe::new, ScrollCloningRecipe::category);
    private static final StreamCodec<RegistryFriendlyByteBuf, ScrollCloningRecipe> STREAM_CODEC =
            CraftingBookCategory.STREAM_CODEC.map(ScrollCloningRecipe::new, ScrollCloningRecipe::category).cast();
    public static final RecipeSerializer<ScrollCloningRecipe> SERIALIZER = new RecipeSerializer<>(CODEC, STREAM_CODEC);

    private final CraftingBookCategory category;

    public ScrollCloningRecipe(CraftingBookCategory category) {
        this.category = category;
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return input.width() >= 3 && input.height() >= 3 && !findScroll(input).isEmpty();
    }

    @Override
    public ItemStack assemble(CraftingInput input) {
        return findScroll(input).copyWithCount(1);
    }

    private static ItemStack findScroll(CraftingInput input) {
        if (input.size() <= 4) {
            return ItemStack.EMPTY;
        }
        for (int slot = 0; slot < input.size(); slot++) {
            ItemStack item = input.getItem(slot);
            if (slot == 4 ? !item.is(ModTags.Items.REPLICABLE_SCROLLS) : !item.is(Items.PAPER)) {
                return ItemStack.EMPTY;
            }
        }
        return input.getItem(4);
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        NonNullList<ItemStack> remaining = NonNullList.withSize(input.size(), ItemStack.EMPTY);
        for (int slot = 0; slot < input.size(); slot++) {
            ItemStack item = input.getItem(slot);
            var remainder = item.getItem().getCraftingRemainder(item);
            if (remainder != null) {
                remaining.set(slot, remainder.create());
            } else if (item.is(ModTags.Items.REPLICABLE_SCROLLS)) {
                remaining.set(slot, item.copyWithCount(1));
                break;
            }
        }
        return remaining;
    }

    @Override
    public CraftingBookCategory category() {
        return this.category;
    }

    @Override
    public RecipeSerializer<ScrollCloningRecipe> getSerializer() {
        return SERIALIZER;
    }
}
