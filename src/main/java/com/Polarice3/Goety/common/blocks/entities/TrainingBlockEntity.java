package com.Polarice3.Goety.common.blocks.entities;

import com.Polarice3.Goety.utils.WorldRules;
import com.Polarice3.Goety.api.blocks.entities.ITrainingBlock;
import com.Polarice3.Goety.api.entities.IOwned;
import com.Polarice3.Goety.api.entities.ally.IServant;
import com.Polarice3.Goety.config.MainConfig;
import com.Polarice3.Goety.config.MobsConfig;
import com.Polarice3.Goety.init.ModTags;
import com.Polarice3.Goety.utils.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.network.Connection;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.gameevent.BlockPositionSource;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEventListener;
import net.minecraft.world.level.gameevent.PositionSource;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Predicate;

public abstract class TrainingBlockEntity extends OwnedBlockEntity implements ITrainingBlock, WorldlyContainer, GameEventListener {
    public static int RANGE = 4;
    private final BlockPositionSource blockPosSource = new BlockPositionSource(this.worldPosition);
    public int trainTime = 0;
    public int trainTimeTotal = 100;
    public int trainAmount;
    public int updateVariant;
    public boolean showArea;
    public boolean sensorSensitive;
    public boolean guarding = true;
    public boolean grounding;
    public boolean reachedLimit;
    public ItemStack itemStack = ItemStack.EMPTY;
    public CompoundTag entityToSpawn = new CompoundTag();

    public TrainingBlockEntity(BlockEntityType<?> p_155228_, BlockPos p_155229_, BlockState p_155230_) {
        super(p_155228_, p_155229_, p_155230_);
    }

    public static void clientTick(Level level, BlockPos blockPos, BlockState blockState, TrainingBlockEntity blockEntity) {
        blockEntity.tick(level, blockPos, blockState, blockEntity);
    }

    public static void serverTick(Level level, BlockPos blockPos, BlockState blockState, TrainingBlockEntity blockEntity) {
        blockEntity.tick(level, blockPos, blockState, blockEntity);
    }

    public void tick(Level level, BlockPos blockPos, BlockState blockState, TrainingBlockEntity blockEntity){
        if (level != null){
            if (level instanceof ServerLevel){
                if (blockEntity.reachedLimit != blockEntity.summonLimit()) {
                    blockEntity.reachedLimit = blockEntity.summonLimit();
                    blockEntity.markUpdated();
                }
            }
            if (blockEntity.updateVariant > 0){
                --blockEntity.updateVariant;
                blockEntity.setVariant(blockEntity.itemStack, level, blockPos);
            }
            if (blockEntity.trainAmount > 0){
                if (blockEntity.trainTime < blockEntity.getMaxTrainTime()){
                    ++blockEntity.trainTime;
                } else {
                    boolean flag;
                    if (blockEntity.isSensorSensitive()){
                        flag = hasNearbyTarget();
                    } else {
                        flag = true;
                    }
                    if (blockEntity.reachedLimit){
                        flag = false;
                    }
                    if (flag) {
                        --blockEntity.trainAmount;
                        blockEntity.trainTime = 0;
                        blockEntity.itemStack = ItemStack.EMPTY;
                        if (level instanceof ServerLevel serverLevel) {
                            for (int i = 0; i < 64; ++i) {
                                RandomSource randomsource = level.getRandom();
                                double d0 = (double) blockPos.getX() + (randomsource.nextDouble() - randomsource.nextDouble()) * (double) 4 + 0.5D;
                                double d1 = blockPos.getY() + randomsource.nextInt(3) - 1;
                                double d2 = (double) blockPos.getZ() + (randomsource.nextDouble() - randomsource.nextDouble()) * (double) 4 + 0.5D;
                                BlockPos blockpos = BlockPos.containing(d0, d1, d2);
                                if (serverLevel.noCollision(blockEntity.getTrainMob().getSpawnAABB(d0, d1, d2))) {
                                    Entity entity = blockEntity.getTrainMob().create(serverLevel, EntitySpawnReason.MOB_SUMMONED);
                                    if (entity != null) {
                                        entity.snapTo((double)blockpos.getX() + 0.5D, (double)blockpos.getY(), (double)blockpos.getZ() + 0.5D, Mth.wrapDegrees(serverLevel.getRandom().nextFloat() * 360.0F), 0.0F);
                                        level.gameEvent(entity, GameEvent.ENTITY_PLACE, blockpos);
                                        if (entity instanceof IOwned owned) {
                                            owned.copyTrueOwner(this);
                                            if (owned instanceof LivingEntity living && blockEntity.isGrounding() && blockEntity.getTrueOwner() instanceof Player player){
                                                SEHelper.addGroundedEntity(player, living);
                                            }
                                        }
                                        if (entity instanceof Mob mob) {
                                            mob.yHeadRot = mob.getYRot();
                                            mob.yBodyRot = mob.getYRot();
                                            mob.spawnAnim();
                                            EventHooks.finalizeMobSpawn(mob, serverLevel, serverLevel.getCurrentDifficultyAt(blockPos), EntitySpawnReason.MOB_SUMMONED, null);
                                        }
                                        if (entity instanceof IServant servant){
                                            if (this.isGuarding()) {
                                                servant.setBoundPos(blockPos);
                                            } else {
                                                servant.setBoundPos(null);
                                            }
                                            servant.setWandering(false);
                                            servant.setStaying(false);
                                        }
                                        if (this.getTrueOwner() instanceof ServerPlayer serverPlayer) {
                                            CriteriaTriggers.SUMMONED_ENTITY.trigger(serverPlayer, entity);
                                        }
                                        blockEntity.playSpawnSound();
                                        serverLevel.addFreshEntityWithPassengers(entity);
                                        break;
                                    }
                                }
                            }
                        }
                    }
                }
                blockEntity.markUpdated();
            } else {
                if (blockEntity.trainTime > 0) {
                    blockEntity.trainTime = 0;
                    blockEntity.markUpdated();
                }
            }
            if (blockState.hasProperty(BlockStateProperties.POWERED)){
                level.setBlock(blockPos, blockState.setValue(BlockStateProperties.POWERED, blockEntity.isTraining()), 3);
            }
        }
    }

