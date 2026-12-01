package com.Polarice3.Goety.api.entities.ally.illager;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import com.Polarice3.Goety.utils.EntitySaveData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.npc.InventoryCarrier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public interface ILooter extends InventoryCarrier {

    default List<ItemStack> itemsInInv(Predicate<ItemStack> predicate){
        List<ItemStack> list = new ArrayList<>();
        SimpleContainer simplecontainer = this.getInventory();
        int i = simplecontainer.getContainerSize();
        for (int j = 0; j < i; ++j) {
            ItemStack itemStack = simplecontainer.getItem(j);
            if (!itemStack.isEmpty() && predicate.test(itemStack)) {
                list.add(itemStack);
            }
        }
        return list;
    }

    default int getItemAmount(Predicate<ItemStack> predicate) {
        if (this.itemsInInv(predicate).isEmpty()) {
            return 0;
        }
        return this.itemsInInv(predicate).size();
    }

    default boolean hasItem(Predicate<ItemStack> predicate) {
        return this.getItemAmount(predicate) > 0;
    }

    @Nullable
    default BlockPos getChestPos() {
        return null;
    }

    default void setChestPos(@Nullable BlockPos chestPos) {
    }

    default ResourceKey<Level> getChestLevel() {
        Identifier resourcelocation = Identifier.parse(this.getChestDim());
        return ResourceKey.create(Registries.DIMENSION, resourcelocation);
    }

    default String getChestDim() {
        return Level.OVERWORLD.identifier().toString();
    }

    default void setChestDim(String string) {
    }

    default void setChestDim(ResourceKey<Level> resourceKey) {
        this.setChestDim(resourceKey.identifier().toString());
    }

    @Nullable
    default BlockPos getDumpChestPos() {
        return null;
    }

    default void setDumpChestPos(@Nullable BlockPos chestPos) {
    }

    default ResourceKey<Level> getDumpChestLevel() {
        Identifier resourcelocation = Identifier.parse(this.getDumpChestDim());
        return ResourceKey.create(Registries.DIMENSION, resourcelocation);
    }

    default String getDumpChestDim() {
        return Level.OVERWORLD.identifier().toString();
    }

    default void setDumpChestDim(String string) {
    }

    default void setDumpChestDim(ResourceKey<Level> resourceKey) {
        this.setDumpChestDim(resourceKey.identifier().toString());
    }

    default void readLooterData(CompoundTag compound){
        if (compound.contains("ChestPos")){
            compound.read("ChestPos", EntitySaveData.SAVED_BLOCK_POS).ifPresent(this::setChestPos);
            if (compound.contains("ChestDim")){
                compound.getString("ChestDim").filter(dim -> Identifier.tryParse(dim) != null).ifPresent(this::setChestDim);
            }
        }
        if (compound.contains("DumpChestPos")){
            compound.read("DumpChestPos", EntitySaveData.SAVED_BLOCK_POS).ifPresent(this::setDumpChestPos);
            if (compound.contains("DumpChestDim")){
                compound.getString("DumpChestDim").filter(dim -> Identifier.tryParse(dim) != null).ifPresent(this::setDumpChestDim);
            }
        }
    }

    default void saveLooterData(CompoundTag compound){
        if (this.getChestPos() != null) {
            compound.store("ChestPos", EntitySaveData.SAVED_BLOCK_POS, this.getChestPos());
            compound.putString("ChestDim", this.getChestDim());
        }
        if (this.getDumpChestPos() != null) {
            compound.store("DumpChestPos", EntitySaveData.SAVED_BLOCK_POS, this.getDumpChestPos());
            compound.putString("DumpChestDim", this.getDumpChestDim());
        }
    }
}
