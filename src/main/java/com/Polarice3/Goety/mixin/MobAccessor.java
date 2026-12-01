package com.Polarice3.Goety.mixin;

import org.spongepowered.asm.mixin.gen.Invoker;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import javax.annotation.Nullable;

@Mixin(Mob.class)
public interface MobAccessor {

    @Invoker("isSunBurnTick")
    boolean goety$isSunBurnTick();

    @Accessor(value = "spawnType", remap = false)
    void setSpawnType(@Nullable EntitySpawnReason spawnType);
}
