package com.Polarice3.Goety.common.items;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;

public class UnholyBloodItem extends Item {
    public static final String TAG_PURE = "Pure";

    public UnholyBloodItem(Item.Properties properties) {
        super(properties.fireResistant().rarity(Rarity.RARE));
    }

    public static boolean isPure(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).contains(TAG_PURE);
    }

    public static void addPure(ItemStack stack) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putBoolean(TAG_PURE, true));
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return isPure(stack) || super.isFoil(stack);
    }

    @Override
    public Component getName(ItemStack stack) {
        return isPure(stack) ? Component.translatable("item.goety.pure_unholy_blood") : super.getName(stack);
    }
}
