package com.Polarice3.Goety.mixin;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(LivingEntity.class)
public interface LivingEntityAccessor {
    @Invoker("setLivingEntityFlag")
    void goety$setLivingEntityFlag(int flag, boolean value);

    @Accessor(value = "lerpHeadSteps")
    void goety$setLerpHeadSteps(int lerpHeadSteps);

    @Accessor("noJumpDelay")
    int goety$getNoJumpDelay();

    @Accessor("lastDamageSource")
    void goety$setLastDamageSource(DamageSource source);

    @Accessor("lastDamageStamp")
    void goety$setLastDamageStamp(long gameTime);

    @Accessor("lastHurtByMobTimestamp")
    void goety$setLastHurtByMobTimestamp(int timestamp);

}
