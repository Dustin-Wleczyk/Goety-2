package com.Polarice3.Goety.common.blocks.entities;

import com.Polarice3.Goety.api.blocks.entities.IOwnedBlock;
import com.Polarice3.Goety.utils.EntityFinder;
import com.Polarice3.Goety.utils.EntitySaveData;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;
import java.util.UUID;

public abstract class OwnedBlockEntity extends ChunkLoadBlockEntity implements IOwnedBlock {
    private UUID ownerUUID;
    private int ownerID;

    public OwnedBlockEntity(BlockEntityType<?> p_155228_, BlockPos p_155229_, BlockState p_155230_) {
        super(p_155228_, p_155229_, p_155230_);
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
        tag.read("Owner", UUIDUtil.CODEC).ifPresent(this::setOwnerUUID);
        tag.getInt("OwnerID").ifPresent(this::setOwnerId);
    }

    public CompoundTag writeNetwork(CompoundTag tag) {
        if (this.getOwnerUUID() != null) {
            tag.store("Owner", UUIDUtil.CODEC, this.getOwnerUUID());
        }
        tag.putInt("OwnerID", this.getOwnerId());
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Nullable
    public UUID getOwnerUUID() {
        return this.ownerUUID;
    }

    public void setOwnerUUID(@Nullable UUID p_184754_1_) {
        this.ownerUUID = p_184754_1_;
    }

    public int getOwnerId() {
        return this.ownerID;
    }

    public void setOwnerId(int p_184754_1_) {
        this.ownerID = p_184754_1_;
    }

    public void setOwner(LivingEntity livingEntity){
        this.setOwnerUUID(livingEntity.getUUID());
        this.setOwnerId(livingEntity.getId());
    }

    @Nullable
    public LivingEntity getTrueOwner() {
        if (this.level != null) {
            if (!this.level.isClientSide()){
                UUID uuid = this.getOwnerUUID();
                return uuid == null ? null : EntityFinder.getLivingEntityByUuiD(uuid);
            } else {
                int id = this.getOwnerId();
                return id <= -1 ? null : this.level.getEntity(this.getOwnerId()) instanceof LivingEntity living ? living : null;
            }
        } else {
            return null;
        }
    }

    @Nullable
    public Player getPlayer(){
        if (this.level != null) {
            if (!this.level.isClientSide()) {
                if (this.getTrueOwner() instanceof Player player) {
                    return player;
                }
            } else {
                if (this.getOwnerUUID() != null) {
                    return this.level.getPlayerByUUID(this.getOwnerUUID());
                }
            }
        }
        return null;
    }

    @Override
    public void onDataPacket(Connection connection, ValueInput input) {
        this.readNetwork(EntitySaveData.read(input));
    }

    public boolean screenView(){
        return true;
    }

    @Override
    public void handleUpdateTag(ValueInput input) {
        super.loadAdditional(input);
        this.readNetwork(EntitySaveData.read(input));
    }
}
