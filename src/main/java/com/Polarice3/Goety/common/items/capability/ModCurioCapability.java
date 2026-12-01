package com.Polarice3.Goety.common.items.capability;

import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.type.capability.ICurio;

public class ModCurioCapability implements ICurio {
    private final ItemStack stack;

    public ModCurioCapability(ItemStack stack) {
        this.stack = stack;
    }

    @Override
    public ItemStack getStack() {
        return stack;
    }
}
