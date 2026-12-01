package com.Polarice3.Goety.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(CrossbowItem.class)
public interface CrossbowItemAccess {
    @Invoker("getProjectileShotVector")
    static Vector3f goety$getProjectileShotVector(LivingEntity shooter, Vec3 direction, float angle) {
        throw new AssertionError();
    }
}
