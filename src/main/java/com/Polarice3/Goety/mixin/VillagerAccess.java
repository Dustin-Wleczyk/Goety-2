package com.Polarice3.Goety.mixin;

import net.minecraft.world.entity.npc.villager.Villager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Villager.class)
public interface VillagerAccess {
    @Accessor("foodLevel")
    int goety$foodLevel();

    @Accessor("foodLevel")
    void goety$setFoodLevel(int foodLevel);
}
