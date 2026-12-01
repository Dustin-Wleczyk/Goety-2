package com.Polarice3.Goety.common.blocks.entities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.players.OldUsersConverter;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public abstract class OwnedSkullBlockEntity extends SkullBlockEntity {
    private @Nullable UUID ownerId;
    private @Nullable String legacyOwner;
    private @Nullable String customName;

    protected OwnedSkullBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.ownerId = input.read("Owner", UUIDUtil.CODEC).orElse(null);
        this.legacyOwner = this.ownerId == null ? input.getString("Owner").filter(name -> !name.isEmpty()).orElse(null) : null;
        this.customName = input.getString("mod_custom_name").orElse(null);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (this.ownerId != null) {
            output.store("Owner", UUIDUtil.CODEC, this.ownerId);
        } else if (this.legacyOwner != null) {
            output.putString("Owner", this.legacyOwner);
        }
        if (this.customName != null && !this.customName.isEmpty()) {
            output.putString("mod_custom_name", this.customName);
        }
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (this.legacyOwner != null && this.level instanceof ServerLevel serverLevel) {
            UUID upgraded = OldUsersConverter.convertMobOwnerIfNecessary(serverLevel.getServer(), this.legacyOwner);
            if (upgraded != null) {
                this.setOwnerId(upgraded);
            }
        }
    }

    public void setCustomName(@Nullable String name) {
        this.customName = name;
        this.setChanged();
    }

    @Nullable
    public String getCustomName() {
        return this.customName;
    }

    @Nullable
    public UUID getOwnerId() {
        return this.ownerId;
    }

    public void setOwnerId(@Nullable UUID ownerId) {
        this.ownerId = ownerId;
        this.legacyOwner = null;
        this.setChanged();
    }

    public void setOwner(LivingEntity owner) {
        this.setOwnerId(owner.getUUID());
    }

    @Nullable
    public LivingEntity getTrueOwner() {
        return this.getPlayer();
    }

    @Nullable
    public Player getPlayer() {
        return this.ownerId == null || this.level == null ? null : this.level.getPlayerByUUID(this.ownerId);
    }
}
