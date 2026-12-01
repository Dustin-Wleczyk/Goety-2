package com.Polarice3.Goety.common.blocks.entities;

import com.Polarice3.Goety.utils.EntitySaveData;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public abstract class SaveBlockEntity extends BlockEntity {
    public BlockState oldBlock;
    public BlockEntity oldBlockEntity;

    public SaveBlockEntity(BlockEntityType<?> p_155228_, BlockPos p_155229_, BlockState p_155230_) {
        super(p_155228_, p_155229_, p_155230_);
    }

    public void recreateBlockEntity(CompoundTag tag) {
        if (this.level != null) {
            if (this.oldBlockEntity != null && this.level.getBlockEntity(this.getBlockPos()) != null) {
                this.level.setBlockAndUpdate(this.getBlockPos(), this.oldBlock);
                if (this.level.getBlockEntity(this.getBlockPos()) != null){
                    BlockEntity blockEntity = this.level.getBlockEntity(this.getBlockPos());
                    if (blockEntity != null) {
                        blockEntity.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, this.level.registryAccess(), tag));
                    }
                }
            }
        }
        this.setChanged();
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return this.writeNetwork(super.getUpdateTag(registries));
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        this.readNetwork(EntitySaveData.read(input));
        super.loadAdditional(input);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        output.store(this.writeNetwork(new CompoundTag()));
        super.saveAdditional(output);
    }

    public void readNetwork(CompoundTag tag) {
        if (tag.contains("BlockState")) {
            HolderGetter<Block> holdergetter = this.level != null ? this.level.holderLookup(Registries.BLOCK) : BuiltInRegistries.BLOCK;
            this.oldBlock = NbtUtils.readBlockState(holdergetter, tag.getCompoundOrEmpty("BlockState"));
        }
        tag.getCompound("BlockEntity").ifPresent(this::recreateBlockEntity);
    }

    public CompoundTag writeNetwork(CompoundTag tag) {
        if (this.oldBlock != null) {
            tag.put("BlockState", NbtUtils.writeBlockState(this.oldBlock));
        }
        if (this.oldBlockEntity != null && this.level != null) {
            tag.put("BlockEntity", this.oldBlockEntity.saveWithFullMetadata(this.level.registryAccess()));
        }
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
