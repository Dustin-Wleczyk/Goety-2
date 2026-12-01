package com.Polarice3.Goety.common.loot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nonnull;
import java.util.List;

public class AddItemLootModifier implements IGlobalLootModifier {

    public static final MapCodec<AddItemLootModifier> CODEC =
            RecordCodecBuilder.mapCodec(inst ->
                    inst.group(
                                    Codec.floatRange(0, Float.MAX_VALUE).fieldOf("chance").forGetter((lm) -> lm.chance),
                                    Codec.BOOL.fieldOf("replace").forGetter((configuration) -> configuration.replace),
                                    LootItemCondition.DIRECT_CODEC.listOf().fieldOf("conditions").forGetter(lm -> lm.conditions),
                                    BuiltInRegistries.ITEM.byNameCodec().fieldOf("item").forGetter(lm -> lm.addedItem),
                                    Codec.intRange(0, Integer.MAX_VALUE).fieldOf("count").forGetter(lm -> lm.count),
                                    Codec.INT.optionalFieldOf("priority", DEFAULT_PRIORITY).forGetter(AddItemLootModifier::priority)
                                    )
                            .apply(inst, AddItemLootModifier::new));

    private final float chance;
    private final boolean replace;
    private final Item addedItem;
    private final int count;
    private final List<LootItemCondition> conditions;
    private final int priority;

    protected AddItemLootModifier(float chance, boolean replace, List<LootItemCondition> conditionsIn, Item addedItemIn, int count, int priority) {
        this.conditions = List.copyOf(conditionsIn);
        this.priority = priority;
        this.addedItem = addedItemIn;
        this.replace = replace;
        this.count = count;
        this.chance = chance;
    }

    @NotNull
    @Override
    public ObjectArrayList<ItemStack> apply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        return this.conditions.stream().anyMatch(condition -> condition.test(context)) ? this.doApply(generatedLoot, context) : generatedLoot;
    }

    @Nonnull
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        if (context.getRandom().nextFloat() < this.chance) {
            if (this.replace) {
                generatedLoot.clear();
            }
            generatedLoot.add(new ItemStack(this.addedItem, this.count));
        }
        return generatedLoot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }

    @Override
    public int priority() {
        return this.priority;
    }
}
