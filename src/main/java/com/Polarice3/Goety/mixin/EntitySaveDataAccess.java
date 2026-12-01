package com.Polarice3.Goety.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Entity.class)
public interface EntitySaveDataAccess {
    @Invoker("readAdditionalSaveData")
    void goety$readAdditionalSaveData(ValueInput input);

    @Invoker("addAdditionalSaveData")
    void goety$addAdditionalSaveData(ValueOutput output);
}
