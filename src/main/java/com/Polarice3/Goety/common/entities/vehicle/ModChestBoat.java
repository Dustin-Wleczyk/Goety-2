package com.Polarice3.Goety.common.entities.vehicle;

import com.Polarice3.Goety.common.entities.ModEntityType;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.utils.LegacySaveData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.boat.ChestBoat;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class ModChestBoat extends ChestBoat {
    private static final EntityDataAccessor<Integer> DATA_ID_TYPE = SynchedEntityData.defineId(ModChestBoat.class, EntityDataSerializers.INT);

    public ModChestBoat(EntityType<? extends ChestBoat> type, Level level) {
        this(type, level, new ModBoat.VariantDrop());
    }

    private ModChestBoat(EntityType<? extends ChestBoat> type, Level level, ModBoat.VariantDrop drop) {
        super(type, level, drop);
        drop.item = () -> itemFor(this.getModBoatType());
    }

    public ModChestBoat(Level level, double x, double y, double z) {
        this(ModEntityType.MOD_CHEST_BOAT.get(), level);
        this.setInitialPos(x, y, z);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ID_TYPE, ModBoat.Type.HAUNTED.ordinal());
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("Type", ModBoat.Type.CODEC, this.getModBoatType());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setType(input.read("Type", ModBoat.Type.CODEC).orElse(ModBoat.Type.HAUNTED));
        if (this.getContainerLootTable() == null) {
            for (CompoundTag entry : input.listOrEmpty("Items", CompoundTag.CODEC)) {
                int slot = entry.getIntOr("Slot", -1);
                if (slot >= 0 && slot < this.getContainerSize() && (entry.contains("Count") || entry.contains("tag"))) {
                    this.getItemStacks().set(slot, LegacySaveData.readItem(input, entry));
                }
            }
        }
    }

    public void setType(ModBoat.Type type) {
        this.entityData.set(DATA_ID_TYPE, type.ordinal());
    }

    public ModBoat.Type getModBoatType() {
        return ModBoat.Type.byId(this.entityData.get(DATA_ID_TYPE));
    }

    private static Item itemFor(ModBoat.Type variant) {
        return switch (variant) {
            case HAUNTED -> ModItems.HAUNTED_CHEST_BOAT.get();
            case ROTTEN -> ModItems.ROTTEN_CHEST_BOAT.get();
            case MARSH -> ModItems.MARSH_CHEST_BOAT.get();
            case WINDSWEPT -> ModItems.WINDSWEPT_CHEST_BOAT.get();
            case PINE -> ModItems.PINE_CHEST_BOAT.get();
            case CHORUS -> ModItems.CHORUS_CHEST_BOAT.get();
            case CORRUPT_CHORUS -> ModItems.CORRUPT_CHORUS_CHEST_BOAT.get();
        };
    }
}
