package com.Polarice3.Goety.common.entities.projectiles;

import com.Polarice3.Goety.utils.EntitySaveData;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import com.Polarice3.Goety.api.entities.IOwned;
import com.Polarice3.Goety.client.particles.MagicSmokeParticleOption;
import com.Polarice3.Goety.common.entities.ModEntityType;
import com.Polarice3.Goety.utils.MathHelper;
import com.Polarice3.Goety.utils.MobUtil;
import com.Polarice3.Goety.utils.ModDamageSource;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

public class MagicFire extends GroundProjectile {
    public static final EntityDataAccessor<Float> DATA_EXTRA_DAMAGE = SynchedEntityData.defineId(MagicFire.class, EntityDataSerializers.FLOAT);
    public boolean isDying;

    public MagicFire(EntityType<? extends Entity> p_i50170_1_, Level p_i50170_2_) {
        super(p_i50170_1_, p_i50170_2_);
        this.setYRot(0.0F);
        this.lifeTicks = MathHelper.secondsToTicks(6);
    }

    public MagicFire(Level world, double pPosX, double pPosY, double pPosZ, @Nullable LivingEntity owner) {
        this(ModEntityType.MAGIC_FIRE.get(), world);
        this.setOwner(owner);
        this.setPos(pPosX, pPosY, pPosZ);
    }

    public MagicFire(Level world, BlockPos blockPos, @Nullable LivingEntity owner) {
        this(ModEntityType.MAGIC_FIRE.get(), world);
        this.setOwner(owner);
        this.setPos(blockPos.getX(), blockPos.getY(), blockPos.getZ());
    }

    public MagicFire(Level world, Vec3 vector3d, @Nullable LivingEntity owner) {
        this(ModEntityType.MAGIC_FIRE.get(), world);
        this.setOwner(owner);
        this.setPos(vector3d.x(), vector3d.y(), vector3d.z());
    }

    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_EXTRA_DAMAGE, 0.0F);
    }

    public boolean isDying(){
        return this.isDying;
    }

    public void setDying(boolean dying){
        this.isDying = dying;
    }

    public float getExtraDamage() {
        return this.entityData.get(DATA_EXTRA_DAMAGE);
    }

    public void setExtraDamage(float pDamage) {
        this.entityData.set(DATA_EXTRA_DAMAGE, pDamage);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput saveInput) {
        super.readAdditionalSaveData(saveInput);
        CompoundTag pCompound = EntitySaveData.read(saveInput);
        if (pCompound.contains("Dying")) {
            this.setDying(pCompound.getBooleanOr("Dying", false));
        }
        if (pCompound.contains("ExtraDamage")) {
            this.setExtraDamage(pCompound.getFloatOr("ExtraDamage", 0.0F));
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput saveOutput) {
        super.addAdditionalSaveData(saveOutput);
        CompoundTag pCompound = new CompoundTag();
        pCompound.putBoolean("Dying", this.isDying());
        pCompound.putFloat("ExtraDamage", this.getExtraDamage());
        saveOutput.store(pCompound);
    }

    public float getLightLevelDependentMagicValue() {
        return 1.0F;
    }

    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            if (this.lifeTicks <= 26) {
                --this.lifeTicks;
            }
            this.level().addParticle(new MagicSmokeParticleOption(0xffffff, 0x7f00b3, 10 + this.level().getRandom().nextInt(10), 0.2F), this.getRandomX(0.5D), this.getRandomY(), this.getRandomZ(0.5D), 0.0D, 0.0D, 0.0D);
            if (this.level().getRandom().nextInt(24) == 0) {
                this.level().playLocalSound((double)this.blockPosition().getX() + 0.5D, (double)this.blockPosition().getY() + 0.5D, (double)this.blockPosition().getZ() + 0.5D, SoundEvents.FIRE_AMBIENT, SoundSource.BLOCKS, 1.0F + this.level().getRandom().nextFloat(), this.level().getRandom().nextFloat() * 0.7F + 0.3F, false);
            }
        } else {
            if (!this.isNoGravity()) {
                MobUtil.moveDownToGround(this);
            }

            if (this.lifeTicks > 13) {
                for (LivingEntity livingentity : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox())) {
                    this.dealDamageTo(livingentity);
                }
            }

            --this.lifeTicks;
            if (this.lifeTicks <= 26){
                this.level().broadcastEntityEvent(this, (byte)7);
            }
            if (this.lifeTicks < 0) {
                this.discard();
            }

            if (this.isInLava()){
                this.level().broadcastEntityEvent(this, (byte)6);
                this.discard();
            }
        }

    }

    public void dealDamageTo(LivingEntity target) {
        LivingEntity owner = this.getOwner();
        float damage = 2.0F;
        damage += this.getExtraDamage();
        if (target.isAlive() && !target.isInvulnerable()) {
            if (owner == null) {
                if (target.hurtOrSimulate(ModDamageSource.getDamageSource(this.level(), ModDamageSource.MAGIC_FIRE), damage) && !target.fireImmune()) {
                    target.setInvulnerableTime(15);
                }
            } else {
                if (target == owner){
                    return;
                }
                if (owner instanceof Mob mobOwner) {
                    if (mobOwner instanceof Enemy && target instanceof Enemy) {
                        if (mobOwner.getTarget() != target) {
                            return;
                        }
                    }
                    if (mobOwner instanceof IOwned owned){
                        if (owned.getTrueOwner() != null){
                            if (MobUtil.areAllies(owned.getTrueOwner(), target)){
                                return;
                            }
                        }
                    }
                }
                if (MobUtil.areAllies(owner, target)){
                    return;
                }
                if (target.hurtOrSimulate(ModDamageSource.magicFireBreath(this, this.getOwner()), damage) && !target.fireImmune()) {
                    target.setInvulnerableTime(15);
                }
            }
        }
    }

    public float getAnimationProgress(float pPartialTicks) {
        if (this.lifeTicks <= 24) {
            int i = this.lifeTicks;
            return Math.max(1.0F - ((24.0F - i) / 24.0F), 0.0F);
        } else {
            return 1.0F;
        }
    }

    public void handleEntityEvent(byte pId) {
        super.handleEntityEvent(pId);
        if (pId == 6){
            if (!this.isSilent()) {
                this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.FIRE_EXTINGUISH, this.getSoundSource(), 1.0F, 1.0F, false);
            }
        }
        if (pId == 7){
            if (!this.isDying()) {
                this.lifeTicks = 26;
                this.setDying(true);
            }
        }

    }
}
