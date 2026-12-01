package com.Polarice3.Goety.mixin;

import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Entity.class)
public interface EntityMovementAccess {
    @Accessor("nextStep")
    float goety$getNextStep();

    @Accessor("nextStep")
    void goety$setNextStep(float distance);
}
