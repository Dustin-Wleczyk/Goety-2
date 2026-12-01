package com.Polarice3.Goety.common.entities.vehicle;

import net.minecraft.util.Prediction;
import net.minecraft.core.PositionAndRotation;
import com.Polarice3.Goety.utils.WorldRules;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import com.Polarice3.Goety.init.ModEntityDataSerializers;
import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.common.enchantments.ModEnchantments;
import com.Polarice3.Goety.common.entities.ModEntityType;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.common.items.equipment.HauntedBroomItem;
import com.Polarice3.Goety.common.network.ModNetwork;
import com.Polarice3.Goety.common.network.client.CBroomCollisionPacket;
import com.Polarice3.Goety.common.network.server.SPlayPlayerSoundPacket;
import com.Polarice3.Goety.config.ItemConfig;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.Optional;
import java.util.UUID;

public class HauntedBroom extends Entity implements OwnableEntity {
    protected static final EntityDataAccessor<Optional<UUID>> OWNER_UNIQUE_ID = SynchedEntityData.defineId(HauntedBroom.class, ModEntityDataSerializers.OPTIONAL_UUID.get());
    protected static final EntityDataAccessor<Integer> OWNER_CLIENT_ID = SynchedEntityData.defineId(HauntedBroom.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<ItemStack> ITEM = SynchedEntityData.defineId(HauntedBroom.class, EntityDataSerializers.ITEM_STACK);
    private static final EntityDataAccessor<Integer> HURT_TIME = SynchedEntityData.defineId(HauntedBroom.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> HURT_DIR = SynchedEntityData.defineId(HauntedBroom.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DAMAGE = SynchedEntityData.defineId(HauntedBroom.class, EntityDataSerializers.FLOAT);
    private static final double BASE_SPEED_MULTIPLIER = 0.07D;
    private static final double MAX_ACCELERATION = 0.35D;
    private static final double ACCEL_FACTOR = MAX_ACCELERATION * 100.0D;
    private static final double SPEED_LIMIT = 0.9D;
    private static final double DRAG = 0.99D;
    private static final double GRAVITY = 0.03D;
    public Vec3 prevLoc = Vec3.ZERO;
    public double speedMultiplier = BASE_SPEED_MULTIPLIER;
    public float damageThreshold = 40.0F;

    public HauntedBroom(EntityType<? extends HauntedBroom> entityType, Level level) {
        super(entityType, level);
        this.blocksBuilding = true;
    }

    public HauntedBroom(ItemStack itemStack, Level level, double x, double y, double z) {
        this(ModEntityType.HAUNTED_BROOM.get(), level);
        this.setItem(itemStack.copy());
        this.setPos(x, y, z);
        this.prevLoc = new Vec3(x, y, z);
        this.xo = x;
        this.yo = y;
        this.zo = z;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(OWNER_UNIQUE_ID, Optional.empty());
        builder.define(OWNER_CLIENT_ID, -1);
        builder.define(ITEM, ItemStack.EMPTY);
        builder.define(HURT_TIME, 0);
        builder.define(HURT_DIR, 1);
        builder.define(DAMAGE, 0.0F);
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

    @Override
    public @Nullable EntityReference<LivingEntity> getOwnerReference() {
        UUID owner = this.getOwnerUUID();
        return owner == null ? null : EntityReference.of(owner);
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

    public void setOwner(LivingEntity livingEntity){
        if (livingEntity != null) {
            this.setOwnerId(livingEntity.getUUID());
            this.setOwnerClientId(livingEntity.getId());
            ItemStack ownedItem = this.getItem().copy();
            HauntedBroomItem.setOwner(livingEntity, ownedItem);
            this.setItem(ownedItem);
        }
    }

    @Override
    public boolean isPushable() {
        return true;
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions dimensions, float scale) {
        return new Vec3(0.0D, 0.1D * scale, 0.0D);
    }

    public boolean hurtServer(ServerLevel damageLevel, DamageSource source, float amount) {
        if (this.isInvulnerableToBase(source)) {
            return false;
        } else if (!this.level().isClientSide() && !this.isRemoved()) {
            this.setHurtDir(-this.getHurtDir());
            this.setHurtTime(10);
            this.setDamage(this.getDamage() + amount * 10.0F);
            this.markHurt();
            this.gameEvent(GameEvent.ENTITY_DAMAGE, source.getEntity());
            boolean flag = source.getEntity() instanceof Player player && player.getAbilities().instabuild;
            if (flag || this.getDamage() > this.getDamageThreshold()) {
                this.playSound(ModSounds.BROOM_BREAK.get(), 0.8F, 1.0F);
                if (!flag && WorldRules.get(this.level(), GameRules.ENTITY_DROPS)) {
                    this.spawnBroomItem();
                }
                this.discard();
            } else {
                this.playSound(ModSounds.BROOM_SWING.get(), 0.8F, 1.0F);
            }
            return true;
        } else {
            return true;
        }
    }

    @Override
    public void push(Entity entity) {
        if (entity instanceof HauntedBroom) {
            if (entity.getBoundingBox().minY < this.getBoundingBox().maxY) {
                super.push(entity);
            }
        } else if (entity.getBoundingBox().minY <= this.getBoundingBox().minY) {
            super.push(entity);
        }
    }

    @Override
    public boolean isPickable() {
        return !this.isRemoved();
    }

    @Override
    protected InterpolationHandler createInterpolationHandler() {
        return LinearInterpolationHandler.create(this, 10);
    }

    @Override
    public Direction getMotionDirection() {
        return this.getDirection().getClockWise();
    }

    @Override
    protected void playStepSound(final BlockPos pos, final BlockState blockState) {
    }

    @Override
    protected @NotNull MovementEmission getMovementEmission() {
        return MovementEmission.NONE;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.isLocalInstanceAuthoritative()) {
            this.getInterpolation().cancel();
            this.syncPacketPositionCodec(this.getX(), this.getY(), this.getZ());
        }

        if (this.getHurtTime() > 0) {
            this.setHurtTime(this.getHurtTime() - 1);
        }

        if (this.getDamage() > 0.0F) {
            this.setDamage(this.getDamage() - 1.0F);
        }

        if (this.getOwner() != null) {
            this.ownerCheck();
        }

        if (this.isVehicle() && this.getControllingPassenger() != null) {
            this.setYRot(this.getControllingPassenger().getYRot());
            if (!this.level().isClientSide()) {
                if (this.getControllingPassenger() instanceof Player player) {
                    if (ItemConfig.HauntedBroomSoulDistance.get() > 0) {
                        if (this.prevLoc.distanceTo(this.position()) >= Mth.square(ItemConfig.HauntedBroomSoulDistance.get())) {
                            this.prevLoc = this.position();
                            if (SEHelper.getSoulsAmount(player, ItemConfig.HauntedBroomSouls.get())) {
                                SEHelper.decreaseSouls(player, ItemConfig.HauntedBroomSouls.get());
                            } else {
                                SEHelper.addCooldown(player, this.getItem().getItem(), MathHelper.minutesToTicks(1));
                                this.hurt(this.damageSources().dryOut(), 100.0F);
                            }
                        }
                    }
                }
            }
        }

        if (this.isLocalInstanceAuthoritative()) {
            this.handleInputs();
        } else {
            this.setDeltaMovement(Vec3.ZERO);
        }
    }

    private void handleInputs() {
        this.xo = this.getX();
        this.yo = this.getY();
        this.zo = this.getZ();

        double distance = this.getDeltaMovement().horizontalDistance();

        Vec3 vec3 = this.getDeltaMovement();
        double dX = vec3.x;
        double dY = vec3.y;
        double dZ = vec3.z;

        LivingEntity rider = this.getControllingPassenger();
        if (rider != null) {
            boolean goingDown = rider.hasEffect(GoetyEffects.PLUNGE) || MobUtil.starAmuletActive(rider);
            float forward = rider.zza;
            if (forward > 0.0F) {
                double riderDirection = rider.getYRot() * Math.PI / 180.0D;
                double multiplier = this.speedMultiplier * (0.1D + this.getSpeedBoost());
                dX += -Math.sin(riderDirection) * multiplier;
                dZ +=  Math.cos(riderDirection) * multiplier;

                double riderView = -Math.sin(rider.getXRot() * Math.PI / 180.0D);
                if (riderView > -0.5D && riderView < 0.2D) {
                    riderView = 0.0D;
                } else if (riderView < 0.0D) {
                    riderView *= 0.5D;
                }
                if (!goingDown) {
                    dY = riderView * this.speedMultiplier * 2.0D;
                }
            }
            if (goingDown) {
                dY = -0.2D;
            }
        } else {
            if (!this.onGround()) {
                dY = -GRAVITY;
            }
        }

        double horizontal = Math.sqrt(dX * dX + dZ * dZ);
        double speedLimit = SPEED_LIMIT + (this.getSpeedBoost() * 3);
        if (horizontal > speedLimit) {
            double speed = speedLimit / horizontal;
            dX *= speed;
            dY *= speed;
            dZ *= speed;
            horizontal = speedLimit;
        }

        if (horizontal > distance && this.speedMultiplier < MAX_ACCELERATION) {
            this.speedMultiplier += (MAX_ACCELERATION - this.speedMultiplier) / ACCEL_FACTOR;
            if (this.speedMultiplier > MAX_ACCELERATION) {
                this.speedMultiplier = MAX_ACCELERATION;
            }
        } else {
            this.speedMultiplier -= (this.speedMultiplier - BASE_SPEED_MULTIPLIER) / ACCEL_FACTOR;
            if (this.speedMultiplier < BASE_SPEED_MULTIPLIER) {
                this.speedMultiplier = BASE_SPEED_MULTIPLIER;
            }
        }

        this.setDeltaMovement(dX, dY, dZ);
        double speedBeforeImpact = this.getDeltaMovement().horizontalDistance();
        this.move(MoverType.SELF, this.getDeltaMovement());
        this.checkCollisionDamage(speedBeforeImpact);
        this.setDeltaMovement(this.getDeltaMovement().multiply(DRAG, DRAG, DRAG));
    }

    public void applyCollisionDamage(double speedBeforeImpact) {
        if (!this.level().isClientSide()) {
            double d11 = this.getDeltaMovement().horizontalDistance();
            double d7 = speedBeforeImpact - d11;
            float f1 = (float)(d7 * 10.0D - 3.0D);
            if (f1 > 0.0F) {
                DamageSource damageSource = this.damageSources().flyIntoWall();

                LivingEntity rider = this.getControllingPassenger();
                if (rider != null) {
                    rider.hurt(damageSource, f1);
                }
                float threshold = this.getDamageThreshold() / 10.0F;
                if (f1 > threshold) {
                    this.hurt(damageSource, f1);
                    if (rider instanceof Player player) {
                        player.getCooldowns().addCooldown(this.getItem(), 50);
                    }
                    if (this.isBurning()) {
                        float explodeSize = f1 / threshold;
                        ExplosionUtil.lootExplode(this.level(), this, this.getX(), this.getY(), this.getZ(), explodeSize, true, Explosion.BlockInteraction.DESTROY, LootingExplosion.Mode.LOOT);
                    }
                }
            }
        }
    }

    private void checkCollisionDamage(double speedBeforeImpact) {
        if (this.horizontalCollision) {
            if (this.level().isClientSide()) {
                ModNetwork.sendToServer(new CBroomCollisionPacket(this.getId(), speedBeforeImpact));
            } else {
                this.applyCollisionDamage(speedBeforeImpact);
            }
        }
    }

    @Override
    public void positionRider(Entity rider, MoveFunction p_19958_) {
        super.positionRider(rider, p_19958_);
        if (rider instanceof Player player) {
            player.setYBodyRot(player.getYHeadRot());
        }
    }

    public void ownerCheck(){
        if (!this.level().isClientSide()) {
            if (this.getOwner() != null) {
                if (this.getOwner().tickCount < 20) {
                    Entity entity = this.level().getEntity(this.getOwnerClientId());
                    if (entity instanceof LivingEntity livingEntity) {
                        if (livingEntity != this.getOwner()) {
                            this.setOwnerClientId(this.getOwner().getId());
                        }
                    } else {
                        this.setOwnerClientId(this.getOwner().getId());
                    }
                }
            }
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput saveOutput) {
        CompoundTag compoundTag = new CompoundTag();
        if (this.getOwnerId() != null) {
            compoundTag.store("Owner", UUIDUtil.CODEC, this.getOwnerId());
        }
        if (this.getOwnerClientId() > -1) {
            compoundTag.putInt("OwnerClient", this.getOwnerClientId());
        }
        compoundTag.putFloat("DamageThreshold", this.getDamageThreshold());
        if (!this.getItem().isEmpty()) {
            saveOutput.store("Item", ItemStack.CODEC, this.getItem());
        }
        saveOutput.store(compoundTag);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput saveInput) {
        CompoundTag compoundTag = EntitySaveData.read(saveInput);
        if (compoundTag.contains("Owner")) {
            this.setOwnerId(compoundTag.read("Owner", UUIDUtil.CODEC).orElseThrow());
        }

        if (compoundTag.contains("OwnerClient")){
            this.setOwnerClientId(compoundTag.getIntOr("OwnerClient", 0));
        }

        if (compoundTag.contains("DamageThreshold")){
            this.setDamageThreshold(compoundTag.getFloatOr("DamageThreshold", 0.0F));
        }
        this.setItem(LegacySaveData.readItem(saveInput, "Item"));
    }

    @Override
    public InteractionResult interact(Player pPlayer, InteractionHand pHand, Vec3 hitLocation) {
        if (pPlayer.isSecondaryUseActive()) {
            return InteractionResult.PASS;
        } else if (this.getOwnerId() == null || this.getOwnerId().equals(pPlayer.getUUID())) {
            if (!this.level().isClientSide()) {
                if (ItemConfig.HauntedBroomSoulDistance.get() > 0 && !SEHelper.getSoulsAmount(pPlayer, ItemConfig.HauntedBroomSouls.get())) {
                    pPlayer.sendOverlayMessage(Component.translatable("info.goety.broom.noSouls.ride"));
                    pPlayer.level().playSound(pPlayer, pPlayer.getX(), pPlayer.getY(), pPlayer.getZ(), SoundEvents.GENERIC_EXTINGUISH_FIRE, SoundSource.PLAYERS, 1.0F, 1.0F);
                    return InteractionResult.PASS;
                }
                return pPlayer.startRiding(this) ? InteractionResult.CONSUME : InteractionResult.PASS;
            } else {
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.PASS;
    }

    @Override
    protected void checkFallDamage(double p_19911_, boolean p_19912_, BlockState p_19913_, BlockPos p_19914_) {
        this.fallDistance = 0.0F;
    }

    @Override
    public LivingEntity getControllingPassenger() {
        Entity entity = this.getFirstPassenger();
        if (entity instanceof LivingEntity livingEntity) {
            return livingEntity;
        }
        return null;
    }

    @Override
    protected void addPassenger(Entity passenger) {
        super.addPassenger(passenger);
        if (this.isLocalInstanceAuthoritative() && this.getInterpolation().hasActiveInterpolation()) {
            PositionAndRotation target = this.getInterpolation().target();
            this.getInterpolation().cancel();
            if (target != null) {
                this.snapTo(target.position(), target.yRot(), target.xRot());
            }
        }
    }

    @Override
    public ItemStack getPickResult() {
        return new ItemStack(ModItems.HAUNTED_BROOM.get());
    }

    public void spawnBroomItem() {
        if (!this.getItem().isEmpty()) {
            if (this.getOwner() instanceof Player player) {
                ItemStack itemStack = this.getItem();
                HauntedBroomItem.setOwner(player, itemStack);
                if (!player.getInventory().add(itemStack)) {
                    player.drop(itemStack, false, Prediction.SERVER_ONLY);
                } else {
                    if (!this.level().isClientSide()){
                        ModNetwork.sendTo(player, new SPlayPlayerSoundPacket(SoundEvents.ITEM_PICKUP, 0.2F, (this.random.nextFloat() - this.random.nextFloat()) * 1.4F + 2.0F));
                    }
                }
            } else {
                MobUtil.dropItem(this, this.getItem());
            }
        } else {
            MobUtil.dropItem(this, new ItemStack(ModItems.HAUNTED_BROOM.get()));
        }
    }

    public float getDamage() {
        return this.entityData.get(DAMAGE);
    }

    public void setDamage(float p_38312_) {
        this.entityData.set(DAMAGE, p_38312_);
    }

    public int getHurtTime() {
        return this.entityData.get(HURT_TIME);
    }

    public void setHurtTime(int p_38355_) {
        this.entityData.set(HURT_TIME, p_38355_);
    }

    public int getHurtDir() {
        return this.entityData.get(HURT_DIR);
    }

    public void setHurtDir(int p_38363_) {
        this.entityData.set(HURT_DIR, p_38363_);
    }

    public ItemStack getItem() {
        return this.entityData.get(ITEM);
    }

    public void setItem(ItemStack itemStack) {
        this.entityData.set(ITEM, itemStack);
    }

    public float getDamageThreshold() {
        return this.damageThreshold;
    }

    public void setDamageThreshold(float damageThreshold) {
        this.damageThreshold = damageThreshold;
    }

    public boolean isBurning() {
        return ModEnchantments.level(this.getItem(), ModEnchantments.BURNING) > 0;
    }

    public double getSpeedBoost() {
        return ModEnchantments.level(this.getItem(), ModEnchantments.VELOCITY) / 10.0F;
    }
}
