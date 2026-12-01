package com.Polarice3.Goety.mixin;

import com.Polarice3.Goety.utils.MobUtil;
import com.Polarice3.Goety.api.entities.IOwned;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(WitherBoss.class)
public abstract class WitherBossMixin extends Monster {

    protected WitherBossMixin(EntityType<? extends Monster> p_33002_, Level p_33003_) {
        super(p_33002_, p_33003_);
    }

    @Shadow
    public abstract int getInvulnerableTicks();

    @Shadow
    public abstract boolean isPowered();

    @Shadow
    private int destroyBlocksTick;

    @Shadow
    @Final
    private int[] idleHeadUpdates;

    @Inject(method = "hurtServer(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)Z", at = @At(value = "HEAD"), cancellable = true)
    private void goety$allowUndeadServantDamage(ServerLevel level, DamageSource damageSource, float amount, CallbackInfoReturnable<Boolean> callbackInfo) {
        if (!(damageSource.getEntity() instanceof LivingEntity attacker)
                || !(attacker instanceof IOwned) || !MobUtil.isUndead(attacker)) {
            return;
        }

        if (this.isInvulnerableTo(level, damageSource)
                || (this.getInvulnerableTicks() > 0 && !damageSource.is(DamageTypeTags.BYPASSES_INVULNERABILITY))
                || (this.isPowered() && damageSource.getDirectEntity() instanceof AbstractArrow)) {
            callbackInfo.setReturnValue(false);
            return;
        }

        if (this.destroyBlocksTick <= 0) {
            this.destroyBlocksTick = 20;
        }
        for (int i = 0; i < this.idleHeadUpdates.length; ++i) {
            this.idleHeadUpdates[i] += 3;
        }

        callbackInfo.setReturnValue(super.hurtServer(level, damageSource, amount));
    }
}
