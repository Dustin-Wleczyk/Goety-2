package com.Polarice3.Goety.common.items.magic;

import net.minecraft.world.item.ItemStackTemplate;

import javax.annotation.Nullable;

public class FullSpentTotem extends TotemOfSouls {
    public FullSpentTotem(int maxSouls, Properties properties) {
        super(maxSouls, properties);
    }

    @Override
    protected @Nullable ItemStackTemplate getSpentRemainder() {
        return null;
    }
}
