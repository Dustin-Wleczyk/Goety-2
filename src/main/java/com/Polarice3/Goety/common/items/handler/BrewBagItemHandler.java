package com.Polarice3.Goety.common.items.handler;

import com.Polarice3.Goety.common.items.brew.ThrowableBrewItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.item.ItemResource;

public final class BrewBagItemHandler extends GoetyItemInventory {
    public BrewBagItemHandler(ItemStack stack) {
        this(forMenuStack(stack));
    }

    public BrewBagItemHandler(ItemAccess access) {
        super(access, 11, Item.ABSOLUTE_MAX_STACK_SIZE);
    }

    @Override
    public boolean isValid(int slot, ItemResource resource) {
        return super.isValid(slot, resource) && (resource.getItem() instanceof ThrowableBrewItem);
    }

    public static BrewBagItemHandler get(ItemStack stack) {
        return new BrewBagItemHandler(stack);
    }
}
