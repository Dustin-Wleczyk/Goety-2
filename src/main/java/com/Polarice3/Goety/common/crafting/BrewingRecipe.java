package com.Polarice3.Goety.common.crafting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

import java.util.Optional;

public final class BrewingRecipe implements Recipe<SingleRecipeInput> {
    private static final MapCodec<BrewingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Ingredient.CODEC.fieldOf("ingredient").forGetter(recipe -> recipe.input),
            Sacrifice.CODEC.optionalFieldOf("entity").forGetter(recipe -> recipe.sacrifice),
            MobEffect.CODEC.fieldOf("effect").forGetter(recipe -> recipe.output),
            Codec.INT.fieldOf("soulCost").forGetter(BrewingRecipe::getSoulCost),
            Codec.INT.fieldOf("capacityExtra").forGetter(BrewingRecipe::getCapacityExtra),
            Codec.INT.fieldOf("duration").forGetter(BrewingRecipe::getDuration)
    ).apply(instance, BrewingRecipe::new));
    public static final RecipeSerializer<BrewingRecipe> SERIALIZER = new RecipeSerializer<>(
            CODEC, ByteBufCodecs.fromCodecWithRegistries(CODEC.codec()));

    public final Ingredient input;
    private final Optional<Sacrifice> sacrifice;
    public final Holder<MobEffect> output;
    public final int soulCost;
    public final int capacityExtra;
    public final int duration;

    private BrewingRecipe(Ingredient input, Optional<Sacrifice> sacrifice, Holder<MobEffect> output,
                          int soulCost, int capacityExtra, int duration) {
        this.input = input;
        this.sacrifice = sacrifice;
        this.output = output;
        this.soulCost = soulCost;
        this.capacityExtra = capacityExtra;
        this.duration = duration;
    }

    public static Optional<BrewingRecipe> forItem(Level level, ItemStack stack) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return Optional.empty();
        }
        return serverLevel.getServer().getRecipeManager().getRecipeFor(ModRecipeSerializer.BREWING_TYPE.get(),
                new SingleRecipeInput(stack), serverLevel).map(RecipeHolder::value);
    }

    public static Optional<BrewingRecipe> forSacrifice(Level level, EntityType<?> entity) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return Optional.empty();
        }
        return serverLevel.getServer().getRecipeManager().getRecipes().stream().map(RecipeHolder::value)
                .filter(BrewingRecipe.class::isInstance).map(BrewingRecipe.class::cast)
                .filter(recipe -> recipe.sacrifice.map(sacrifice -> sacrifice.matches(entity)).orElse(false))
                .findFirst();
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return this.input.test(input.item());
    }

    @Override
    public ItemStack assemble(SingleRecipeInput input) {
        return ItemStack.EMPTY;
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

    public int getSoulCost() {
        return this.soulCost;
    }

    public int getCapacityExtra() {
        return this.capacityExtra;
    }

    public int getDuration() {
        return this.duration;
    }

    @Override
    public RecipeSerializer<BrewingRecipe> getSerializer() {
        return SERIALIZER;
    }

    @Override
    public RecipeType<BrewingRecipe> getType() {
        return ModRecipeSerializer.BREWING_TYPE.get();
    }

    private record Sacrifice(Optional<EntityType<?>> entity, Optional<TagKey<EntityType<?>>> tag) {
        private static final Codec<Sacrifice> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                EntityType.CODEC.optionalFieldOf("entity_type").forGetter(Sacrifice::entity),
                TagKey.codec(Registries.ENTITY_TYPE).optionalFieldOf("tag").forGetter(Sacrifice::tag)
        ).apply(instance, Sacrifice::new));

        private boolean matches(EntityType<?> target) {
            return this.entity.map(entity -> entity == target)
                    .orElseGet(() -> this.tag.map(target.builtInRegistryHolder()::is).orElse(false));
        }
    }
}
