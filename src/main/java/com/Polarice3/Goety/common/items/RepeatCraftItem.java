package com.Polarice3.Goety.common.items;

import com.Polarice3.Goety.utils.ItemHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStackTemplate;


import javax.annotation.Nullable;

public class RepeatCraftItem extends Item {
    public RepeatCraftItem(Properties properties){
        super(properties);
    }

    @Override
    public @Nullable ItemStackTemplate getCraftingRemainder(ItemInstance instance) {
        return ItemHelper.copyIngredient(instance, 1);
    }
}
