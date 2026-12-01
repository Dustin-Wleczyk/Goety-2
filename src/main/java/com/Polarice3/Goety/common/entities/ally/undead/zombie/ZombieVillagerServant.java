package com.Polarice3.Goety.common.entities.ally.undead.zombie;

import com.Polarice3.Goety.utils.LegacySaveData;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import com.Polarice3.Goety.utils.MobUtil;
import net.minecraft.core.UUIDUtil;
import com.Polarice3.Goety.utils.EntitySaveData;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import com.google.common.collect.ImmutableSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.village.ReputationEventType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.entity.ai.gossip.GossipContainer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerData;
import net.minecraft.world.entity.npc.villager.VillagerDataHolder;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.npc.villager.VillagerType;

import javax.annotation.Nullable;
import java.util.Set;
import java.util.UUID;

public class ZombieVillagerServant extends ZombieServant implements InventoryCarrier, VillagerDataHolder {
    private static final EntityDataAccessor<Boolean> DATA_CONVERTING_ID = SynchedEntityData.defineId(ZombieVillagerServant.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<VillagerData> DATA_VILLAGER_DATA = SynchedEntityData.defineId(ZombieVillagerServant.class, EntityDataSerializers.VILLAGER_DATA);
    private static final Set<Item> WANTED_ITEMS = ImmutableSet.of(Items.POTATO, Items.CARROT, Items.WHEAT, Items.WHEAT_SEEDS, Items.BEETROOT, Items.BEETROOT_SEEDS, Items.TORCHFLOWER_SEEDS, Items.PITCHER_POD);
    public int villagerConversionTime;
    @Nullable
    private UUID conversionStarter;
    @Nullable
    private GossipContainer gossips;
    @Nullable
    private MerchantOffers tradeOffers;
    private boolean villagerDataFinalized;
    private int villagerXp;
    private final SimpleContainer inventory = new SimpleContainer(8);

    public ZombieVillagerServant(EntityType<? extends ZombieVillagerServant> p_34368_, Level p_34369_) {
        super(p_34368_, p_34369_);
        BuiltInRegistries.VILLAGER_PROFESSION.getRandom(this.random).ifPresent((p_255550_) -> {
            this.setVillagerData(this.getVillagerData().withProfession(p_255550_));
        });
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        /*this.goalSelector.addGoal(0, new HarvestGoal(this));
        this.goalSelector.addGoal(1, new BonemealGoal(this));*/
    }

    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_CONVERTING_ID, false);
        builder.define(DATA_VILLAGER_DATA, new VillagerData(
                BuiltInRegistries.VILLAGER_TYPE.getOrThrow(VillagerType.PLAINS),
                BuiltInRegistries.VILLAGER_PROFESSION.getOrThrow(VillagerProfession.NONE), 1));
    }

    public void addAdditionalSaveData(ValueOutput saveOutput) {
        super.addAdditionalSaveData(saveOutput);
        CompoundTag p_34397_ = new CompoundTag();
        saveOutput.store("VillagerData", VillagerData.CODEC, this.getVillagerData());
        saveOutput.storeNullable("Offers", MerchantOffers.CODEC, this.tradeOffers);
        saveOutput.storeNullable("Gossips", GossipContainer.CODEC, this.gossips);

        p_34397_.putInt("ConversionTime", this.isConverting() ? this.villagerConversionTime : -1);
        if (this.conversionStarter != null) {
            p_34397_.store("ConversionPlayer", UUIDUtil.CODEC, this.conversionStarter);
        }

        p_34397_.putInt("Xp", this.villagerXp);
        this.writeInventoryToTag(saveOutput);
        saveOutput.store(p_34397_);
    }

    public void readAdditionalSaveData(ValueInput saveInput) {
        super.readAdditionalSaveData(saveInput);
        CompoundTag p_34387_ = EntitySaveData.read(saveInput);
        saveInput.read("VillagerData", VillagerData.CODEC).ifPresent(data -> {
            this.setVillagerData(data);
            this.setVillagerDataFinalized(true);
        });
        this.tradeOffers = LegacySaveData.readMerchantOffers(saveInput).orElse(null);
        this.gossips = saveInput.read("Gossips", GossipContainer.CODEC).orElse(null);

        if (EntitySaveData.contains(p_34387_, "ConversionTime", 99) && p_34387_.getIntOr("ConversionTime", 0) > -1) {
            this.startConverting(p_34387_.read("ConversionPlayer", UUIDUtil.CODEC).isPresent() ? p_34387_.read("ConversionPlayer", UUIDUtil.CODEC).orElseThrow() : null, p_34387_.getIntOr("ConversionTime", 0));
        }

        if (EntitySaveData.contains(p_34387_, "Xp", 3)) {
            this.villagerXp = p_34387_.getIntOr("Xp", 0);
        }

        this.readInventoryFromTag(saveInput);
    }

    public void tick() {
        if (this.level() instanceof ServerLevel serverLevel && this.isAlive() && this.isConverting()) {
            int i = this.getConversionProgress();
            this.villagerConversionTime -= i;
            if (this.villagerConversionTime <= 0 && net.neoforged.neoforge.event.EventHooks.canLivingConvert(this, EntityTypes.VILLAGER, (timer) -> this.villagerConversionTime = timer)) {
                this.finishConversion(serverLevel);
            }
        }

        super.tick();
    }

    public boolean canConvert(){
        return this.isNatural();
    }

    public InteractionResult mobInteract(Player pPlayer, InteractionHand pHand) {
        ItemStack itemstack = pPlayer.getItemInHand(pHand);
        if (!this.level().isClientSide()) {
            if (this.canConvert() && itemstack.is(Items.GOLDEN_APPLE)) {
                if (this.hasEffect(MobEffects.WEAKNESS)) {
                    if (!pPlayer.getAbilities().instabuild) {
                        itemstack.shrink(1);
                    }

                    this.startConverting(pPlayer.getUUID(), this.random.nextInt(2401) + 3600);

                    return InteractionResult.SUCCESS;
                } else {
                    return InteractionResult.CONSUME;
                }
            }
        }
        return super.mobInteract(pPlayer, pHand);
    }

    protected boolean convertsInWater() {
        return false;
    }

    public boolean removeWhenFarAway(double p_34414_) {
        return !this.isConverting() && this.villagerXp == 0;
    }

    public boolean isConverting() {
        return this.getEntityData().get(DATA_CONVERTING_ID);
    }

    private void startConverting(@Nullable UUID p_34384_, int p_34385_) {
        this.conversionStarter = p_34384_;
        this.villagerConversionTime = p_34385_;
        this.getEntityData().set(DATA_CONVERTING_ID, true);
        this.removeEffect(MobEffects.WEAKNESS);
        this.addEffect(new MobEffectInstance(MobEffects.STRENGTH, p_34385_, Math.min(this.level().getDifficulty().getId() - 1, 0)));
        this.level().broadcastEntityEvent(this, (byte)16);
    }

    public void handleEntityEvent(byte p_34372_) {
        if (p_34372_ == 16) {
            if (!this.isSilent()) {
                this.level().playLocalSound(this.getX(), this.getEyeY(), this.getZ(), SoundEvents.ZOMBIE_VILLAGER_CURE, this.getSoundSource(), 1.0F + this.random.nextFloat(), this.random.nextFloat() * 0.7F + 0.3F, false);
            }

        } else {
            super.handleEntityEvent(p_34372_);
        }
    }

    private void finishConversion(ServerLevel p_34399_) {
        Villager villager = MobUtil.convertMob(this, EntityTypes.VILLAGER, false);

        if (villager == null){
            return;
        }
        for(EquipmentSlot equipmentslot : EquipmentSlot.values()) {
            ItemStack itemstack = this.getItemBySlot(equipmentslot);
            if (!itemstack.isEmpty()) {
                if (EnchantmentHelper.has(itemstack, EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE)) {
                    villager.getSlot(equipmentslot.getIndex() + 300).set(itemstack);
                } else {
                    double d0 = (double)this.getDropChances().byEquipment(equipmentslot);
                    if (d0 > 1.0D) {
                        this.spawnAtLocation(p_34399_, itemstack);
                    }
                }
            }
        }

        villager.setVillagerData(this.getVillagerData());
        villager.setVillagerDataFinalized(true);
        if (this.gossips != null) {
            villager.setGossips(this.gossips);
        }

        if (this.tradeOffers != null) {
            villager.setOffers(this.tradeOffers.copy());
        }

        villager.setVillagerXp(this.villagerXp);
        villager.finalizeSpawn(p_34399_, p_34399_.getCurrentDifficultyAt(villager.blockPosition()), EntitySpawnReason.CONVERSION, (SpawnGroupData)null);
        villager.refreshBrain(p_34399_);
        if (this.conversionStarter != null) {
            Player player = p_34399_.getPlayerByUUID(this.conversionStarter);
            if (player instanceof ServerPlayer) {
                p_34399_.onReputationEvent(ReputationEventType.ZOMBIE_VILLAGER_CURED, player, villager);
            }
        }

        villager.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 200, 0));
        if (!this.isSilent()) {
            p_34399_.levelEvent((Player)null, 1027, this.blockPosition(), 0);
        }
        net.neoforged.neoforge.event.EventHooks.onLivingConvert(this, villager);
    }

    private int getConversionProgress() {
        int i = 1;
        if (this.random.nextFloat() < 0.01F) {
            int j = 0;
            BlockPos.MutableBlockPos blockpos$mutableblockpos = new BlockPos.MutableBlockPos();

            for(int k = (int)this.getX() - 4; k < (int)this.getX() + 4 && j < 14; ++k) {
                for(int l = (int)this.getY() - 4; l < (int)this.getY() + 4 && j < 14; ++l) {
                    for(int i1 = (int)this.getZ() - 4; i1 < (int)this.getZ() + 4 && j < 14; ++i1) {
                        BlockState blockstate = this.level().getBlockState(blockpos$mutableblockpos.set(k, l, i1));
                        if (blockstate.is(Blocks.IRON_BARS) || blockstate.getBlock() instanceof BedBlock) {
                            if (this.random.nextFloat() < 0.3F) {
                                ++i;
                            }

                            ++j;
                        }
                    }
                }
            }
        }

        return i;
    }

    public SimpleContainer getInventory() {
        return this.inventory;
    }

    public SlotAccess getSlot(int p_149995_) {
        int i = p_149995_ - 300;
        return i >= 0 && i < this.inventory.getContainerSize() ? SlotAccess.of(() -> this.inventory.getItem(i), stack -> this.inventory.setItem(i, stack)) : super.getSlot(p_149995_);
    }

    protected void pickUpItem(ServerLevel pickupLevel, ItemEntity p_35467_) {
        InventoryCarrier.pickUpItem(pickupLevel, this, this, p_35467_);
    }

    @Override
    public boolean canPickUpLoot() {
        return super.canPickUpLoot() || this.getVillagerData().profession().is(VillagerProfession.FARMER);
    }

    public boolean wantsToPickUp(ServerLevel pickupLevel, ItemStack p_35543_) {
        Item item = p_35543_.getItem();
        return (WANTED_ITEMS.contains(item) || this.getVillagerData().profession().value().requestedItems().contains(item)) && this.getInventory().canAddItem(p_35543_);
    }

    public boolean hasFarmSeeds() {
        return this.getInventory().hasAnyMatching((p_281096_) -> {
            return p_281096_.is(ItemTags.VILLAGER_PLANTABLE_SEEDS);
        });
    }

    public float getVoicePitch() {
        return this.isBaby() ? (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 2.0F : (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F;
    }

    public SoundEvent getAmbientSound() {
        return SoundEvents.ZOMBIE_VILLAGER_AMBIENT;
    }

    public SoundEvent getHurtSound(DamageSource p_34404_) {
        return SoundEvents.ZOMBIE_VILLAGER_HURT;
    }

    public SoundEvent getDeathSound() {
        return SoundEvents.ZOMBIE_VILLAGER_DEATH;
    }

    public SoundEvent getStepSound() {
        return SoundEvents.ZOMBIE_VILLAGER_STEP;
    }

    public void setTradeOffers(@Nullable MerchantOffers offers) {
        this.tradeOffers = offers == null ? null : offers.copy();
    }

    public void setGossips(@Nullable GossipContainer gossips) {
        this.gossips = gossips == null ? null : gossips.copy();
    }

    @Nullable
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor p_34378_, DifficultyInstance p_34379_, EntitySpawnReason p_34380_, @Nullable SpawnGroupData spawnDataIn) {
        spawnDataIn = super.finalizeSpawn(p_34378_, p_34379_, p_34380_, spawnDataIn);
        this.finalizeVillagerType(p_34378_, this.blockPosition());
        return spawnDataIn;
    }

    @Override
    public boolean getVillagerDataFinalized() {
        return this.villagerDataFinalized;
    }

    @Override
    public void setVillagerDataFinalized(boolean finalized) {
        this.villagerDataFinalized = finalized;
    }

    public void setVillagerData(VillagerData p_34376_) {
        VillagerData villagerdata = this.getVillagerData();
        if (!villagerdata.profession().equals(p_34376_.profession())) {
            this.tradeOffers = null;
        }

        this.entityData.set(DATA_VILLAGER_DATA, p_34376_);
    }

    public VillagerData getVillagerData() {
        return this.entityData.get(DATA_VILLAGER_DATA);
    }

    public int getVillagerXp() {
        return this.villagerXp;
    }

    public void setVillagerXp(int p_34374_) {
        this.villagerXp = p_34374_;
    }
}
