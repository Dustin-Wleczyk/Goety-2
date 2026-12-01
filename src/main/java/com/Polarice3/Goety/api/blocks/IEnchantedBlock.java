package com.Polarice3.Goety.api.blocks;

import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;

import java.util.Map;

public interface IEnchantedBlock {
    Codec<Map<ResourceKey<Enchantment>, Integer>> LEVELS = Codec.unboundedMap(
            ResourceKey.codec(Registries.ENCHANTMENT), Codec.intRange(1, 255));
    String LEVELS_KEY = "enchantment_levels";

    Object2IntMap<ResourceKey<Enchantment>> getEnchantments();

    default void captureEnchantments(ItemStack stack) {
        var levels = getEnchantments();
        levels.clear();
        for (var entry : stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY).entrySet()) {
            var enchantment = entry.getKey();
            if (entry.getIntValue() > 0 && stack.supportsEnchantment(enchantment)) {
                enchantment.unwrapKey().ifPresent(key -> levels.put(key, entry.getIntValue()));
            }
        }
    }

    default void loadEnchants(CompoundTag tag) {
        var levels = getEnchantments();
        levels.clear();
        var saved = tag.read(LEVELS_KEY, LEVELS);
        if (saved.isPresent()) {
            levels.putAll(saved.get());
            return;
        }
        for (var element : tag.getListOrEmpty("enchantments")) {
            if (element instanceof CompoundTag enchantment) {
                Identifier id = Identifier.tryParse(enchantment.getStringOr("id", ""));
                int level = enchantment.getIntOr("lvl", 0);
                if (id != null && level > 0) {
                    levels.put(ResourceKey.create(Registries.ENCHANTMENT, id), Math.min(255, level));
                }
            }
        }
    }

    default void saveEnchants(CompoundTag tag) {
        tag.store(LEVELS_KEY, LEVELS, getEnchantments());
    }
}
