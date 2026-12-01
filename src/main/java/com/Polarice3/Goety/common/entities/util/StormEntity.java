package com.Polarice3.Goety.common.entities.util;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.PushReaction;

public class StormEntity extends Entity {

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (!this.isInvulnerableToBase(source)) {
            this.markHurt();
        }
        return false;
    }


    public StormEntity(EntityType<?> entityTypeIn, Level worldIn) {
        super(entityTypeIn, worldIn);
        this.noPhysics = true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {

    }

    @Override
    protected void readAdditionalSaveData(ValueInput saveInput) {

    }

    @Override
    protected void addAdditionalSaveData(ValueOutput saveOutput) {

    }

    public void tick() {
        super.tick();
        if (!this.level().isClientSide()) {
            ServerLevel serverWorld = (ServerLevel) this.level();
            if (this.tickCount % 20 == 0) {
                if (!serverWorld.isThundering()) {
                    serverWorld.getServer().setWeatherParameters(0, 6000, true, true);
                }
                this.discard();
            }
        }
    }

    public PushReaction getPistonPushReaction() {
        return PushReaction.IGNORE_ENTITY;
    }

}
