package com.Polarice3.Goety.common.entities.util;

import net.minecraft.util.ProblemReporter;

import net.minecraft.world.level.storage.TagValueOutput;

import net.minecraft.world.entity.EntitySpawnReason;

import net.minecraft.world.entity.EntitySpawnRequest;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.core.UUIDUtil;
import com.Polarice3.Goety.utils.EntitySaveData;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import com.Polarice3.Goety.init.ModEntityDataSerializers;
import com.Polarice3.Goety.api.entities.IOwned;
import com.Polarice3.Goety.client.particles.MagicSmokeParticleOption;
import com.Polarice3.Goety.client.particles.ModParticleTypes;
import com.Polarice3.Goety.common.entities.ModEntityType;
import com.Polarice3.Goety.utils.ColorUtil;
import com.Polarice3.Goety.utils.EntityFinder;
import com.Polarice3.Goety.utils.MobUtil;
import com.Polarice3.Goety.utils.SoundUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;

import javax.annotation.Nullable;
import java.util.Optional;
import java.util.UUID;

public class DelayedSummon extends Entity {

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (!this.isInvulnerableToBase(source)) {
            this.markHurt();
        }
        return false;
    }

    protected static final EntityDataAccessor<Optional<UUID>> OWNER_UNIQUE_ID = SynchedEntityData.defineId(DelayedSummon.class, ModEntityDataSerializers.OPTIONAL_UUID.get());
    public Entity entity;
    public boolean preMade;
    public boolean noPos;
    public boolean necromancy;
    public int lifeSpan = 20;

    public DelayedSummon(EntityType<?> pType, Level pLevel) {
        super(pType, pLevel);
    }

    public DelayedSummon(Level pLevel, Vec3 pPos, Entity pEntity, boolean preMade, boolean noPos, @Nullable LivingEntity pOwner){
        this(ModEntityType.DELAYED_SUMMON.get(), pLevel);
        this.setPos(pPos.x, pPos.y, pPos.z);
        this.entity = pEntity;
        this.preMade = preMade;
        this.noPos = noPos;
        this.setTrueOwner(pOwner);
    }

    public DelayedSummon(Level pLevel, BlockPos pPos, Entity pEntity, boolean preMade, boolean noPos, @Nullable LivingEntity pOwner){
        this(ModEntityType.DELAYED_SUMMON.get(), pLevel);
        this.setPos(pPos.getX(), pPos.getY(), pPos.getZ());
        this.entity = pEntity;
        this.preMade = preMade;
        this.noPos = noPos;
        this.setTrueOwner(pOwner);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(OWNER_UNIQUE_ID, Optional.empty());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput saveInput) {
        CompoundTag pCompound = EntitySaveData.read(saveInput);
        Entity entity = EntityType.loadEntityRecursive(pCompound, this.level(), new EntitySpawnRequest(EntitySpawnReason.LOAD, true), (p_58740_) -> {
            return p_58740_;
        });
        if (entity != null) {
            this.entity = entity;
        }
        if (pCompound.read("Owner", UUIDUtil.CODEC).isPresent()) {
            this.setOwnerId(pCompound.read("Owner", UUIDUtil.CODEC).orElseThrow());
        }
        this.preMade = pCompound.getBooleanOr("preMade", false);
        this.noPos = pCompound.getBooleanOr("noPos", false);
        this.necromancy = pCompound.getBooleanOr("Necromancy", false);
        this.lifeSpan = pCompound.getIntOr("lifeSpan", 0);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput saveOutput) {
        CompoundTag pCompound = new CompoundTag();
        if (this.entity != null){
            TagValueOutput entityOutput = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, this.registryAccess());
            this.entity.save(entityOutput);
            pCompound = entityOutput.buildResult();
        }
        if (this.getOwnerId() != null) {
            pCompound.store("Owner", UUIDUtil.CODEC, this.getOwnerId());
        }
        pCompound.putBoolean("preMade", this.preMade);
        pCompound.putBoolean("noPos", this.noPos);
        pCompound.putBoolean("Necromancy", this.necromancy);
        pCompound.putInt("lifeSpan", this.lifeSpan);
        saveOutput.store(pCompound);
    }

    @Nullable
    public LivingEntity getTrueOwner() {
        try {
            UUID uuid = this.getOwnerId();
            return uuid == null ? null : EntityFinder.getLivingEntityByUuiD(uuid);
        } catch (IllegalArgumentException illegalargumentexception) {
            return null;
        }
    }

    @Nullable
    public UUID getOwnerId() {
        return this.entityData.get(OWNER_UNIQUE_ID).orElse((UUID)null);
    }

    public void setOwnerId(@Nullable UUID p_184754_1_) {
        this.entityData.set(OWNER_UNIQUE_ID, Optional.ofNullable(p_184754_1_));
    }

    public void setTrueOwner(@Nullable LivingEntity livingEntity){
        if (livingEntity != null) {
            this.setOwnerId(livingEntity.getUUID());
        }
    }

    public void setLifeSpan(int lifeSpan){
        this.lifeSpan = lifeSpan;
    }

    public int getLifeSpan() {
        if (this.lifeSpan == 0){
            return 20;
        }
        return this.lifeSpan;
    }

    public void setNecromancy(boolean necromancy) {
        this.necromancy = necromancy;
    }

    public PushReaction getPistonPushReaction() {
        return PushReaction.IGNORE_ENTITY;
    }

    public void tick() {
        super.tick();
        if (!this.isNoGravity()) {
            MobUtil.moveDownToGround(this);
        }
        if (this.level() instanceof ServerLevel serverWorld) {
            if (this.tickCount > this.getLifeSpan() + 100) {
                this.discard();
                return;
            }
            if (this.entity == null) {
                this.discard();
                return;
            }
            if (this.tickCount >= this.getLifeSpan()){
                if (this.entity != null){
                    if (this.noPos) {
                        this.entity.setPos(this.getX(), this.getY(), this.getZ());
                    }
                    if (this.preMade) {
                        if (this.entity instanceof TamableAnimal animal && this.getOwnerId() != null) {
                            animal.setOwnerReference(EntityReference.of(this.getOwnerId()));
                        }
                        if (this.entity instanceof IOwned owned && this.getTrueOwner() != null) {
                            owned.setTrueOwner(this.getTrueOwner());
                        }
                        if (this.entity instanceof Mob mob) {
                            EventHooks.finalizeMobSpawn(mob, serverWorld, serverWorld.getCurrentDifficultyAt(this.blockPosition()), EntitySpawnReason.MOB_SUMMONED, null);
                            if (this.getTrueOwner() != null && this.getTrueOwner() instanceof Mob mob1) {
                                if (mob1.getTarget() != null) {
                                    mob.setTarget(mob1.getTarget());
                                }
                            }
                        }
                    }
                    if (serverWorld.addFreshEntity(this.entity)){
                        if (this.necromancy){
                            SoundUtil.playNecromancerSummon(this.entity);
                            ColorUtil colorUtil = new ColorUtil(0x8FE6DF);
                            serverWorld.sendParticles(ModParticleTypes.GOD_RAY.get(), this.entity.getX(), this.entity.getY(), this.entity.getZ(), 0, colorUtil.red(), colorUtil.green(), colorUtil.blue(), 1.0F);
                            for (int i2 = 0; i2 < serverWorld.getRandom().nextInt(10) + 10; ++i2) {
                                serverWorld.sendParticles(new MagicSmokeParticleOption(0x17b0e0, 0xffffff, 10 + this.entity.level().getRandom().nextInt(10), 0.2F), this.entity.getRandomX(1.5D), this.entity.getRandomY(), this.entity.getRandomZ(1.5D), 0, 0.0F, 0.0F, 0.0F, 1.0F);
                            }
                        }
                        this.discard();
                    } else {
                        this.discard();
                    }
                }
            }
        }
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }
}
