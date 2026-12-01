package com.Polarice3.Goety.common.items.handler;

import com.Polarice3.Goety.api.items.magic.IFocus;
import com.Polarice3.Goety.common.items.magic.FocusPack;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.item.ItemResource;

public final class FocusBagItemHandler extends GoetyItemInventory {
    public FocusBagItemHandler(ItemStack stack, int size) {
        this(forMenuStack(stack), size);
    }

    public FocusBagItemHandler(ItemAccess access, int size) {
        super(access, size, size);
    }

    @Override
    public boolean isValid(int slot, ItemResource resource) {
        return super.isValid(slot, resource) && (resource.getItem() instanceof IFocus);
    }

    public static FocusBagItemHandler get(ItemStack stack) {
        return new FocusBagItemHandler(stack, stack.getItem() instanceof FocusPack ? 21 : 11);
    }
}
