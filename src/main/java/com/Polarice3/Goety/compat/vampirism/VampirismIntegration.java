package com.Polarice3.Goety.compat.vampirism;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;

import java.util.Optional;

public class VampirismIntegration {

    public static Optional<Holder.Reference<MobEffect>> getSunscreen() {
        return BuiltInRegistries.MOB_EFFECT.get(Identifier.fromNamespaceAndPath("vampirism", "sunscreen"));
    }

    public static boolean hasSunscreen(LivingEntity livingEntity) {
        return getSunscreen().filter(livingEntity::hasEffect).isPresent();
    }
}
