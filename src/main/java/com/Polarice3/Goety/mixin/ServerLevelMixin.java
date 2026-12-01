package com.Polarice3.Goety.mixin;

import com.Polarice3.Goety.common.effects.GoetyEffects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Based on Baguchi's EnchantWithMob server tick hook.
@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin {
    @Inject(method = "tickNonPassenger", at = @At("HEAD"), cancellable = true)
    private void goety$tickEnchantedMob(Entity entity, CallbackInfo callback) {
        if (entity instanceof Mob mob && mob.hasEffect(GoetyEffects.ENCHANTED)) {
            ProfilerFiller profiler = Profiler.get();
            profiler.push(entity.typeHolder()::getRegisteredName);
            profiler.incrementCounter("tickNonPassenger");
            entity.commonTick();
            entity.tick();
            profiler.pop();
            for (Entity passenger : entity.getPassengers()) {
                this.tickPassenger(entity, passenger);
            }
            callback.cancel();
        }
    }

    @Shadow
    private void tickPassenger(Entity vehicle, Entity passenger) {
        throw new AssertionError();
    }
}
