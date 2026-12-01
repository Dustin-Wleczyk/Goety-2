package com.Polarice3.Goety.common.blocks.entities;

import com.Polarice3.Goety.utils.EntitySaveData;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public abstract class ModBlockEntity extends ChunkLoadBlockEntity {

    public ModBlockEntity(BlockEntityType<?> p_155228_, BlockPos p_155229_, BlockState p_155230_) {
        super(p_155228_, p_155229_, p_155230_);
    }

    public void readNetwork(CompoundTag compoundNBT) {
    }

    public CompoundTag writeNetwork(CompoundTag tag) {
        return tag;
    }

    protected void readNetworkFields(ValueInput input) {
        this.readNetwork(EntitySaveData.read(input));
    }

    protected void writeNetworkFields(ValueOutput output) {
        output.store(this.writeNetwork(new CompoundTag()));
    }

    @Override
    public void onDataPacket(Connection connection, ValueInput input) {
        this.readNetworkFields(input);
    }

    @Override
    public void handleUpdateTag(ValueInput input) {
        super.loadAdditional(input);
        this.readNetworkFields(input);
    }

    @Override
    public @NotNull CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, registries);
        this.writeNetworkFields(output);
        return super.getUpdateTag(registries).merge(output.buildResult());
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        this.readNetworkFields(input);
        super.loadAdditional(input);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        this.writeNetworkFields(output);
        super.saveAdditional(output);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    public void markUpdated() {
        this.setChanged();
        if (this.getLevel() != null) {
            this.getLevel().sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
        }
    }
}
