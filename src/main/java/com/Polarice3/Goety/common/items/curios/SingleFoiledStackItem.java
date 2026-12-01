package com.Polarice3.Goety.common.items.curios;

import net.minecraft.world.item.ItemStack;

public class SingleFoiledStackItem extends SingleStackItem {

    public SingleFoiledStackItem(Properties properties) {
        super(properties);
    }

    public boolean isFoil(ItemStack p_43138_) {
        return true;
    }

}
