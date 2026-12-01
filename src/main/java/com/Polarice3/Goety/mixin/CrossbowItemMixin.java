package com.Polarice3.Goety.mixin;

import com.Polarice3.Goety.common.entities.ally.illager.PillagerServant;
import com.Polarice3.Goety.common.entities.hostile.illagers.Conquillager;
import com.Polarice3.Goety.common.entities.neutral.AbstractSkeletonPillager;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.CrossbowItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CrossbowItem.class)
public abstract class CrossbowItemMixin {
    @Inject(method = "shootProjectile", at = @At("HEAD"), cancellable = true)
    private void goety$shootCustomProjectile(LivingEntity shooter, Projectile projectile, int index, float power,
            float uncertainty, float angle, LivingEntity target, CallbackInfo ci) {
        if (projectile instanceof AbstractArrow arrow) {
            if (shooter instanceof PillagerServant servant) {
                servant.applyCrossbowArrowDamage(arrow);
            } else if (shooter instanceof AbstractSkeletonPillager pillager) {
                pillager.applyCrossbowArrowDamage(arrow);
            }
        }
        if (shooter instanceof Conquillager conquillager && target != null) {
            conquillager.shootCrossbowProjectile(shooter, target, projectile, angle, 1.6F);
            ci.cancel();
        }
    }
}
