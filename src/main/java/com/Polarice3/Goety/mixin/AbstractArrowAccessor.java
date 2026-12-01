package com.Polarice3.Goety.mixin;

import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.List;

@Mixin(AbstractArrow.class)
public interface AbstractArrowAccessor {
    @Accessor("baseDamage")
    double goety$getBaseDamage();

    @Accessor("piercingIgnoreEntityIds")
    IntOpenHashSet goety$getPiercingIgnoreEntityIds();

    @Accessor("piercingIgnoreEntityIds")
    void goety$setPiercingIgnoreEntityIds(IntOpenHashSet entities);

    @Accessor("piercedAndKilledEntities")
    List<Entity> goety$getPiercedAndKilledEntities();

    @Accessor("piercedAndKilledEntities")
    void goety$setPiercedAndKilledEntities(List<Entity> entities);

    @Accessor("firedFromWeapon")
    void goety$setFiredFromWeapon(ItemStack weapon);

    @Invoker("setPierceLevel")
    void goety$setPierceLevel(byte level);
}
