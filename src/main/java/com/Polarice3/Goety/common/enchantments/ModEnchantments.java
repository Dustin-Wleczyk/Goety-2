package com.Polarice3.Goety.common.enchantments;

import com.Polarice3.Goety.Goety;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;

public final class ModEnchantments {
    public static final ResourceKey<Enchantment> SOUL_EATER = key("soul_eater");
    public static final ResourceKey<Enchantment> WANTING = key("wanting");
    public static final ResourceKey<Enchantment> POTENCY = key("potency");
    public static final ResourceKey<Enchantment> RADIUS = key("radius");
    public static final ResourceKey<Enchantment> BURNING = key("burning");
    public static final ResourceKey<Enchantment> RANGE = key("range");
    public static final ResourceKey<Enchantment> ABSORB = key("absorb");
    public static final ResourceKey<Enchantment> MAGNET = key("magnet");
    public static final ResourceKey<Enchantment> DURATION = key("duration");
    public static final ResourceKey<Enchantment> VELOCITY = key("velocity");
    public static final ResourceKey<Enchantment> ROYALTY = key("royalty");
    public static final ResourceKey<Enchantment> FEALTY = key("fealty");
    public static final ResourceKey<Enchantment> HARDY = key("hardy");

    public static final TagKey<Enchantment> NO_RANDOM_BOOKS = TagKey.create(Registries.ENCHANTMENT, Goety.location("no_random_books"));

    private ModEnchantments() {
    }

    private static ResourceKey<Enchantment> key(String name) {
        return ResourceKey.create(Registries.ENCHANTMENT, Goety.location(name));
    }

    public static int level(ItemStack stack, ResourceKey<Enchantment> key) {
        var enchantments = stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        for (var enchantment : enchantments.keySet()) {
            if (enchantment.is(key)) {
                return stack.getEnchantmentLevel(enchantment);
            }
        }
        return 0;
    }

    public static boolean hasFrostWalker(LivingEntity entity) {
        return level(entity.getItemBySlot(EquipmentSlot.FEET), Enchantments.FROST_WALKER) > 0;
    }

    public static int mainHandLevel(LivingEntity entity, ResourceKey<Enchantment> key) {
        return level(entity.getItemBySlot(EquipmentSlot.MAINHAND), key);
    }
}
