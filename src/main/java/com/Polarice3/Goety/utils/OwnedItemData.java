package com.Polarice3.Goety.utils;

import net.minecraft.ChatFormatting;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;
import java.util.function.Consumer;

public final class OwnedItemData {
    private OwnedItemData() {
    }

    public static CompoundTag read(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }

    public static void setOwner(@Nullable LivingEntity owner, ItemStack stack) {
        if (owner != null) {
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
                tag.store("owner", UUIDUtil.CODEC, owner.getUUID());
                tag.putString("owner_name", owner.getDisplayName().getString());
            });
        }
    }

    public static void clearOwner(ItemStack stack) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
            tag.remove("owner");
            tag.remove("owner_name");
        });
    }

    @Nullable
    public static UUID getOwner(ItemStack stack) {
        return read(stack).read("owner", UUIDUtil.CODEC).orElse(null);
    }

    public static void appendField(CompoundTag tag, String key, String translationKey, Consumer<Component> tooltip) {
        tag.getString(key).ifPresent(name -> tooltip.accept(Component.translatable(translationKey)
                .append(Component.literal(name)).withStyle(ChatFormatting.GRAY)));
    }
}
