package com.Polarice3.Goety.mixin;

import net.minecraft.world.entity.projectile.Projectile;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Projectile.class)
public interface ProjectileAccess {
    @Accessor("hasBeenShot")
    boolean goety$hasBeenShot();

    @Accessor("hasBeenShot")
    void goety$setHasBeenShot(boolean shot);

    @Accessor("leftOwnerChecked")
    void goety$setLeftOwnerChecked(boolean checked);
}
