package com.Polarice3.Goety.common.entities.hostile.illagers;

import com.Polarice3.Goety.utils.EntitySaveData;
import net.minecraft.core.Holder;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.entities.ai.ModMeleeAttackGoal;
import com.Polarice3.Goety.common.magic.spells.SoulHealSpell;
import com.Polarice3.Goety.config.AttributesConfig;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.MobUtil;
import com.Polarice3.Goety.utils.RandomUtil;
import com.google.common.collect.Maps;
import net.minecraft.util.Util;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownSplashPotion;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Map;

public class Inquillager extends HuntingIllagerEntity{
    private static final EntityDataAccessor<Integer> DATA_TYPE_ID = SynchedEntityData.defineId(Inquillager.class, EntityDataSerializers.INT);
    public static final Map<Integer, Identifier> TEXTURE_BY_TYPE = Util.make(Maps.newHashMap(), (map) -> {
        map.put(0, Goety.location("textures/entity/illagers/inquillager/inquillager.png"));
        map.put(1, Goety.location("textures/entity/illagers/inquillager/inquillager_2.png"));
        map.put(2, Goety.location("textures/entity/illagers/inquillager/inquillager_3.png"));
    });
    public int coolDown;
    public int healTimes;

    public Inquillager(EntityType<? extends Inquillager> p_i48556_1_, Level p_i48556_2_) {
        super(p_i48556_1_, p_i48556_2_);
        this.xpReward = 20;
        this.coolDown = 0;
        this.healTimes = 0;
    }

