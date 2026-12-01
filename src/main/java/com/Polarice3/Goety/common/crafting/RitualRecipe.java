package com.Polarice3.Goety.common.crafting;

import com.Polarice3.Goety.common.ritual.ModRituals;
import com.Polarice3.Goety.common.ritual.Ritual;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.Structure;

import java.util.List;
import java.util.Optional;

public final class RitualRecipe implements Recipe<CraftingInput> {
    private static final MapCodec<RitualRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Ingredient.CODEC.fieldOf("activation_item").forGetter(recipe -> recipe.activationItem),
            Ingredient.CODEC.listOf(1, Integer.MAX_VALUE).fieldOf("ingredients").forGetter(recipe -> recipe.ingredients),
            ItemStackTemplate.CODEC.fieldOf("result").forGetter(recipe -> recipe.result),
            Terms.CODEC.forGetter(recipe -> recipe.terms),
            Targets.CODEC.forGetter(recipe -> recipe.targets)
    ).apply(instance, RitualRecipe::new));

    public static final RecipeSerializer<RitualRecipe> SERIALIZER = new RecipeSerializer<>(
            CODEC, ByteBufCodecs.fromCodecWithRegistries(CODEC.codec()));

    private final Ingredient activationItem;
    private final List<Ingredient> ingredients;
    private final ItemStackTemplate result;
    private final Terms terms;
    private final Targets targets;
    private final Ritual ritual;

    private RitualRecipe(Ingredient activationItem, List<Ingredient> ingredients, ItemStackTemplate result, Terms terms, Targets targets) {
        this.activationItem = activationItem;
        this.ingredients = List.copyOf(ingredients);
        this.result = result;
        this.terms = terms;
        this.targets = targets;
        this.ritual = ModRituals.REGISTRY.getOptional(terms.ritualType())
                .orElseThrow(() -> new IllegalArgumentException("Unknown Goety ritual type " + terms.ritualType())).create(this);
    }

    public boolean matches(Level world, BlockPos altarPos, Player player, ItemStack activationItem) {
        return this.ritual.identify(world, altarPos, player, activationItem);
    }

    @Override
    public boolean matches(CraftingInput input, Level world) {
        return false;
    }

    @Override
    public ItemStack assemble(CraftingInput input) {
        return ItemStack.EMPTY;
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
    public String group() {
        return this.terms.group();
    }

    @Override
    public RecipeSerializer<RitualRecipe> getSerializer() {
        return SERIALIZER;
    }

    @Override
    public RecipeType<RitualRecipe> getType() {
        return ModRecipeSerializer.RITUAL_TYPE.get();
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

    public NonNullList<Ingredient> getIngredients() {
        var copy = NonNullList.<Ingredient>createWithCapacity(this.ingredients.size());
        copy.addAll(this.ingredients);
        return copy;
    }

    public Ingredient getActivationItem() {
        return this.activationItem;
    }

    public String getCraftType() {
        return this.terms.craftType();
    }

    public int getSoulCost() {
        return this.terms.soulCost();
    }

    public int getDuration() {
        return this.terms.duration();
    }

    public float getDurationPerIngredient() {
        return this.terms.duration() / (float)(this.ingredients.size() + 1);
    }

    public TagKey<EntityType<?>> getEntityToSacrifice() {
        return this.targets.entityToSacrifice().map(NamedTag::tag).orElse(null);
    }

    public boolean requiresSacrifice() {
        return this.targets.entityToSacrifice().isPresent();
    }

    public EntityType<?> getEntityToSummon() {
        return this.targets.entityToSummon().orElse(null);
    }

    public EntityType<?> getEntityToConvertInto() {
        return this.targets.entityToConvertInto().orElse(null);
    }

    public TagKey<EntityType<?>> getEntityToConvert() {
        return this.targets.entityToConvert().map(NamedTag::tag).orElse(null);
    }

    public boolean isConversion() {
        return this.targets.entityToConvert().isPresent() && this.targets.entityToConvertInto().isPresent();
    }

    public boolean isSummoning() {
        return this.targets.entityToSummon().isPresent();
    }

    public Identifier getRitualType() {
        return this.terms.ritualType();
    }

    public Ritual getRitual() {
        return this.ritual;
    }

    public String getEntityToSacrificeDisplayName() {
        return this.targets.entityToSacrifice().map(NamedTag::displayName).orElse("");
    }

    public String getEntityToConvertDisplayName() {
        return this.targets.entityToConvert().map(NamedTag::displayName).orElse("");
    }

    public TagKey<Structure> getStructureTag() {
        return this.targets.structureToLocate().map(NamedTag::tag).orElse(null);
    }

    public String getStructureName() {
        return this.targets.structureToLocate().map(NamedTag::displayName).orElse("");
    }

    public Enchantment getEnchantment() {
        return this.targets.enchantment().map(Holder::value).orElse(null);
    }

    public Holder<Enchantment> getEnchantmentHolder() {
        return this.targets.enchantment().orElse(null);
    }

    public int getXPLevelCost() {
        return this.terms.xpLevelCost();
    }

    public String getResearch() {
        return this.terms.research();
    }

    public int getSummonLife() {
        return this.terms.summonLife();
    }

    private record Terms(String group, String craftType, Identifier ritualType, int duration, int summonLife,
                         int soulCost, int xpLevelCost, String research) {
        private static final MapCodec<Terms> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.STRING.optionalFieldOf("group", "").forGetter(Terms::group),
                Codec.STRING.optionalFieldOf("craftType", "").forGetter(Terms::craftType),
                Identifier.CODEC.fieldOf("ritual_type").forGetter(Terms::ritualType),
                Codec.INT.optionalFieldOf("duration", 30).forGetter(Terms::duration),
                Codec.INT.optionalFieldOf("summonLife", -1).forGetter(Terms::summonLife),
                Codec.INT.optionalFieldOf("soulCost", 0).forGetter(Terms::soulCost),
                Codec.INT.optionalFieldOf("xpLevelCost", 0).forGetter(Terms::xpLevelCost),
                Codec.STRING.optionalFieldOf("research", "").forGetter(Terms::research)
        ).apply(instance, Terms::new));
    }

    private record Targets(Optional<EntityType<?>> entityToSummon, Optional<EntityType<?>> entityToConvertInto,
                           Optional<NamedTag<EntityType<?>>> entityToSacrifice, Optional<NamedTag<EntityType<?>>> entityToConvert,
                           Optional<NamedTag<Structure>> structureToLocate, Optional<Holder<Enchantment>> enchantment) {
        private static final Codec<NamedTag<EntityType<?>>> ENTITY_TAG = NamedTag.codec(TagKey.codec(Registries.ENTITY_TYPE));
        private static final Codec<NamedTag<Structure>> STRUCTURE_TAG = NamedTag.codec(TagKey.codec(Registries.STRUCTURE));
        private static final MapCodec<Targets> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                EntityType.CODEC.optionalFieldOf("entity_to_summon").forGetter(Targets::entityToSummon),
                EntityType.CODEC.optionalFieldOf("entity_to_convert_into").forGetter(Targets::entityToConvertInto),
                ENTITY_TAG.optionalFieldOf("entity_to_sacrifice").forGetter(Targets::entityToSacrifice),
                ENTITY_TAG.optionalFieldOf("entity_to_convert").forGetter(Targets::entityToConvert),
                STRUCTURE_TAG.optionalFieldOf("structure_to_locate").forGetter(Targets::structureToLocate),
                Enchantment.CODEC.optionalFieldOf("enchantment").forGetter(Targets::enchantment)
        ).apply(instance, Targets::new));
    }

    private record NamedTag<T>(TagKey<T> tag, String displayName) {
        private static <T> Codec<NamedTag<T>> codec(Codec<TagKey<T>> keyCodec) {
            return RecordCodecBuilder.create(instance -> instance.group(
                    keyCodec.fieldOf("tag").forGetter(NamedTag::tag),
                    Codec.STRING.fieldOf("display_name").forGetter(NamedTag::displayName)
            ).apply(instance, NamedTag::new));
        }
    }
}
