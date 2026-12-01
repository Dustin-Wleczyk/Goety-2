package com.Polarice3.Goety.common.crafting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FlowerBlock;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class CauldronSusStewRecipe extends CauldronRecipe {
    private static final MapCodec<CauldronSusStewRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Ingredient.CODEC.listOf(1, Integer.MAX_VALUE).fieldOf("ingredients").forGetter(recipe -> recipe.ingredients),
            Ingredient.CODEC.fieldOf("take_with").forGetter(CauldronRecipe::getTakeWith),
            Codec.INT.optionalFieldOf("levelLeft", 3).forGetter(CauldronRecipe::getLevelLeft),
            Codec.INT.optionalFieldOf("soulCost", 0).forGetter(CauldronRecipe::getSoulCost),
            Codec.INT.optionalFieldOf("color", 0xC28340).forGetter(CauldronRecipe::getColor)
    ).apply(instance, CauldronSusStewRecipe::new));
    public static final RecipeSerializer<CauldronSusStewRecipe> SERIALIZER = new RecipeSerializer<>(
            CODEC, ByteBufCodecs.fromCodecWithRegistries(CODEC.codec()));

    private CauldronSusStewRecipe(List<Ingredient> ingredients, Ingredient takeWith, int levelLeft, int soulCost, int color) {
        super(new ItemStackTemplate(Items.SUSPICIOUS_STEW), ingredients, takeWith, levelLeft, soulCost, color);
    }

    private static List<FlowerBlock> flowerCache = null;

    public static List<FlowerBlock> getFlowers() {
        if (flowerCache == null) {
            flowerCache = BuiltInRegistries.BLOCK.stream()
                    .filter(b -> b instanceof FlowerBlock)
                    .map(b -> (FlowerBlock) b)
                    .toList();
        }
        return flowerCache;
    }

    public static void invalidateFlowerCache() {
        flowerCache = null;
    }

    @Nullable
    private static FlowerBlock findFlower(ItemStack stack) {
        if (!(stack.getItem() instanceof BlockItem blockItem)) {
            return null;
        }
        return blockItem.getBlock() instanceof FlowerBlock flower ? flower : null;
    }

    @Nullable
    private static FlowerBlock findFlowerIn(CraftingInput input) {
        for (int i = 0; i < input.size(); i++) {
            FlowerBlock flower = findFlower(input.getItem(i));
            if (flower != null) return flower;
        }
        return null;
    }

    private static CraftingInput withoutFlowers(CraftingInput input) {
        List<ItemStack> filtered = new ArrayList<>(input.size());
        boolean flowerSkipped = false;
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (!flowerSkipped && findFlower(stack) != null) {
                flowerSkipped = true; // consume exactly one flower
                continue;
            }
            filtered.add(stack);
        }
        return CraftingInput.of(filtered.size(), 1, filtered);
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return findFlowerIn(input) != null && super.matches(withoutFlowers(input), level);
    }

    @Override
    public boolean couldMatch(CraftingInput input, Level level) {
        return super.couldMatch(withoutFlowers(input), level);
    }

    @Override
    public ItemStack assemble(CraftingInput input) {
        ItemStack stew = new ItemStack(Items.SUSPICIOUS_STEW);
        FlowerBlock flower = findFlowerIn(input);
        if (flower != null) {
            stew.set(DataComponents.SUSPICIOUS_STEW_EFFECTS, flower.getSuspiciousEffects());
        }
        return stew;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> display = NonNullList.create();
        display.addAll(this.ingredients);
        var flowers = getFlowers();
        if (!flowers.isEmpty()) {
            display.add(Ingredient.of(flowers.stream().map(FlowerBlock::asItem)));
        }
        return display;
    }

    @Override
    public RecipeSerializer<CauldronSusStewRecipe> getSerializer() {
        return SERIALIZER;
    }

}
