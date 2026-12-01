package com.Polarice3.Goety.init;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.loot.AddItemLootModifier;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.List;

public class ModLootModifier {
    public static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> GLOBAL_LOOT_MODIFIER =
            DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, Goety.MOD_ID);

    public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<InstantPickModifier>> INSTANT_PICK_MODIFIER =
            GLOBAL_LOOT_MODIFIER.register("instant_pick", () -> InstantPickModifier.CODEC);
    public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<AddItemLootModifier>> ADD_LOOT_MODIFIER =
            GLOBAL_LOOT_MODIFIER.register("add_loot", () -> AddItemLootModifier.CODEC);

    public record InstantPickModifier(List<LootItemCondition> conditions, int priority) implements IGlobalLootModifier {
        public static final MapCodec<InstantPickModifier> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                LootItemCondition.DIRECT_CODEC.listOf().fieldOf("conditions").forGetter(InstantPickModifier::conditions),
                Codec.INT.optionalFieldOf("priority", DEFAULT_PRIORITY).forGetter(InstantPickModifier::priority)
        ).apply(instance, InstantPickModifier::new));

        @Override
        public ObjectArrayList<ItemStack> apply(ObjectArrayList<ItemStack> loot, LootContext context) {
            if (context.getOptional(LootContextParams.THIS_ENTITY) instanceof Player player
                    && this.conditions.stream().allMatch(condition -> condition.test(context))) {
                loot.removeIf(player::addItem);
            }
            return loot;
        }

        @Override
        public MapCodec<InstantPickModifier> codec() {
            return CODEC;
        }
    }
}
