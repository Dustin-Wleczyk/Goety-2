package com.Polarice3.Goety.common.entities.util;

import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.core.UUIDUtil;
import com.Polarice3.Goety.utils.EntitySaveData;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import com.Polarice3.Goety.api.entities.ISpellEntity;
import com.Polarice3.Goety.utils.ServerParticleUtil;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.common.Tags;

import javax.annotation.Nullable;
import java.util.UUID;

public abstract class AbstractTrap extends Entity implements ISpellEntity, OwnableEntity {

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (!this.isInvulnerableToBase(source)) {
            this.markHurt();
        }
        return false;
    }

    private int duration = 100;
    public LivingEntity owner;
    private UUID ownerUniqueId;
    private static final EntityDataAccessor<ParticleOptions> DATA_PARTICLE = SynchedEntityData.defineId(AbstractTrap.class, EntityDataSerializers.PARTICLE);
    public double xSpeed = 0.0D;
    public double ySpeed = 0.0D;
    public double zSpeed = 0.0D;

    public AbstractTrap(EntityType<?> entityTypeIn, Level worldIn) {
        super(entityTypeIn, worldIn);
        this.noPhysics = true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_PARTICLE, ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, 0xFFFFFFFF));
    }

    @Override
    protected void readAdditionalSaveData(ValueInput saveInput) {
        CompoundTag compound = EntitySaveData.read(saveInput);
        if (compound.contains("Duration")) {
            this.duration = compound.getIntOr("Duration", 0);
        }
        if (compound.read("Owner", UUIDUtil.CODEC).isPresent()) {
            this.ownerUniqueId = compound.read("Owner", UUIDUtil.CODEC).orElseThrow();
        }
        if (compound.contains("XSpeed")) {
            this.xSpeed = compound.getDoubleOr("XSpeed", 0.0D);
        }
        if (compound.contains("YSpeed")) {
            this.ySpeed = compound.getDoubleOr("YSpeed", 0.0D);
        }
        if (compound.contains("ZSpeed")) {
            this.zSpeed = compound.getDoubleOr("ZSpeed", 0.0D);
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput saveOutput) {
        CompoundTag compound = new CompoundTag();
        compound.putInt("Duration", this.duration);
        if (this.ownerUniqueId != null) {
            compound.store("Owner", UUIDUtil.CODEC, this.ownerUniqueId);
        }
        compound.putDouble("XSpeed", this.xSpeed);
        compound.putDouble("YSpeed", this.ySpeed);
        compound.putDouble("ZSpeed", this.zSpeed);
        saveOutput.store(compound);
    }

    public int getDuration() {
        return this.duration;
    }

    public void setDuration(int durationIn) {
        this.duration = durationIn;
    }

    public void setOwner(@Nullable LivingEntity ownerIn) {
        this.owner = ownerIn;
        this.ownerUniqueId = ownerIn == null ? null : ownerIn.getUUID();
    }

    @Nullable
    public UUID getOwnerUUID() {
        return this.ownerUniqueId;
    }

    @Override
    public @Nullable EntityReference<LivingEntity> getOwnerReference() {
        UUID owner = this.getOwnerUUID();
        return owner == null ? null : EntityReference.of(owner);
    }

    @Nullable
    public LivingEntity getOwner() {
        if (this.owner == null && this.ownerUniqueId != null && this.level() instanceof ServerLevel) {
            Entity entity = ((ServerLevel)this.level()).getEntity(this.ownerUniqueId);
            if (entity instanceof LivingEntity) {
                this.owner = (LivingEntity)entity;
            }
        }

        return this.owner;
    }

    public float radius(){
        return 3.0F;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getParticle() != null) {
            if (this.level() instanceof ServerLevel serverWorld) {
                ParticleOptions iparticledata = this.getParticle();
                ServerParticleUtil.circularParticles(serverWorld, iparticledata, this.getX(), this.getY(), this.getZ(), this.xSpeed, this.ySpeed, this.zSpeed, this.radius() / 2.0F);
            }
        }
        if (this.getOwner() != null && this.getOwner().getType().builtInRegistryHolder().is(Tags.EntityTypes.BOSSES)){
            if (this.getOwner().isDeadOrDying()){
                this.discard();
            }
        }
    }

    @Nullable
    public ParticleOptions getParticle() {
        return this.getEntityData().get(DATA_PARTICLE);
    }

    public void setParticle(ParticleOptions pParticleData) {
        this.getEntityData().set(DATA_PARTICLE, pParticleData);
    }

    public void setParticleSpeed(double xSpeed, double ySpeed, double zSpeed){
        this.xSpeed = xSpeed;
        this.ySpeed = ySpeed;
        this.zSpeed = zSpeed;
    }

    public PushReaction getPistonPushReaction() {
        return PushReaction.IGNORE_ENTITY;
    }

}
