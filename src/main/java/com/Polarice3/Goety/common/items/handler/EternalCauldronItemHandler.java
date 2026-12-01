package com.Polarice3.Goety.common.items.handler;

import com.Polarice3.Goety.common.items.brew.BrewItem;
import com.Polarice3.Goety.common.items.brew.ThrowableBrewItem;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.ThrowablePotionItem;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.item.ItemResource;

public final class EternalCauldronItemHandler extends GoetyItemInventory {
    public EternalCauldronItemHandler() {
        this(ItemStack.EMPTY);
    }

    public EternalCauldronItemHandler(ItemStack stack) {
        this(forMenuStack(stack));
    }

    public EternalCauldronItemHandler(ItemAccess access) {
        super(access, 1, 1);
    }

    @Override
    public boolean isValid(int slot, ItemResource resource) {
        return super.isValid(slot, resource) && ((resource.getItem() instanceof PotionItem && !(resource.getItem() instanceof ThrowablePotionItem))
                || (resource.getItem() instanceof BrewItem && !(resource.getItem() instanceof ThrowableBrewItem)));
    }

    public static EternalCauldronItemHandler get(ItemStack stack) {
        return new EternalCauldronItemHandler(stack);
    }
}
