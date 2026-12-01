package com.Polarice3.Goety.mixin;

import com.Polarice3.Goety.api.entities.IAutoRideable;
import com.Polarice3.Goety.api.entities.IOwned;
import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.common.entities.ally.golem.RedstoneMonstrosity;
import com.Polarice3.Goety.common.entities.ally.undead.GraveMonstrosity;
import com.Polarice3.Goety.common.entities.boss.Apostle;
import com.Polarice3.Goety.common.entities.boss.EnderKeeper;
import com.Polarice3.Goety.common.entities.boss.Vizier;
import com.Polarice3.Goety.common.entities.hostile.illagers.HostileRedstoneMonstrosity;
import com.Polarice3.Goety.config.AttributesConfig;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.tags.DamageTypeTags;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import com.Polarice3.Goety.config.MainConfig;
import com.Polarice3.Goety.config.MobsConfig;
import com.Polarice3.Goety.init.ModTags;
import com.Polarice3.Goety.utils.LichdomHelper;
import com.Polarice3.Goety.utils.MobUtil;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.function.Predicate;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin extends Entity {
    @Shadow public abstract boolean hasEffect(Holder<MobEffect> p_21024_);

    @Shadow public abstract float getMaxHealth();

    @Shadow public abstract boolean wasExperienceConsumed();

    @Shadow @Nullable public abstract LivingEntity getLastHurtByMob();

    @Shadow public abstract int getExperienceReward(ServerLevel level, @Nullable Entity killer);

    @Shadow protected int lastHurtByPlayerMemoryTime;

    @Shadow protected abstract boolean isAlwaysExperienceDropper();

    @Shadow public abstract Map<Holder<MobEffect>, MobEffectInstance> getActiveEffectsMap();

    protected LivingEntityMixin(EntityType<? extends Entity> p_20966_, Level p_20967_) {
        super(p_20966_, p_20967_);
    }

    @WrapOperation(
            method = "actuallyHurt",
            at = @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/common/damagesource/DamageContainer;getNewDamage()F"),
            slice = @Slice(from = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;setAbsorptionAmount(F)V"))
    )
    private float goety$limitBossHealthDamage(DamageContainer damage, Operation<Float> original) {
        float healthDamage = original.call(damage);
        if (damage.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return healthDamage;
        }

        float limit = switch ((LivingEntity) (Object) this) {
            case Apostle ignored -> AttributesConfig.ApostleDamageCap.get().floatValue();
            case Vizier ignored -> AttributesConfig.VizierDamageCap.get().floatValue();
            case EnderKeeper ignored -> AttributesConfig.EnderKeeperDamageCap.get().floatValue();
            case GraveMonstrosity ignored -> AttributesConfig.GraveMonstrosityDamageCap.get().floatValue();
            case RedstoneMonstrosity ignored -> AttributesConfig.RedstoneMonstrosityDamageCap.get().floatValue();
            case HostileRedstoneMonstrosity ignored -> AttributesConfig.RedstoneMonstrosityDamageCap.get().floatValue();
            default -> healthDamage;
        };
        if (healthDamage > limit) {
            damage.setNewDamage(limit);
            return limit;
        }
        return healthDamage;
    }

    @Inject(method = "isInvertedHealAndHarm", at = @At("HEAD"), cancellable = true)
    private void goety$invertLichHealing(CallbackInfoReturnable<Boolean> cir) {
        if (LichdomHelper.isLich(this)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "canBeAffected", at = @At("HEAD"), cancellable = true)
    private void goety$checkLichEffect(MobEffectInstance effect, CallbackInfoReturnable<Boolean> cir) {
        if (LichdomHelper.isLich(this) && (effect.is(MobEffects.POISON) || effect.is(MobEffects.REGENERATION))) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "dropExperience", at = @At("HEAD"))
    private void goety$dropServantExperience(ServerLevel level, @Nullable Entity killer, CallbackInfo ci) {
        if (this.lastHurtByPlayerMemoryTime <= 0 && !this.isAlwaysExperienceDropper()
                && !this.wasExperienceConsumed() && level.getGameRules().get(GameRules.MOB_DROPS)
                && this.getLastHurtByMob() instanceof IOwned owned && owned.getMasterOwner() instanceof Player player) {
            LivingEntity victim = (LivingEntity) (Object) this;
            int reward = EventHooks.getExperienceDrop(victim, player, this.getExperienceReward(level, killer));
            ExperienceOrb.award(level, this.position(), reward);
        }
    }

    @Inject(method = "canAttack(Lnet/minecraft/world/entity/LivingEntity;)Z", at = @At("HEAD"), cancellable = true)
    public void canAttack(LivingEntity target, CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
        if (MainConfig.LichUndeadFriends.get()) {
            if (MobUtil.isUndead(this) || this.is(ModTags.EntityTypes.LICH_NEUTRAL)) {
                if (LichdomHelper.isLich(target)) {
                    if (MainConfig.LichPowerfulFoes.get()) {
                        if (this.getMaxHealth() <= MainConfig.LichPowerfulFoesHealth.get()){
                            callbackInfoReturnable.setReturnValue(false);
                        }
                    } else {
                        callbackInfoReturnable.setReturnValue(false);
                    }
                }
            }
        }
    }

    @Inject(method = "isSensitiveToWater", at = @At("HEAD"), cancellable = true)
    public void isSensitiveToWater(CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
        if (this.hasEffect(GoetyEffects.SNOW_SKIN)) {
            callbackInfoReturnable.setReturnValue(true);
        }
    }

    @Inject(method = "randomTeleport(DDDZLjava/util/function/Predicate;Lnet/minecraft/world/item/ItemStack;)Z",
            at = @At("HEAD"), cancellable = true)
    private void goety$preventTeleport(double x, double y, double z, boolean showParticles,
                                     Predicate<BlockState> isInvalidPosition, ItemStack consumedStack,
                                     CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
        if (this.hasEffect(GoetyEffects.ENDER_GROUND)) {
            callbackInfoReturnable.setReturnValue(false);
        }
    }

    @Inject(method = "jumpFromGround", at = @At("HEAD"), cancellable = true)
    public void jumpFromGround(CallbackInfo callbackInfo) {
        if (this.hasEffect(GoetyEffects.STUNNED) || this.hasEffect(GoetyEffects.TANGLED)) {
            callbackInfo.cancel();
        }
    }

    @Inject(method = "travelRidden", at = @At("HEAD"), cancellable = true)
    public void travelRidden(Player player, Vec3 vec3, CallbackInfo callbackInfo) {
        if (this instanceof IAutoRideable rideable && rideable.isAutonomous()){
            callbackInfo.cancel();
        }
    }

    @Inject(method = "updateInvisibilityStatus", at = @At(value = "TAIL"))
    public void updateInvisibilityStatus(CallbackInfo callbackInfo) {
        if (this.hasEffect(GoetyEffects.SHADOW_WALK)) {
            this.setInvisible(true);
        }
    }

    @Inject(method = "addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z", at = @At("HEAD"), cancellable = true)
    public void addEffect(MobEffectInstance instance, Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (entity != null) {
            if (entity instanceof IOwned) {
                if (!MobsConfig.ServantsHarmEffectApply.get()) {
                    if (instance.getEffect().value().getCategory() == MobEffectCategory.HARMFUL) {
                        if (MobUtil.areAllies(this, entity)) {
                            cir.setReturnValue(false);
                        }
                    }
                }
            }
        }
    }

    @Inject(method = "hasEffect", at = @At("HEAD"), cancellable = true)
    public void goetyHasEffect(Holder<MobEffect> mobEffect, CallbackInfoReturnable<Boolean> cir) {
        if (mobEffect == MobEffects.POISON) {
            if (this.getActiveEffectsMap().containsKey(GoetyEffects.ACID_VENOM)) {
                cir.setReturnValue(true);
            }
        }
    }
}
