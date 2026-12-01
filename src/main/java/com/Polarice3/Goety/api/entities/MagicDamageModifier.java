package com.Polarice3.Goety.api.entities;

import net.minecraft.world.damagesource.DamageSource;

/** Adjusts damage after vanilla armor, resistance, and enchantment reductions. */
public interface MagicDamageModifier {
    float adjustMagicDamage(DamageSource source, float damage, boolean applyEffects);
}
