package com.Polarice3.Goety.common.entities.projectiles;

import net.minecraft.world.phys.Vec3;
import com.Polarice3.Goety.utils.MobUtil;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import com.Polarice3.Goety.api.entities.IOwned;
import com.Polarice3.Goety.api.entities.ISpellEntity;
import com.Polarice3.Goety.common.entities.ModEntityType;
import com.Polarice3.Goety.config.SpellConfig;
import com.Polarice3.Goety.utils.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;

public class ModFireball extends SmallFireball implements ISpellEntity {
    public static final EntityDataAccessor<Boolean> DATA_DANGEROUS = SynchedEntityData.defineId(ModFireball.class, EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<Float> DATA_DAMAGE = SynchedEntityData.defineId(ModFireball.class, EntityDataSerializers.FLOAT);
    public static final EntityDataAccessor<Float> DATA_EXTRA_DAMAGE = SynchedEntityData.defineId(ModFireball.class, EntityDataSerializers.FLOAT);
    public static final EntityDataAccessor<Integer> DATA_FIERY = SynchedEntityData.defineId(ModFireball.class, EntityDataSerializers.INT);

    public ModFireball(EntityType<? extends ModFireball> p_i50160_1_, Level p_i50160_2_) {
        super(p_i50160_1_, p_i50160_2_);
    }

    public ModFireball(Level p_i1771_1_, LivingEntity p_i1771_2_, double p_i1771_3_, double p_i1771_5_, double p_i1771_7_) {
        this(p_i1771_1_, p_i1771_2_.getX(), p_i1771_2_.getY(), p_i1771_2_.getZ(), p_i1771_3_, p_i1771_5_, p_i1771_7_);
        this.setOwner(p_i1771_2_);
        this.setRot(p_i1771_2_.getYRot(), p_i1771_2_.getXRot());
    }

    public ModFireball(Level pWorld, double pX, double pY, double pZ, double pAccelX, double pAccelY, double pAccelZ) {
        this(ModEntityType.MOD_FIREBALL.get(), pWorld);
        this.setPos(pX, pY, pZ);
        this.setDeltaMovement(new Vec3(pAccelX, pAccelY, pAccelZ).normalize().scale(this.accelerationPower));
    }

    @Override
    public EntityType<?> getType() {
        return ModEntityType.MOD_FIREBALL.get();
    }

    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_DANGEROUS, true);
        builder.define(DATA_EXTRA_DAMAGE, 0.0F);
        builder.define(DATA_FIERY, 0);
        builder.define(DATA_DAMAGE, 5.0F);
    }

    public void addAdditionalSaveData(ValueOutput saveOutput) {
        super.addAdditionalSaveData(saveOutput);
        CompoundTag pCompound = new CompoundTag();
        pCompound.putFloat("Damage", this.getDamage());
        pCompound.putFloat("ExtraDamage", this.getExtraDamage());
        pCompound.putInt("Fiery", this.getFiery());
        pCompound.putBoolean("Dangerous", this.isDangerous());
        saveOutput.store(pCompound);
    }

    public void readAdditionalSaveData(ValueInput saveInput) {
        super.readAdditionalSaveData(saveInput);
        CompoundTag pCompound = EntitySaveData.read(saveInput);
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
    }

    public boolean isDangerous() {
        return this.entityData.get(DATA_DANGEROUS);
    }

    public void setDangerous(boolean pDangerous) {
        this.entityData.set(DATA_DANGEROUS, pDangerous);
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

    public void tick() {
        super.tick();
        if (this.tickCount >= MathHelper.secondsToTicks(10)){
            this.discard();
        }
    }

    protected void onHitEntity(EntityHitResult pResult) {
        if (!this.level().isClientSide()) {
            Entity entity = pResult.getEntity();
            Entity entity1 = this.getOwner();
            float enchantment = this.getExtraDamage();
            float damage = 5.0F;
            int flaming = 1 + this.getFiery();
            if (entity1 instanceof Player){
                damage = SpellConfig.FireballDamage.get().floatValue() * WandUtil.damageMultiply();
            } else if (entity1 instanceof LivingEntity) {
                damage = this.getDamage();
            }
            int i = entity.getRemainingFireTicks() + (flaming - 1);
            entity.igniteForSeconds(5 * flaming);
            DamageSource damageSource = entity.damageSources().fireball(this, entity1);
            if (entity1 instanceof LivingEntity livingEntity){
                if (CuriosFinder.hasNetherRobe(livingEntity)){
                    damageSource = ModDamageSource.magicFireball(this, entity1, this.level());
                }
                if (MobUtil.getOwner(livingEntity) != null){
                    if (CuriosFinder.hasNetherRobe(MobUtil.getOwner(livingEntity))){
                        damageSource = ModDamageSource.magicFireball(this, entity1, this.level());
                    }
                }
            }
            boolean flag = entity.hurtOrSimulate(damageSource, damage + enchantment);
            if (!flag) {
                entity.setRemainingFireTicks(i);
            } else if (entity1 instanceof LivingEntity) {
                MobUtil.applyPostAttackEnchantments(this.level(), entity, damageSource);
            }
        }
    }

    protected void onHitBlock(BlockHitResult p_230299_1_) {
        BlockState blockstate = this.level().getBlockState(p_230299_1_.getBlockPos());
        blockstate.onProjectileHit(this.level(), blockstate, p_230299_1_, this);
        if (!this.level().isClientSide()) {
            Entity entity = this.getOwner();
            if (this.isDangerous()) {
                boolean flag = MobUtil.canEntityGrief(this.level(), this.getOwner());
                if (entity instanceof Player || (entity instanceof IOwned iOwned && iOwned.getMasterOwner() instanceof Player)){
                    flag = SpellConfig.FireballGriefing.get();
                }
                if (flag) {
                    BlockPos blockpos = p_230299_1_.getBlockPos().relative(p_230299_1_.getDirection());
                    if (this.level().isEmptyBlock(blockpos)) {
                        this.level().setBlockAndUpdate(blockpos, BaseFireBlock.getState(this.level(), blockpos));
                    }
                }
            }
        }
    }

    protected boolean canHitEntity(Entity pEntity) {
        if (this.getOwner() != null){
            if (pEntity == this.getOwner()){
                return false;
            }
            if (this.getOwner() instanceof Mob mob && mob.getTarget() == pEntity){
                return super.canHitEntity(pEntity);
            } else {
                if (MobUtil.areAllies(this.getOwner(), pEntity)){
                    return false;
                }
                if (pEntity instanceof IOwned owned0 && this.getOwner() instanceof IOwned owned1){
                    return !MobUtil.ownerStack(owned0, owned1);
                }
            }
        }
        return super.canHitEntity(pEntity);
    }
}
