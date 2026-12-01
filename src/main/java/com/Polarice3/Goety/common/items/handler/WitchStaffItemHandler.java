package com.Polarice3.Goety.common.items.handler;

import com.Polarice3.Goety.common.items.brew.BrewItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.item.ItemResource;

public final class WitchStaffItemHandler extends GoetyItemInventory {
    public WitchStaffItemHandler(ItemStack stack) {
        this(forMenuStack(stack));
    }

    public WitchStaffItemHandler(ItemAccess access) {
        super(access, 1, Item.ABSOLUTE_MAX_STACK_SIZE);
    }

    @Override
    public boolean isValid(int slot, ItemResource resource) {
        return super.isValid(slot, resource) && (resource.getItem() instanceof BrewItem);
    }

    public static WitchStaffItemHandler get(ItemStack stack) {
        return new WitchStaffItemHandler(stack);
    }
}
