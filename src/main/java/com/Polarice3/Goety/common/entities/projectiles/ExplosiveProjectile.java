package com.Polarice3.Goety.common.entities.projectiles;

import net.minecraft.world.phys.Vec3;
import com.Polarice3.Goety.utils.EntitySaveData;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import com.Polarice3.Goety.api.entities.ISpellEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.hurtingprojectile.Fireball;
import net.minecraft.world.level.Level;

public abstract class ExplosiveProjectile extends Fireball implements ISpellEntity {
    private static final EntityDataAccessor<Boolean> DATA_UPGRADED = SynchedEntityData.defineId(ExplosiveProjectile.class, EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<Boolean> DATA_DANGEROUS = SynchedEntityData.defineId(ExplosiveProjectile.class, EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<Float> DATA_EXPLOSION = SynchedEntityData.defineId(ExplosiveProjectile.class, EntityDataSerializers.FLOAT);
    public static final EntityDataAccessor<Float> DATA_DAMAGE = SynchedEntityData.defineId(ExplosiveProjectile.class, EntityDataSerializers.FLOAT);
    public static final EntityDataAccessor<Float> DATA_EXTRA_DAMAGE = SynchedEntityData.defineId(ExplosiveProjectile.class, EntityDataSerializers.FLOAT);
    public static final EntityDataAccessor<Integer> DATA_FIERY = SynchedEntityData.defineId(ExplosiveProjectile.class, EntityDataSerializers.INT);

    public ExplosiveProjectile(EntityType<? extends ExplosiveProjectile> entityType, Level level) {
        super(entityType, level);
    }

    public ExplosiveProjectile(EntityType<? extends ExplosiveProjectile> entityType, double x, double y, double z, double xPower, double yPower, double zPower, Level level) {
        super(entityType, x, y, z, new Vec3(xPower, yPower, zPower), level);
    }

    public ExplosiveProjectile(EntityType<? extends ExplosiveProjectile> entityType, LivingEntity shooter, double xPower, double yPower, double zPower, Level level) {
        super(entityType, shooter, new Vec3(xPower, yPower, zPower), level);
    }

    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_UPGRADED, false);
        builder.define(DATA_DANGEROUS, this.defaultDangerous());
        builder.define(DATA_EXTRA_DAMAGE, 0.0F);
        builder.define(DATA_FIERY, 0);
        this.defaultExplosionAndDamage(builder);
    }

    public void defaultExplosionAndDamage(SynchedEntityData.Builder builder){
        builder.define(DATA_EXPLOSION, 1.0F);
        builder.define(DATA_DAMAGE, 6.0F);
    }

    public boolean defaultDangerous(){
        return false;
    }

    public boolean isDangerous() {
        return this.entityData.get(DATA_DANGEROUS);
    }

    public void setDangerous(boolean pDangerous) {
        this.entityData.set(DATA_DANGEROUS, pDangerous);
    }

    public float getExplosionPower() {
        return this.entityData.get(DATA_EXPLOSION);
    }

    public void setExplosionPower(float pExplosionPower){
        this.entityData.set(DATA_EXPLOSION, pExplosionPower);
    }

    public float getDamage() {
        return this.entityData.get(DATA_DAMAGE);
    }

    public void setDamage(float pDamage) {
        this.entityData.set(DATA_DAMAGE, pDamage);
    }

    public float getExtraDamage() {
        return this.entityData.get(DATA_EXTRA_DAMAGE);
    }

    public void setExtraDamage(float extra) {
        this.entityData.set(DATA_EXTRA_DAMAGE, extra);
    }

    public int getFiery() {
        return this.entityData.get(DATA_FIERY);
    }

    public void setFiery(int fiery) {
        this.entityData.set(DATA_FIERY, fiery);
    }

    public boolean isUpgraded() {
        return this.entityData.get(DATA_UPGRADED);
    }

    public void setUpgraded(boolean upgraded) {
        this.entityData.set(DATA_UPGRADED, upgraded);
    }

    public void addAdditionalSaveData(ValueOutput saveOutput) {
        super.addAdditionalSaveData(saveOutput);
        CompoundTag pCompound = new CompoundTag();
        pCompound.putFloat("ExplosionPower", this.getExplosionPower());
        pCompound.putFloat("Damage", this.getDamage());
        pCompound.putFloat("ExtraDamage", this.getExtraDamage());
        pCompound.putInt("Fiery", this.getFiery());
        pCompound.putBoolean("Dangerous", this.isDangerous());
        pCompound.putBoolean("Upgraded", this.isUpgraded());
        saveOutput.store(pCompound);
    }

    public void readAdditionalSaveData(ValueInput saveInput) {
        super.readAdditionalSaveData(saveInput);
        CompoundTag pCompound = EntitySaveData.read(saveInput);
        if (EntitySaveData.contains(pCompound, "ExplosionPower", 99)) {
            this.setExplosionPower(pCompound.getFloatOr("ExplosionPower", 0.0F));
        }
        if (EntitySaveData.contains(pCompound, "Damage", 99)) {
            this.setDamage(pCompound.getFloatOr("Damage", 0.0F));
        }
        if (EntitySaveData.contains(pCompound, "ExtraDamage", 99)) {
            this.setExtraDamage(pCompound.getFloatOr("ExtraDamage", 0.0F));
        }
        if (pCompound.contains("Fiery")) {
            this.setFiery(pCompound.getIntOr("Fiery", 0));
        }
        if (pCompound.contains("Dangerous")) {
            this.setDangerous(pCompound.getBooleanOr("Dangerous", false));
        }
        if (pCompound.contains("Upgraded")) {
            this.setUpgraded(pCompound.getBooleanOr("Upgraded", false));
        }

    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide()){
            if (this.isUpgraded()){
                this.level().broadcastEntityEvent(this, (byte) 120);
            } else {
                this.level().broadcastEntityEvent(this, (byte) 121);
            }
        }
    }

    @Override
    public void handleEntityEvent(byte p_19882_) {
        if (p_19882_ == 120){
            this.setUpgraded(true);
        } else if (p_19882_ == 121) {
            this.setUpgraded(false);
        } else {
            super.handleEntityEvent(p_19882_);
        }
    }

    protected boolean canHitEntity(Entity pEntity) {
        if (this.getOwner() != null && pEntity == this.getOwner()){
            return false;
        } else {
            return super.canHitEntity(pEntity);
        }
    }

}
