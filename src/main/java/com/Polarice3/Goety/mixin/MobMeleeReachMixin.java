package com.Polarice3.Goety.mixin;

import com.Polarice3.Goety.common.entities.neutral.AbstractBroodMother;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Mob.class)
abstract class MobMeleeReachMixin {
    @ModifyExpressionValue(method = "isWithinMeleeAttackRange", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;getHitbox()Lnet/minecraft/world/phys/AABB;"))
    private AABB goety$shieldBroodMotherRider(AABB hitbox, LivingEntity target) {
        if (target.getVehicle() instanceof AbstractBroodMother mount) {
            double exposedBottom = Math.min(hitbox.maxY, hitbox.minY + mount.getRiderShieldingHeight());
            return new AABB(hitbox.minX, exposedBottom, hitbox.minZ, hitbox.maxX, hitbox.maxY, hitbox.maxZ);
        }
        return hitbox;
    }
}
