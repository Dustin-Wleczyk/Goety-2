package com.Polarice3.Goety.common.items.handler;

import com.Polarice3.Goety.api.items.magic.IFocus;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.item.ItemResource;

public final class SoulUsingItemHandler extends GoetyItemInventory {
    public SoulUsingItemHandler(ItemStack stack) {
        this(forMenuStack(stack));
    }

    public SoulUsingItemHandler(ItemAccess access) {
        super(access, 1, 1);
    }

    @Override
    public boolean isValid(int slot, ItemResource resource) {
        return super.isValid(slot, resource) && (resource.getItem() instanceof IFocus);
    }

    public static SoulUsingItemHandler get(ItemStack stack) {
        return new SoulUsingItemHandler(stack);
    }
}