    public Identifier getResourceLocation() {
        return TEXTURE_BY_TYPE.getOrDefault(this.getOutfitType(), TEXTURE_BY_TYPE.get(0));
    }

    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(1, new CastingSpellGoal());
        this.goalSelector.addGoal(2, new Raider.HoldGroundAttackGoal(this, 10.0F));
        this.goalSelector.addGoal(2, new HealingSelfSpellGoal());
        this.goalSelector.addGoal(2, new ThrowPotionGoal(this));
        this.goalSelector.addGoal(2, new AttackGoal(this));
    }

    public static AttributeSupplier.Builder setCustomAttributes(){
        return Mob.createMobAttributes()
                .add(Attributes.FOLLOW_RANGE, 32.0D)
                .add(Attributes.MAX_HEALTH, AttributesConfig.InquillagerHealth.get())
                .add(Attributes.ARMOR, AttributesConfig.InquillagerArmor.get())
                .add(Attributes.MOVEMENT_SPEED, 0.35D)
                .add(Attributes.ATTACK_DAMAGE, AttributesConfig.InquillagerDamage.get());
    }

    public void setConfigurableAttributes(){
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.MAX_HEALTH), AttributesConfig.InquillagerHealth.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.ARMOR), AttributesConfig.InquillagerArmor.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.ATTACK_DAMAGE), AttributesConfig.InquillagerDamage.get());
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_TYPE_ID, 0);
    }

    public void readAdditionalSaveData(ValueInput saveInput) {
        super.readAdditionalSaveData(saveInput);
        CompoundTag pCompound = EntitySaveData.read(saveInput);
        this.coolDown = pCompound.getIntOr("Cooldown", 0);
        this.healTimes = pCompound.getIntOr("HealTimes", 0);
        if (pCompound.contains("Outfit")){
            this.setOutfitType(pCompound.getIntOr("Outfit", 0));
        }
    }

    public void addAdditionalSaveData(ValueOutput saveOutput) {
        super.addAdditionalSaveData(saveOutput);
        CompoundTag pCompound = new CompoundTag();
        pCompound.putInt("Cooldown", this.coolDown);
        pCompound.putInt("HealTimes", this.healTimes);
        pCompound.putInt("Outfit", this.getOutfitType());
        saveOutput.store(pCompound);
    }

    public int getOutfitType() {
        return this.entityData.get(DATA_TYPE_ID);
    }

    public void setOutfitType(int pType) {
        if (pType < 0 || pType >= this.OutfitTypeNumber() + 1) {
            pType = this.random.nextInt(this.OutfitTypeNumber());
        }

        this.entityData.set(DATA_TYPE_ID, pType);
    }

    public int OutfitTypeNumber(){
        return TEXTURE_BY_TYPE.size();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.coolDown > 0){
            --this.coolDown;
        }
    }

    protected void customServerAiStep(ServerLevel aiLevel) {
        super.customServerAiStep(aiLevel);
    }

    public void setCoolDown(int coolDown){
        this.coolDown = coolDown;
    }

    public int getCoolDown() {
        return coolDown;
    }

    public void increaseHealTimes(){
        ++this.healTimes;
    }

    public void setHealTimes(int healTimes){
        this.healTimes = healTimes;
    }

    public int getHealTimes() {
        return healTimes;
    }

    @Override
    protected SoundEvent getCastingSoundEvent() {
        return SoundEvents.EVOKER_CAST_SPELL;
    }

    @Nullable
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor pLevel, DifficultyInstance pDifficulty, EntitySpawnReason pReason, @Nullable SpawnGroupData pSpawnData) {
        SpawnGroupData ilivingentitydata = super.finalizeSpawn(pLevel, pDifficulty, pReason, pSpawnData);
        ((GroundPathNavigation)this.getNavigation()).setCanOpenDoors(true);
        RandomSource randomSource = pLevel.getRandom();
        this.populateDefaultEquipmentSlots(randomSource, pDifficulty);
        this.populateDefaultEquipmentEnchantments(pLevel, randomSource, pDifficulty);
        this.setOutfitType(RandomUtil.nextInt(pLevel.getRandom(), this.OutfitTypeNumber()));
        return ilivingentitydata;
    }

    public boolean hurtServer(ServerLevel damageLevel, @Nonnull DamageSource source, float amount) {
        if (source.is(DamageTypeTags.WITCH_RESISTANT_TO)){
            return false;
        } else {
            return super.hurtServer(damageLevel, source, amount);
        }
    }

    protected void populateDefaultEquipmentSlots(RandomSource randomSource, DifficultyInstance pDifficulty) {
        if (this.getCurrentRaid() == null) {
            this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
        }
    }

    @Override
    protected void enchantSpawnedWeapon(ServerLevelAccessor level, RandomSource randomSource, DifficultyInstance difficulty) {
        super.enchantSpawnedWeapon(level, randomSource, difficulty);
        ItemStack itemstack = this.getMainHandItem();
        if (itemstack.getItem() == Items.IRON_SWORD) {
            var enchantment = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FIRE_ASPECT);
            if (EnchantmentHelper.getItemEnchantmentLevel(enchantment, itemstack) == 0) {
                EnchantmentHelper.updateEnchantments(itemstack, enchantments -> enchantments.set(enchantment, 2));
            }
            this.setItemSlot(EquipmentSlot.MAINHAND, itemstack);
        }
    }

    @Override
        public IllagerArmPose getArmPose() {
        if (this.isCastingSpell()) {
            return IllagerArmPose.SPELLCASTING;
        } else if (this.isAggressive()) {
            return IllagerArmPose.ATTACKING;
        } else {
            return this.isCelebrating() ? IllagerArmPose.CELEBRATING : IllagerArmPose.CROSSED;
        }
    }

    protected SoundEvent getAmbientSound() {
        return ModSounds.INQUILLAGER_AMBIENT.get();
    }

    protected SoundEvent getDeathSound() {
        return ModSounds.INQUILLAGER_DEATH.get();
    }

    protected SoundEvent getHurtSound(DamageSource pDamageSource) {
        return ModSounds.INQUILLAGER_HURT.get();
    }

    public SoundEvent getCelebrateSound() {
        return ModSounds.INQUILLAGER_CELEBRATE.get();
    }

    @Override
    public void applyRaidBuffs(ServerLevel raidLevel, int pWave, boolean p_213660_2_) {
        ItemStack itemstack = new ItemStack(Items.IRON_SWORD);
        Raid raid = this.getCurrentRaid();
        int i = 2;
        if (pWave > raid.getNumGroups(Difficulty.NORMAL)) {
            i = 4;
        }

        boolean flag = this.random.nextFloat() <= raid.getEnchantOdds();
        if (flag) {
            var enchantments = raidLevel.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
            itemstack.enchant(enchantments.getOrThrow(Enchantments.SHARPNESS), i);
        }

        this.setItemSlot(EquipmentSlot.MAINHAND, itemstack);
    }

    class CastingSpellGoal extends SpellcasterCastingSpellGoal {
        private CastingSpellGoal() {
        }

        public void tick() {
            if (Inquillager.this.getTarget() != null) {
                Inquillager.this.getLookControl().setLookAt(Inquillager.this.getTarget(), (float)Inquillager.this.getMaxHeadYRot(), (float)Inquillager.this.getMaxHeadXRot());
            }

        }
    }

    class HealingSelfSpellGoal extends SpellcasterUseSpellGoal {

        private HealingSelfSpellGoal() {
        }

        public boolean canUse() {
            if (!super.canUse()) {
                return false;
            } else {
                return Inquillager.this.getHealth() < Inquillager.this.getMaxHealth()/2 && Inquillager.this.getCoolDown() <= 0;
            }
        }

        protected int getCastWarmupTime() {
            return 40;
        }

        protected int getCastingTime() {
            return 40;
        }

        protected int getCastingInterval() {
            return 20;
        }

        protected void performSpellCasting() {
            if (Inquillager.this.level() instanceof ServerLevel) {
                new SoulHealSpell().mobSpellResult(Inquillager.this, ItemStack.EMPTY);
                if (Inquillager.this.getHealTimes() > 3){
                    Inquillager.this.setHealTimes(0);
                    Inquillager.this.setCoolDown(1000);
                } else {
                    Inquillager.this.increaseHealTimes();
                    Inquillager.this.setCoolDown(200);
                }
            }
        }

        protected SoundEvent getSpellPrepareSound() {
            return SoundEvents.EVOKER_PREPARE_SUMMON;
        }

        protected IllagerSpell getSpell() {
            return IllagerSpell.SUMMON_VEX;
        }
    }

    static class ThrowPotionGoal extends Goal {
        public int bombTimer;
        public Inquillager inquillager;

        public ThrowPotionGoal(Inquillager inquillager){
            this.inquillager = inquillager;
        }

        @Override
        public boolean canUse() {
            if (this.inquillager.getTarget() != null){
                LivingEntity livingEntity = this.inquillager.getTarget();
                boolean noRaiders = livingEntity.level().getEntitiesOfClass(Raider.class, livingEntity.getBoundingBox().inflate(5.0D), (entity) -> !(entity instanceof Inquillager) && !(entity instanceof Tormentor)).isEmpty();
                boolean noRaiders2 = this.inquillager.level().getEntitiesOfClass(Raider.class, this.inquillager.getBoundingBox().inflate(5.0D), (entity) -> !(entity instanceof Inquillager) && !(entity instanceof Tormentor)).isEmpty();
                return this.inquillager.distanceTo(livingEntity) > 4.0
                        && this.inquillager.distanceTo(livingEntity) <= 10
                        && this.inquillager.getSensing().hasLineOfSight(livingEntity)
                        && noRaiders && noRaiders2;
            } else {
                return false;
            }
        }

        @Override
        public boolean canContinueToUse() {
            return this.inquillager.getTarget() != null && !this.inquillager.getTarget().isDeadOrDying();
        }

        @Override
        public void stop() {
            this.bombTimer = 0;
        }

        @Override
        public void tick() {
            super.tick();
            LivingEntity livingEntity = this.inquillager.getTarget();
            if (livingEntity != null) {
                ++this.bombTimer;
                if (this.bombTimer >= 60 && this.inquillager.level() instanceof ServerLevel level) {
                    Vec3 vector3d = livingEntity.getDeltaMovement();
                    double d0 = livingEntity.getX() + vector3d.x - this.inquillager.getX();
                    double d1 = livingEntity.getEyeY() - (double) 1.1F - this.inquillager.getY();
                    double d2 = livingEntity.getZ() + vector3d.z - this.inquillager.getZ();
                    float f = Mth.sqrt((float) (d0 * d0 + d2 * d2));
                    Holder<Potion> potion;
                    if (livingEntity.isInvertedHealAndHarm()) {
                        potion = Potions.HEALING;
                    } else {
                        potion = Potions.HARMING;
                    }
                    ItemStack potionStack = PotionContents.createItemStack(Items.SPLASH_POTION, potion);
                    Projectile.spawnProjectileUsingShoot(ThrownSplashPotion::new, level, potionStack, this.inquillager,
                            d0, d1 + f * 0.2F, d2, 0.75F, 8.0F);
                    if (!this.inquillager.isSilent()) {
                        this.inquillager.level().playSound((Player) null, this.inquillager.getX(), this.inquillager.getY(), this.inquillager.getZ(), SoundEvents.WITCH_THROW, this.inquillager.getSoundSource(), 1.0F, 0.8F + this.inquillager.random.nextFloat() * 0.4F);
                    }
                    this.bombTimer = 0;
                }
            }
        }
    }

    static class AttackGoal extends ModMeleeAttackGoal {
        public AttackGoal(Inquillager p_i50577_2_) {
            super(p_i50577_2_, 1.0D, false);
        }
    }
}
