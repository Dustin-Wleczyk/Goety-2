package com.Polarice3.Goety.common.entities.projectiles;

import com.Polarice3.Goety.utils.BrewPotionData;
import java.util.Optional;
import net.minecraft.core.Holder;
import com.Polarice3.Goety.utils.EntitySaveData;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import com.Polarice3.Goety.client.particles.CircleExplodeParticleOption;
import com.Polarice3.Goety.client.particles.FoggyCloudParticleOption;
import com.Polarice3.Goety.client.particles.ModParticleTypes;
import com.Polarice3.Goety.client.particles.SphereExplodeParticleOption;
import com.Polarice3.Goety.common.entities.util.AbstractTrap;
import com.Polarice3.Goety.utils.ColorUtil;
import com.Polarice3.Goety.utils.MobUtil;
import com.Polarice3.Goety.utils.ModDamageSource;
import com.Polarice3.Goety.utils.ServerParticleUtil;
import com.google.common.collect.Lists;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

public class AcidPool extends AbstractTrap {
    private static final EntityDataAccessor<Float> DATA_RADIUS = SynchedEntityData.defineId(AcidPool.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_DAMAGE = SynchedEntityData.defineId(AcidPool.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_PERCENT_DAMAGE = SynchedEntityData.defineId(AcidPool.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_COLOR = SynchedEntityData.defineId(AcidPool.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_WARMUP_COLOR = SynchedEntityData.defineId(AcidPool.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_INV_TIME = SynchedEntityData.defineId(AcidPool.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<String> DATA_SOUND_EVENT = SynchedEntityData.defineId(AcidPool.class, EntityDataSerializers.STRING);
    private Optional<Holder<Potion>> potion = Optional.empty();
    private final List<MobEffectInstance> effects = Lists.newArrayList();
    private boolean fixedColor;
    private boolean explodeEffect = true;
    private int warmupDelayTicks = 0;
    private int lifeTick;
    private boolean sentSpikeEvent;

    public AcidPool(EntityType<?> entityTypeIn, Level worldIn) {
        super(entityTypeIn, worldIn);
        this.setParticle(ModParticleTypes.NONE.get());
        this.setDuration(50);
    }

    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_COLOR, 0x44b529);
        builder.define(DATA_WARMUP_COLOR, 0x44b529);
        builder.define(DATA_INV_TIME, -1);
        builder.define(DATA_RADIUS, 2.0F);
        builder.define(DATA_DAMAGE, 2.0F);
        builder.define(DATA_PERCENT_DAMAGE, 0.0F);
        builder.define(DATA_SOUND_EVENT, "");
    }

    public void onSyncedDataUpdated(EntityDataAccessor<?> p_19729_) {
        if (DATA_RADIUS.equals(p_19729_)) {
            this.refreshDimensions();
        }

        super.onSyncedDataUpdated(p_19729_);
    }

    public EntityDimensions getDimensions(Pose p_19721_) {
        return EntityDimensions.scalable(this.radius() * 2.0F, 0.5F);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput saveOutput) {
        super.addAdditionalSaveData(saveOutput);
        CompoundTag compound = new CompoundTag();
        compound.putBoolean("Active", this.sentSpikeEvent);
        compound.putBoolean("ExplodeEffect", this.explodeEffect);
        compound.putFloat("Radius", this.radius());
        compound.putFloat("Damage", this.getDamage());
        compound.putFloat("PercentDamage", this.getPercentDamage());
        compound.putInt("Color", this.getColor());
        compound.putInt("WarmupColor", this.getWarmupColor());
        compound.putInt("InvTime", this.getInvTime());
        compound.putInt("Warmup", this.getWarmupDelayTicks());
        compound.putInt("LifeTick", this.lifeTick);
        compound.putString("Sound", this.getSoundEvent());
        this.potion.ifPresent(potion -> compound.store("Potion", Potion.CODEC, potion));

        if (!this.effects.isEmpty()) {
            compound.store("Effects", MobEffectInstance.CODEC.listOf(), this.effects);
        }
        saveOutput.store(compound);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput saveInput) {
        super.readAdditionalSaveData(saveInput);
        CompoundTag compound = EntitySaveData.read(saveInput);
        if (compound.contains("Active")){
            this.sentSpikeEvent = compound.getBooleanOr("Active", false);
        }
        if (compound.contains("ExplodeEffect")){
            this.explodeEffect = compound.getBooleanOr("ExplodeEffect", false);
        }
        if (compound.contains("Radius")){
            this.setRadius(compound.getFloatOr("Radius", 0.0F));
        }
        if (compound.contains("Damage")){
            this.setDamage(compound.getFloatOr("Damage", 0.0F));
        }
        if (compound.contains("PercentDamage")){
            this.setPercentDamage(compound.getFloatOr("PercentDamage", 0.0F));
        }
        if (compound.contains("Color")){
            this.setUnfixedColor(compound.getIntOr("Color", 0));
        }
        if (compound.contains("WarmupColor")){
            this.setWarmupColor(compound.getIntOr("WarmupColor", 0));
        }
        if (compound.contains("InvTime")){
            this.setInvTime(compound.getIntOr("InvTime", 0));
        }
        if (compound.contains("Warmup")){
            this.setWarmupDelayTicks(compound.getIntOr("Warmup", 0));
        }
        if (compound.contains("LifeTick")){
            this.lifeTick = compound.getIntOr("LifeTick", 0);
        }
        if (compound.contains("Sound")){
            this.setSoundEvent(compound.getStringOr("Sound", ""));
        }
        this.setPotion(compound.read("Potion", Potion.CODEC));

        if (EntitySaveData.contains(compound, "Effects", 9)) {
            ListTag listtag = compound.getListOrEmpty("Effects");
            this.effects.clear();

            for (var effect : listtag) {
                BrewPotionData.decodeEffect(effect).ifPresent(this::addEffect);
            }
        }
    }

    public void setRadius(float p_19713_) {
        if (!this.level().isClientSide()) {
            this.getEntityData().set(DATA_RADIUS, Mth.clamp(p_19713_, 0.0F, 32.0F));
        }
    }

    public void setDamage(float damage) {
        this.getEntityData().set(DATA_DAMAGE, damage);
    }

    public float getDamage() {
        return this.getEntityData().get(DATA_DAMAGE);
    }

    public void setPercentDamage(float damage) {
        this.getEntityData().set(DATA_PERCENT_DAMAGE, damage);
    }

    public float getPercentDamage() {
        return this.getEntityData().get(DATA_PERCENT_DAMAGE);
    }

    private void updateColor() {
        if (this.potion.isEmpty() && this.effects.isEmpty()) {
            this.getEntityData().set(DATA_COLOR, 0);
        } else {
            this.getEntityData().set(DATA_COLOR, BrewPotionData.effectColor(this.potion, this.effects));
        }

    }

    public void setPotion(Holder<Potion> potion) {
        this.setPotion(Optional.of(potion));
    }

    private void setPotion(Optional<Holder<Potion>> potion) {
        this.potion = potion;
        if (!this.fixedColor) {
            this.updateColor();
        }
    }

    public void addEffect(MobEffectInstance p_19717_) {
        this.effects.add(p_19717_);
        if (!this.fixedColor) {
            this.updateColor();
        }
    }

    public int getColor() {
        return this.getEntityData().get(DATA_COLOR);
    }

    public void setColor(int p_19715_) {
        this.fixedColor = true;
        this.getEntityData().set(DATA_COLOR, p_19715_);
    }

    public void setUnfixedColor(int p_19715_) {
        this.getEntityData().set(DATA_COLOR, p_19715_);
    }

    public List<MobEffectInstance> getEffects() {
        List<MobEffectInstance> list = new ArrayList<>();

        for (MobEffectInstance mobeffectinstance : BrewPotionData.baseEffects(this.potion)) {
            list.add(new MobEffectInstance(mobeffectinstance.getEffect(), mobeffectinstance.mapDuration((p_267926_) -> p_267926_ / 4), mobeffectinstance.getAmplifier(), mobeffectinstance.isAmbient(), mobeffectinstance.isVisible()));
        }

        if (!this.effects.isEmpty()) {
            list.addAll(this.effects);
        }
        return list;
    }

    public int getWarmupColor() {
        return this.getEntityData().get(DATA_WARMUP_COLOR);
    }

    public void setWarmupColor(int p_19715_) {
        this.getEntityData().set(DATA_WARMUP_COLOR, p_19715_);
    }

    public int getInvTime() {
        return this.getEntityData().get(DATA_INV_TIME);
    }

    public void setInvTime(int p_19715_) {
        this.getEntityData().set(DATA_INV_TIME, p_19715_);
    }

    public int getWarmupDelayTicks() {
        return this.warmupDelayTicks;
    }

    public void setWarmupDelayTicks(int p_19715_) {
        this.warmupDelayTicks = p_19715_;
    }

    public String getSoundEvent() {
        return this.getEntityData().get(DATA_SOUND_EVENT);
    }

    public void setSoundEvent(String p_19715_) {
        this.getEntityData().set(DATA_SOUND_EVENT, p_19715_);
    }

    public void setSoundEvent(Identifier location) {
        this.setSoundEvent(location.toString());
    }

    public void setSoundEvent(SoundEvent soundEvent) {
        this.setSoundEvent(soundEvent.location());
    }

    public void setExplodeEffect(boolean explodeEffect) {
        this.explodeEffect = explodeEffect;
    }

    public void refreshDimensions() {
        double d0 = this.getX();
        double d1 = this.getY();
        double d2 = this.getZ();
        super.refreshDimensions();
        this.setPos(d0, d1, d2);
    }

    @Override
    public float radius() {
        return this.entityData.get(DATA_RADIUS);
    }

    public void tick() {
        super.tick();
        if (this.level() instanceof ServerLevel serverLevel) {
            if (this.getWarmupDelayTicks() <= 0) {
                if (!this.sentSpikeEvent) {
                    this.sentSpikeEvent = true;
                    if (this.explodeEffect) {
                        SoundEvent soundEvent = SoundEvent.createVariableRangeEvent(Identifier.parse(this.getSoundEvent()));
                        this.playSound(soundEvent, 1.0F, 1.0F);
                        ColorUtil colorUtil = new ColorUtil(this.getColor());
                        ServerParticleUtil.circularParticles(serverLevel, ModParticleTypes.BIG_CULT_SPELL.get(), this.getX(), this.getY() + 1.0F, this.getZ(), colorUtil.red(), colorUtil.green(), colorUtil.blue(), this.radius());
                        ServerParticleUtil.circularParticles(serverLevel, ModParticleTypes.ROLLING_SPIRAL.get(), this.getX(), this.getY() + 1.0F, this.getZ(), colorUtil.red(), colorUtil.green(), colorUtil.blue(), this.radius());
                        serverLevel.sendParticles(new SphereExplodeParticleOption(colorUtil.red(), colorUtil.green(), colorUtil.blue(), this.radius(), 1), this.getX(), this.getY(), this.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
                        serverLevel.sendParticles(new CircleExplodeParticleOption(colorUtil.red(), colorUtil.green(), colorUtil.blue(), this.radius(), 1), this.getX(), this.getY(), this.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
                    }
                }
            } else {
                --this.warmupDelayTicks;
                if (this.level().getRandom().nextBoolean()) {
                    ColorUtil colorUtil = new ColorUtil(this.getWarmupColor());
                    ServerParticleUtil.circularParticles(serverLevel, ModParticleTypes.BIG_CULT_SPELL.get(), this.getX(), this.getY() - 0.5F, this.getZ(), colorUtil.red(), colorUtil.green(), colorUtil.blue(), this.radius() / 2.0F);
                }
            }

            if (this.sentSpikeEvent){
                ++this.lifeTick;
                if (this.getParticle() == null || this.getParticle() == ModParticleTypes.NONE.get()) {
                    if (this.tickCount % 5 == 0) {
                        serverLevel.sendParticles(new FoggyCloudParticleOption(new ColorUtil(this.getColor()), this.radius() / 2.0F, 1), this.getX(), this.getY() + 0.25D, this.getZ(), 1, 0, 0, 0, 0);
                    }
                }
                this.poolTick();
                if (this.lifeTick >= this.getDuration()) {
                    this.discard();
                }
            }
        }
    }

    public void poolTick(){
        List<LivingEntity> targets = new ArrayList<>();
        for (LivingEntity livingEntity : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox())){
            if (this.owner != null) {
                if (livingEntity != this.owner && !MobUtil.areAllies(this.owner, livingEntity)) {
                    targets.add(livingEntity);
                }
            } else {
                targets.add(livingEntity);
            }
        }
        if (!targets.isEmpty()){
            for (LivingEntity livingEntity : targets) {
                if (EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(livingEntity)) {
                    float damage = this.getDamage();
                    if (this.getPercentDamage() > 0.0F) {
                        damage = livingEntity.getMaxHealth() * this.getPercentDamage();
                    }
                    boolean flag;
                    if (this.owner != null) {
                        flag = livingEntity.hurtOrSimulate(ModDamageSource.acid(this, this.owner), damage);
                    } else {
                        flag = livingEntity.hurtOrSimulate(this.damageSources().magic(), damage);
                    }
                    if (flag) {
                        if (this.getInvTime() > -1) {
                            livingEntity.setInvulnerableTime(this.getInvTime());
                        }
                        if (!this.getEffects().isEmpty()) {
                            for (MobEffectInstance mobeffectinstance1 : this.getEffects()) {
                                if (mobeffectinstance1.getEffect().value().isInstantaneous()) {
                                    BrewPotionData.applyInstant(mobeffectinstance1, this, this.getOwner(), livingEntity, 0.5D);
                                } else {
                                    livingEntity.addEffect(new MobEffectInstance(mobeffectinstance1), this);
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
