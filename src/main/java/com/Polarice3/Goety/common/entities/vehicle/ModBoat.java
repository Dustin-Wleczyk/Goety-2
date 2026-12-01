package com.Polarice3.Goety.common.entities.vehicle;

import com.Polarice3.Goety.common.blocks.ModBlocks;
import com.Polarice3.Goety.common.entities.ModEntityType;
import com.Polarice3.Goety.common.items.ModItems;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.function.IntFunction;
import java.util.function.Supplier;

public class ModBoat extends Boat {
    private static final EntityDataAccessor<Integer> DATA_ID_TYPE = SynchedEntityData.defineId(ModBoat.class, EntityDataSerializers.INT);

    public ModBoat(EntityType<? extends Boat> type, Level level) {
        this(type, level, new VariantDrop());
    }

    private ModBoat(EntityType<? extends Boat> type, Level level, VariantDrop drop) {
        super(type, level, drop);
        drop.item = () -> itemFor(this.getModBoatType());
    }

    public ModBoat(Level level, double x, double y, double z) {
        this(ModEntityType.MOD_BOAT.get(), level);
        this.setInitialPos(x, y, z);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ID_TYPE, Type.HAUNTED.ordinal());
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("Type", Type.CODEC, this.getModBoatType());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setType(input.read("Type", Type.CODEC).orElse(Type.HAUNTED));
    }

    public void setType(Type type) {
        this.entityData.set(DATA_ID_TYPE, type.ordinal());
    }

    public Type getModBoatType() {
        return Type.byId(this.entityData.get(DATA_ID_TYPE));
    }

    private static Item itemFor(Type variant) {
        return switch (variant) {
            case HAUNTED -> ModItems.HAUNTED_BOAT.get();
            case ROTTEN -> ModItems.ROTTEN_BOAT.get();
            case MARSH -> ModItems.MARSH_BOAT.get();
            case WINDSWEPT -> ModItems.WINDSWEPT_BOAT.get();
            case PINE -> ModItems.PINE_BOAT.get();
            case CHORUS -> ModItems.CHORUS_BOAT.get();
            case CORRUPT_CHORUS -> ModItems.CORRUPT_CHORUS_BOAT.get();
        };
    }

    // The native boat resolves its drop supplier after construction.
    static final class VariantDrop implements Supplier<Item> {
        Supplier<Item> item;

        @Override
        public Item get() {
            return this.item.get();
        }
    }

    public enum Type implements StringRepresentable {
        HAUNTED(ModBlocks.HAUNTED_PLANKS.get(), "haunted"),
        ROTTEN(ModBlocks.ROTTEN_PLANKS.get(), "rotten"),
        MARSH(ModBlocks.MARSH_PLANKS.get(), "marsh"),
        WINDSWEPT(ModBlocks.WINDSWEPT_PLANKS.get(), "windswept"),
        PINE(ModBlocks.PINE_PLANKS.get(), "pine"),
        CHORUS(ModBlocks.CHORUS_PLANKS.get(), "chorus"),
        CORRUPT_CHORUS(ModBlocks.CORRUPT_CHORUS_PLANKS.get(), "corrupt_chorus");

        private final String name;
        private final Block planks;
        public static final StringRepresentable.EnumCodec<ModBoat.Type> CODEC = StringRepresentable.fromEnum(ModBoat.Type::values);
        private static final IntFunction<ModBoat.Type> BY_ID = ByIdMap.continuous(Enum::ordinal, values(), ByIdMap.OutOfBoundsStrategy.ZERO);

        private Type(Block p_i48146_3_, String p_i48146_4_) {
            this.name = p_i48146_4_;
            this.planks = p_i48146_3_;
        }

        public String getSerializedName() {
            return this.name;
        }

        public String getName() {
            return this.name;
        }

        public Block getPlanks() {
            return this.planks;
        }

        public String toString() {
            return this.name;
        }

        public static ModBoat.Type byId(int p_38431_) {
            return BY_ID.apply(p_38431_);
        }

        public static ModBoat.Type byName(String p_38433_) {
            return CODEC.byName(p_38433_, HAUNTED);
        }
    }
}
