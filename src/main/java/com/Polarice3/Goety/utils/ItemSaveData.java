package com.Polarice3.Goety.utils;

import com.mojang.serialization.Dynamic;
import net.minecraft.SharedConstants;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;

public final class ItemSaveData {
    private static final int FORGE_1_20_1_DATA_VERSION = 3465;

    private ItemSaveData() {
    }

    public static ItemStack read(ValueInput input, String key) {
        return input.read(key, CompoundTag.CODEC).map(tag -> readStack(tag, input.lookup())).orElse(ItemStack.EMPTY);
    }

    public static NonNullList<ItemStack> readItems(ValueInput input, int size) {
        var items = NonNullList.withSize(size, ItemStack.EMPTY);
        for (CompoundTag entry : input.listOrEmpty("Items", CompoundTag.CODEC)) {
            int slot = entry.getIntOr("Slot", -1);
            if (slot >= 0 && slot < size) {
                items.set(slot, readStack(entry, input.lookup()));
            }
        }
        return items;
    }

    public static Tag writeStack(ItemStack stack, HolderLookup.Provider registries) {
        return ItemStack.OPTIONAL_CODEC.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), stack).getOrThrow();
    }

    public static ItemStack readStack(CompoundTag tag, HolderLookup.Provider registries) {
        Tag contents = tag;
        if (tag.contains("Count") || tag.contains("tag")) {
            int oldVersion = NbtUtils.getDataVersion(tag, FORGE_1_20_1_DATA_VERSION);
            int currentVersion = SharedConstants.getCurrentVersion().dataVersion().version();
            contents = DataFixers.getDataFixer().update(References.ITEM_STACK,
                    new Dynamic<>(NbtOps.INSTANCE, tag), oldVersion, currentVersion).getValue();
        }
        return ItemStack.OPTIONAL_CODEC.parse(registries.createSerializationContext(NbtOps.INSTANCE), contents)
                .result().orElse(ItemStack.EMPTY);
    }
}
