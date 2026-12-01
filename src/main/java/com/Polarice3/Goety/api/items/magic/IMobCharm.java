package com.Polarice3.Goety.api.items.magic;

import net.minecraft.world.item.component.CustomData;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public interface IMobCharm {
    String COOL_DOWN = "CoolDown";

    default void charmTick(ItemStack itemStack) {
        if (!isNotOnCoolDown(itemStack)) {
            decreaseCoolDown(itemStack);
        }
    }

    static boolean isNotOnCoolDown(ItemStack itemStack) {
        return currentCool(itemStack) == 0;
    }

    static int currentCool(ItemStack itemStack) {
        return Math.max(0, itemStack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)
                .copyTag().getIntOr(COOL_DOWN, 0));
    }

    static void setCoolDown(ItemStack itemStack, int ticks) {
        if (itemStack.getItem() instanceof IMobCharm) {
            CustomData.update(DataComponents.CUSTOM_DATA, itemStack, tag -> tag.putInt(COOL_DOWN, Math.max(0, ticks)));
        }
    }

    static void decreaseCoolDown(ItemStack itemStack) {
        int remaining = currentCool(itemStack);
        if (remaining > 0) {
            setCoolDown(itemStack, remaining - 1);
        }
    }

    default boolean mobShouldUse(ServerLevel serverLevel, LivingEntity livingEntity, ItemStack itemStack) {
        return isNotOnCoolDown(itemStack);
    }

    default void mobUse(ServerLevel serverLevel, LivingEntity livingEntity, ItemStack itemStack) {
    }
}
