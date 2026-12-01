package com.Polarice3.Goety.api.items.magic;

import com.Polarice3.Goety.config.MainConfig;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.component.CustomData;

public interface ISoulContainer {
    String SOULS_AMOUNT = "Souls";
    String MAX_SOUL_AMOUNT = "Max Souls";
    int MAX_SOULS = MainConfig.MaxSouls.get();

    default boolean hasMaxAmount() {
        return false;
    }

    default int getMaxSouls() {
        return 0;
    }

    default void setTagTick(ItemStack stack) {
        if (!hasSoulData(stack)) {
            setSoulsAmount(stack, 0);
        }
        if (this.hasMaxAmount()) {
            if (!hasStoredCapacity(stack)) {
                setMaxSoulAmount(stack, this.getMaxSouls());
            }
            int capacity = maximumSouls(stack);
            if (currentSouls(stack) > capacity) {
                setSoulsAmount(stack, capacity);
            }
        }
        if (currentSouls(stack) < 0) {
            setSoulsAmount(stack, 0);
        }
    }

    static boolean hasSoulData(ItemInstance stack) {
        return stack.has(DataComponents.CUSTOM_DATA);
    }

    static boolean hasStoredCapacity(ItemInstance stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).contains(MAX_SOUL_AMOUNT);
    }

    static boolean isFull(ItemInstance stack) {
        if (!hasSoulData(stack) || stack.typeHolder().value() instanceof ISoulContainer container && !container.hasMaxAmount()) {
            return false;
        }
        return currentSouls(stack) == readSoulData(stack, MAX_SOUL_AMOUNT);
    }

    static boolean isEmpty(ItemInstance stack) {
        return currentSouls(stack) == 0;
    }

    private static int readSoulData(ItemInstance stack, String key) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getIntOr(key, 0);
    }

    static int currentSouls(ItemInstance stack) {
        return readSoulData(stack, SOULS_AMOUNT);
    }

    static void setSoulsAmount(ItemStack stack, int souls) {
        if (stack.getItem() instanceof ISoulContainer) {
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt(SOULS_AMOUNT, souls));
        }
    }

    static void decreaseSouls(ItemStack stack, int souls) {
        if (stack.getItem() instanceof ISoulContainer && !isEmpty(stack)) {
            setSoulsAmount(stack, Math.max(currentSouls(stack) - souls, 0));
        }
    }

    static int maximumSouls(ItemInstance stack) {
        return stack.typeHolder().value() instanceof ISoulContainer container && container.hasMaxAmount()
                ? readSoulData(stack, MAX_SOUL_AMOUNT)
                : 0;
    }

    static void setMaxSoulAmount(ItemStack stack, int souls) {
        if (stack.getItem() instanceof ISoulContainer container && container.hasMaxAmount()) {
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt(MAX_SOUL_AMOUNT, souls));
        }
    }

    static void increaseSouls(ItemStack stack, int souls) {
        if (stack.getItem() instanceof ISoulContainer container && hasSoulData(stack) && !isFull(stack)) {
            int newAmount = currentSouls(stack) + souls;
            setSoulsAmount(stack, container.hasMaxAmount() ? Math.min(newAmount, maximumSouls(stack)) : newAmount);
        }
    }
}