    public boolean hasNearbyTarget(){
        if (this.level != null) {
            BlockPos blockPos = this.worldPosition.offset(-RANGE, -RANGE, -RANGE);
            BlockPos blockPos1 = this.worldPosition.offset(RANGE, RANGE, RANGE);
            AABB aabb = new AABB(Vec3.atLowerCornerOf(blockPos), Vec3.atLowerCornerOf(blockPos1));
            List<LivingEntity> list = this.level.getEntitiesOfClass(LivingEntity.class, aabb);
            for (LivingEntity livingEntity : list) {
                if (EntitySelector.NO_SPECTATORS.test(livingEntity) && EntitySelector.LIVING_ENTITY_STILL_ALIVE.test(livingEntity)) {
                    if (this.getTrueOwner() != null){
                        return predicate().test(livingEntity);
                    } else {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    public Predicate<LivingEntity> predicate(){
        if (this.getTrueOwner() instanceof Enemy
                || (this.getTrueOwner() instanceof IOwned owned && owned.isHostile())){
            return (target) -> target instanceof Player player && EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(player);
        } else {
            return (target) ->
                    (target instanceof Enemy
                            && !((MobUtil.isUndead(target) || target.getType().builtInRegistryHolder().is(ModTags.EntityTypes.LICH_NEUTRAL)) && this.getTrueOwner() != null && LichdomHelper.isLich(this.getTrueOwner()) && MainConfig.LichUndeadFriends.get())
                            && !((MobUtil.isUndead(target) || target.getType().builtInRegistryHolder().is(ModTags.EntityTypes.NECRO_SET_NEUTRAL)) && this.getTrueOwner() != null && CuriosFinder.hasUndeadSet(this.getTrueOwner()) && MobsConfig.NecroRobeUndead.get())
                            && !(MobUtil.isWitchType(target) && this.getTrueOwner() != null && CuriosFinder.isWitchFriendly(this.getTrueOwner()))
                            && !(CuriosFinder.validAbyssMob(target) && this.getTrueOwner() != null && CuriosFinder.neutralAbyssSet(this.getTrueOwner()))
                            && !(CuriosFinder.validGeoMob(target) && this.getTrueOwner() != null && CuriosFinder.neutralGeoSet(this.getTrueOwner()))
                            && !(CuriosFinder.validFrostMob(target) && this.getTrueOwner() != null && CuriosFinder.neutralFrostSet(this.getTrueOwner()))
                            && !(CuriosFinder.validWindMob(target) && this.getTrueOwner() != null && CuriosFinder.neutralWindSet(this.getTrueOwner()))
                            && !(CuriosFinder.validStormMob(target) && this.getTrueOwner() != null && CuriosFinder.neutralStormSet(this.getTrueOwner()))
                            && !(CuriosFinder.validWildMob(target) && this.getTrueOwner() != null && CuriosFinder.neutralWildSet(this.getTrueOwner()))
                            && !(CuriosFinder.validVoidMob(target) && this.getTrueOwner() != null && CuriosFinder.neutralVoidSet(this.getTrueOwner()))
                            && !(CuriosFinder.validNetherMob(target) && this.getTrueOwner() != null && CuriosFinder.neutralNetherSet(this.getTrueOwner()))
                            && !(MobUtil.isArthropod(target) && this.getTrueOwner() != null && CuriosFinder.hasWarlockRobe(this.getTrueOwner()))
                            && !(target instanceof Creeper && WorldRules.get(target.level(), GameRules.MOB_GRIEFING) && MobsConfig.ServantsAttackCreepers.get())
                            && !(target instanceof NeutralMob && ((this.getTrueOwner() != null && ((NeutralMob) target).getTarget() != this.getTrueOwner())))
                            && !(target instanceof IOwned && this.getTrueOwner() != null && ((IOwned) target).getTrueOwner() == this.getTrueOwner()))
                            || (target instanceof IOwned owned && owned.isHostile())
                            || (this.getTrueOwner() instanceof Player player && SEHelper.isGrudged(player, target))
                            || (this.isGrudgedTowards(target));
        }
    }

    public void setEntityType(EntityType<?> p_45463_) {
        Identifier location = BuiltInRegistries.ENTITY_TYPE.getKey(p_45463_);
        this.entityToSpawn.putString("id", location != null ? location.toString() : "minecraft:pig");
    }

    public void setEntityType(CompoundTag tag){
        Identifier resourcelocation = Identifier.tryParse(tag.getStringOr("id", ""));
        this.entityToSpawn.putString("id", resourcelocation != null ? resourcelocation.toString() : "minecraft:pig");
    }

    public CompoundTag getEntityToSpawn() {
        return this.entityToSpawn;
    }

    public void setVariant(ItemStack itemStack, Level level, BlockPos blockPos){
    }

    @Override
    public EntityType<?> getTrainMob() {
        return this.entityToSpawn.read("id", EntityType.CODEC).orElse(EntityTypes.PIG);
    }

    public void startTraining(int amount, ItemStack itemStack){
        this.setVariant(itemStack, this.level, this.getBlockPos());
        this.trainAmount = Math.min(this.trainAmount + amount, this.maxTrainAmount());
    }

    public void playSpawnSound(){
    }

    @Override
    public int getTrainingTime() {
        return this.trainTime;
    }

    @Override
    public int amountTrainLeft() {
        return this.trainAmount;
    }

    @Override
    public int getMaxTrainTime() {
        return this.trainTimeTotal;
    }

    public boolean isTraining(){
        return this.amountTrainLeft() > 0;
    }

    public boolean isFuel(ItemStack itemStack){
        return true;
    }

    public boolean placeItem(ItemStack pStack) {
        if (this.level != null) {
            if (this.isFuel(pStack) && this.trainAmount < this.maxTrainAmount()) {
                this.itemStack = pStack;
                this.startTraining(1, pStack);
                ItemStack remainder = ItemHelper.craftingRemainder(pStack);
                if (!remainder.isEmpty()) {
                    ItemHelper.addItemEntity(this.level, this.getBlockPos().above(), remainder);
                }
                pStack.shrink(1);
                this.markUpdated();
                return true;
            }
        }

        return false;
    }

    public static boolean getStructures(Level pLevel, BlockPos pPos, Predicate<BlockState> pPredicate, int totalCount) {
        int currentCount = 0;

        for (int i = -RANGE; i <= RANGE; ++i) {
            for (int j = -RANGE; j <= RANGE; ++j) {
                for (int k = -RANGE; k <= RANGE; ++k) {
                    BlockPos blockpos1 = pPos.offset(i, j, k);
                    BlockState blockstate = pLevel.getBlockState(blockpos1);
                    if (pPredicate.test(blockstate)){
                        ++currentCount;
                    }
                }
            }
        }

        return currentCount >= totalCount;
    }

    public boolean getBlocks(Predicate<BlockState> pPredicate, int totalCount){
        return getStructures(this.level, this.worldPosition, pPredicate, totalCount);
    }

    public boolean reachedLimit(){
        return this.reachedLimit;
    }

    public boolean summonLimit(){
        return false;
    }

    public PositionSource getListenerSource() {
        return this.blockPosSource;
    }

    public GameEventListener.DeliveryMode getDeliveryMode() {
        return GameEventListener.DeliveryMode.BY_DISTANCE;
    }

    public int getListenerRadius() {
        return RANGE;
    }

    public boolean handleGameEvent(ServerLevel p_222777_, Holder<GameEvent> p_282184_, GameEvent.Context p_283014_, Vec3 p_282350_) {
        if (!this.isRemoved()) {
            if (p_282184_.is(ModTags.GameEvents.BLOCK_EVENTS)) {
                this.updateVariant = 5;
                return true;
            }

        }
        return false;
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.trainTime = input.getIntOr("TrainTime", 0);
        this.trainTimeTotal = input.getIntOr("TrainTimeTotal", 100);
        this.trainAmount = input.getIntOr("TrainAmount", 0);
        this.itemStack = LegacySaveData.readItem(input, "Item");
        this.entityToSpawn = input.read("EntityToSpawn", CompoundTag.CODEC).orElseGet(CompoundTag::new);
        this.showArea = input.getBooleanOr("showArea", false);
        this.sensorSensitive = input.getBooleanOr("sensorSensitive", false);
        this.guarding = input.getBooleanOr("guardArea", input.getBooleanOr("patrolling", true));
        this.grounding = input.getBooleanOr("grounding", input.getBooleanOr("guarding", false));
        this.reachedLimit = input.getBooleanOr("reachedLimit", false);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("TrainTime", this.trainTime);
        output.putInt("TrainTimeTotal", this.trainTimeTotal);
        output.putInt("TrainAmount", this.trainAmount);
        if (!this.itemStack.isEmpty()) {
            output.store("Item", ItemStack.CODEC, this.itemStack);
        }
        output.store("EntityToSpawn", CompoundTag.CODEC, this.entityToSpawn);
        output.putBoolean("showArea", this.showArea);
        output.putBoolean("sensorSensitive", this.sensorSensitive);
        output.putBoolean("guardArea", this.guarding);
        output.putBoolean("grounding", this.grounding);
        output.putBoolean("reachedLimit", this.reachedLimit);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return this.saveCustomOnly(registries);
    }

    @Override
    public void onDataPacket(Connection connection, ValueInput input) {
        this.loadAdditional(input);
    }

    @Override
    public void handleUpdateTag(ValueInput input) {
        this.loadAdditional(input);
    }

    public boolean isShowArea(){
        return this.showArea;
    }

    public void setShowArea(boolean showArea){
        this.showArea = showArea;
        this.markUpdated();
    }

    public boolean isSensorSensitive(){
        return this.sensorSensitive;
    }

    public void setSensorSensitive(boolean sensorSensitive){
        this.sensorSensitive = sensorSensitive;
        this.markUpdated();
    }

    public boolean isGuarding(){
        return this.guarding;
    }

    public void setGuarding(boolean guarding){
        this.guarding = guarding;
        this.markUpdated();
    }

    public boolean isGrounding(){
        return this.grounding;
    }

    public void setGrounding(boolean guarding){
        this.grounding = guarding;
        this.markUpdated();
    }

    public void markUpdated() {
        this.setChanged();
        if (this.level != null) {
            this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
        }
    }

    @Override
    public int[] getSlotsForFace(Direction p_19238_) {
        return new int[]{0};
    }

    @Override
    public boolean canPlaceItemThroughFace(int p_19235_, ItemStack pItemStack, @Nullable Direction p_19237_) {
        return this.level != null && !this.level.isClientSide() && this.placeItem(pItemStack);
    }

    @Override
    public boolean canTakeItemThroughFace(int p_19239_, ItemStack p_19240_, Direction p_19241_) {
        return false;
    }

    @Override
    public int getContainerSize() {
        return 0;
    }

    @Override
    public boolean isEmpty() {
        return false;
    }

    @Override
    public ItemStack getItem(int p_18941_) {
        return ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItem(int p_18942_, int p_18943_) {
        return ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItemNoUpdate(int p_18951_) {
        return ItemStack.EMPTY;
    }

    @Override
    public void setItem(int p_18944_, ItemStack p_18945_) {
        this.placeItem(p_18945_);
    }

    @Override
    public boolean stillValid(Player pPlayer) {
        if (this.level == null || this.level.getBlockEntity(this.worldPosition) != this) {
            return false;
        } else {
            return pPlayer.distanceToSqr((double)this.worldPosition.getX() + 0.5D, (double)this.worldPosition.getY() + 0.5D, (double)this.worldPosition.getZ() + 0.5D) <= 64.0D;
        }
    }

    @Override
    public void clearContent() {
    }
}
