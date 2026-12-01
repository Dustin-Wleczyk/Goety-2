package com.Polarice3.Goety.common.blocks.entities;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.blocks.VoidSpawnerBlock;
import com.Polarice3.Goety.common.blocks.entities.void_spawner.VoidSpawner;
import com.Polarice3.Goety.common.blocks.entities.void_spawner.VoidSpawnerState;
import com.Polarice3.Goety.common.blocks.properties.ModStateProperties;
import com.Polarice3.Goety.utils.PlayerDetector;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class VoidSpawnerBlockEntity extends BlockEntity implements VoidSpawner.StateAccessor{
    private VoidSpawner voidSpawner;

    public VoidSpawnerBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(ModBlockEntities.VOID_SPAWNER.get(), blockPos, blockState);
        this.voidSpawner = new VoidSpawner(this, PlayerDetector.NO_CREATIVE_PLAYERS, PlayerDetector.EntitySelector.SELECT_FROM_LEVEL);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        input.read(this.voidSpawner.mapCodec()).ifPresent(spawner -> this.voidSpawner = spawner);
        if (this.level != null) {
            this.markUpdated();
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.store(this.voidSpawner.mapCodec(), this.voidSpawner);
    }

    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return this.voidSpawner.getData().getUpdateTag(this.getBlockState().getValue(VoidSpawnerBlock.STATE));
    }

    public void setEntityId(EntityType<?> entityType, RandomSource randomSource) {
        this.voidSpawner.getData().setEntityId(this.voidSpawner, randomSource, entityType);
        this.setChanged();
    }

    public VoidSpawner getVoidSpawner() {
        return this.voidSpawner;
    }

    @Override
    public VoidSpawnerState getState() {
        return !this.getBlockState().hasProperty(ModStateProperties.VOID_SPAWNER_STATE)
                ? VoidSpawnerState.INACTIVE
                : this.getBlockState().getValue(ModStateProperties.VOID_SPAWNER_STATE);
    }

    @Override
    public void setState(Level level, VoidSpawnerState spawnerState) {
        this.setChanged();
        level.setBlockAndUpdate(this.worldPosition, this.getBlockState().setValue(ModStateProperties.VOID_SPAWNER_STATE, spawnerState));
    }

    @Override
    public void markUpdated() {
        this.setChanged();
        if (this.level != null) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
        }

    }
}
