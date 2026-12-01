package com.Polarice3.Goety.utils;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

public final class LinkedServantData {
    private LinkedServantData() {
    }

    public static List<UUID> read(ItemStack stack, String key) {
        CustomData data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        return read(data.copyTag(), key);
    }

    public static List<UUID> read(CompoundTag tag, String key) {
        ListTag list = tag.getListOrEmpty(key);
        var ids = new LinkedHashSet<UUID>();
        for (int i = 0; i < list.size(); i++) {
            String value = list.getStringOr(i, "");
            try {
                ids.add(UUID.fromString(value));
            } catch (IllegalArgumentException ignored) {
                // A malformed entry must not prevent the other links from loading.
            }
        }
        return List.copyOf(ids);
    }

    public static void write(CompoundTag tag, String key, Collection<UUID> ids) {
        if (ids.isEmpty()) {
            tag.remove(key);
            return;
        }
        ListTag list = new ListTag();
        ids.stream().distinct().map(UUID::toString).map(StringTag::valueOf).forEach(list::add);
        tag.put(key, list);
    }

    public static void update(ItemStack stack, String key, Consumer<Collection<UUID>> change) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
            var ids = new LinkedHashSet<>(read(tag, key));
            change.accept(ids);
            write(tag, key, ids);
        });
    }
}
