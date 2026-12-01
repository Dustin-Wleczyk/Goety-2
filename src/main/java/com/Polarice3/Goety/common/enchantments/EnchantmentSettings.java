package com.Polarice3.Goety.common.enchantments;

import com.Polarice3.Goety.config.SpellConfig;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;

import java.util.Map;
import java.util.function.IntSupplier;

public final class EnchantmentSettings {
    private static final Map<ResourceKey<Enchantment>, IntSupplier> MAX_LEVELS = Map.of(
            ModEnchantments.SOUL_EATER, SpellConfig.MaxSoulEaterLevel::get,
            ModEnchantments.WANTING, SpellConfig.MaxWantingLevel::get,
            ModEnchantments.POTENCY, SpellConfig.MaxPotencyLevel::get,
            ModEnchantments.RADIUS, SpellConfig.MaxRadiusLevel::get,
            ModEnchantments.RANGE, SpellConfig.MaxRangeLevel::get,
            ModEnchantments.DURATION, SpellConfig.MaxDurationLevel::get,
            ModEnchantments.BURNING, SpellConfig.MaxBurningLevel::get,
            ModEnchantments.VELOCITY, SpellConfig.MaxVelocityLevel::get);

    private EnchantmentSettings() {
    }

    public static boolean controls(ResourceKey<?> key) {
        return MAX_LEVELS.containsKey(key);
    }

    public static Enchantment apply(ResourceKey<?> key, Enchantment enchantment) {
        IntSupplier limit = MAX_LEVELS.get(key);
        if (limit == null || !SpellConfig.SPEC.isLoaded()) {
            return enchantment;
        }
        int maxLevel = limit.getAsInt();
        if (maxLevel == enchantment.getMaxLevel()) {
            return enchantment;
        }
        var current = enchantment.definition();
        var updated = new Enchantment.EnchantmentDefinition(current.supportedItems(), current.primaryItems(),
                current.weight(), maxLevel, current.minCost(), current.maxCost(), current.anvilCost(), current.slots());
        return new Enchantment(enchantment.description(), updated, enchantment.exclusiveSet(), enchantment.effects());
    }
}
