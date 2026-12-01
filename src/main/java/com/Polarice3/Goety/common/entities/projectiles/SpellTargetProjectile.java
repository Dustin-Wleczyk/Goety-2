package com.Polarice3.Goety.common.entities.projectiles;

import net.minecraft.core.UUIDUtil;
import com.Polarice3.Goety.utils.EntitySaveData;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import com.Polarice3.Goety.init.ModEntityDataSerializers;
import com.Polarice3.Goety.api.entities.ISpellEntity;
import com.Polarice3.Goety.utils.EntityFinder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.Optional;
import java.util.UUID;

public abstract class SpellTargetProjectile extends Projectile implements ISpellEntity {
    protected static final EntityDataAccessor<Optional<UUID>> OWNER_UNIQUE_ID = SynchedEntityData.defineId(SpellTargetProjectile.class, ModEntityDataSerializers.OPTIONAL_UUID.get());
    protected static final EntityDataAccessor<Integer> OWNER_CLIENT_ID = SynchedEntityData.defineId(SpellTargetProjectile.class, EntityDataSerializers.INT);
    protected static final EntityDataAccessor<Optional<UUID>> TARGET_UNIQUE_ID = SynchedEntityData.defineId(SpellTargetProjectile.class, ModEntityDataSerializers.OPTIONAL_UUID.get());
    protected static final EntityDataAccessor<Integer> TARGET_CLIENT_ID = SynchedEntityData.defineId(SpellTargetProjectile.class, EntityDataSerializers.INT);
    public static final EntityDataAccessor<Float> DATA_EXTRA_DAMAGE = SynchedEntityData.defineId(SpellTargetProjectile.class, EntityDataSerializers.FLOAT);
    public boolean staff = false;

    public SpellTargetProjectile(EntityType<? extends Projectile> p_37248_, Level p_37249_) {
        super(p_37248_, p_37249_);
    }

    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(OWNER_UNIQUE_ID, Optional.empty());
        builder.define(OWNER_CLIENT_ID, -1);
        builder.define(TARGET_UNIQUE_ID, Optional.empty());
        builder.define(TARGET_CLIENT_ID, -1);
        builder.define(DATA_EXTRA_DAMAGE, 0.0F);
    }

    public void readAdditionalSaveData(ValueInput saveInput) {
        super.readAdditionalSaveData(saveInput);
        CompoundTag compound = EntitySaveData.read(saveInput);
        if (compound.contains("Owner")) {
            this.setOwnerId(compound.read("Owner", UUIDUtil.CODEC).orElseThrow());
        }

        if (compound.contains("OwnerClient")){
            this.setOwnerClientId(compound.getIntOr("OwnerClient", 0));
        }

        if (compound.read("Target", UUIDUtil.CODEC).isPresent()) {
            this.setTargetId(compound.read("Target", UUIDUtil.CODEC).orElseThrow());
        }

        if (compound.contains("TargetClient")){
            this.setTargetClientId(compound.getIntOr("TargetClient", 0));
        }
        if (compound.contains("ExtraDamage")) {
            this.setExtraDamage(compound.getFloatOr("ExtraDamage", 0.0F));
        }
        if (compound.contains("staff")) {
            this.staff = compound.getBooleanOr("staff", false);
        }
    }

    public void addAdditionalSaveData(ValueOutput saveOutput) {
        super.addAdditionalSaveData(saveOutput);
        CompoundTag compound = new CompoundTag();
        if (this.getOwnerId() != null) {
            compound.store("Owner", UUIDUtil.CODEC, this.getOwnerId());
        }
        if (this.getOwnerClientId() > -1) {
            compound.putInt("OwnerClient", this.getOwnerClientId());
        }
        if (this.getTargetId() != null) {
            compound.store("Target", UUIDUtil.CODEC, this.getTargetId());
        }
        if (this.getTargetClientId() > -1) {
            compound.putInt("TargetClient", this.getTargetClientId());
        }
        compound.putFloat("ExtraDamage", this.getExtraDamage());
        compound.putBoolean("staff", this.isStaff());
        saveOutput.store(compound);
    }

    public void setStaff(boolean staff){
        this.staff = staff;
    }

    public boolean isStaff(){
        return this.staff;
    }

    @Nullable
    public LivingEntity getOwner() {
        if (!this.level().isClientSide()){
            UUID uuid = this.getOwnerId();
            return uuid == null ? null : EntityFinder.getLivingEntityByUuiD(uuid);
        } else {
            int id = this.getOwnerClientId();
            return id <= -1 ? null : this.level().getEntity(this.getOwnerClientId()) instanceof LivingEntity living ? living : null;
        }
    }

    @Nullable
    public UUID getOwnerUUID() {
        return this.getOwnerId();
    }

    @Nullable
    public UUID getOwnerId() {
        return this.entityData.get(OWNER_UNIQUE_ID).orElse((UUID)null);
    }

    public void setOwnerId(@Nullable UUID p_184754_1_) {
        this.entityData.set(OWNER_UNIQUE_ID, Optional.ofNullable(p_184754_1_));
    }

    public int getOwnerClientId(){
        return this.entityData.get(OWNER_CLIENT_ID);
    }

    public void setOwnerClientId(int id){
        this.entityData.set(OWNER_CLIENT_ID, id);
    }

    @Nullable
    public LivingEntity getTarget() {
        if (!this.level().isClientSide()){
            UUID uuid = this.getTargetId();
            return uuid == null ? null : EntityFinder.getLivingEntityByUuiD(uuid);
        } else {
            int id = this.getTargetClientId();
            return id <= -1 ? null : this.level().getEntity(this.getTargetClientId()) instanceof LivingEntity living ? living : null;
        }
    }

    @Nullable
    public UUID getTargetId() {
        return this.entityData.get(TARGET_UNIQUE_ID).orElse((UUID)null);
    }

    public void setTargetId(@Nullable UUID p_184754_1_) {
        this.entityData.set(TARGET_UNIQUE_ID, Optional.ofNullable(p_184754_1_));
    }

    public int getTargetClientId(){
        return this.entityData.get(TARGET_CLIENT_ID);
    }

    public void setTargetClientId(int id){
        this.entityData.set(TARGET_CLIENT_ID, id);
    }

    public void setOwner(LivingEntity livingEntity){
        if (livingEntity != null) {
            this.setOwnerId(livingEntity.getUUID());
            this.setOwnerClientId(livingEntity.getId());
        }
    }

    public void setTarget(@Nullable LivingEntity livingEntity) {
        if (livingEntity != null) {
            this.setTargetId(livingEntity.getUUID());
            this.setTargetClientId(livingEntity.getId());
        }
    }

    public float getExtraDamage() {
        return this.entityData.get(DATA_EXTRA_DAMAGE);
    }

    public void setExtraDamage(float pDamage) {
        this.entityData.set(DATA_EXTRA_DAMAGE, pDamage);
    }
}
