package com.Polarice3.Goety.common.effects;

import net.minecraft.world.effect.MobEffectCategory;

public class BrewMobEffect extends GoetyBaseEffect {
    public boolean curable;

    public BrewMobEffect(MobEffectCategory p_19451_, int p_19452_, boolean curable) {
        super(p_19451_, p_19452_);
        this.curable = curable;
    }

    public BrewMobEffect(MobEffectCategory p_19451_, int p_19452_) {
        this(p_19451_, p_19452_, true);
    }

    @Override
    public boolean isCurable() {
        return this.curable;
    }
}
