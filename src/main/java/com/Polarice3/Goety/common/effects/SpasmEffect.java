package com.Polarice3.Goety.common.effects;

import com.Polarice3.Goety.utils.MobUtil;
import com.Polarice3.Goety.utils.ModDamageSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

public class SpasmEffect extends GoetyBaseEffect{
    public SpasmEffect() {
        super(MobEffectCategory.HARMFUL, 0xfffcb8);
    }

    public boolean applyEffectTick(ServerLevel effectLevel, LivingEntity living, int amplify) {
        if (living.getHealth() > 1.0F) {
            if (living.hurtOrSimulate(ModDamageSource.getDamageSource(living.level(), ModDamageSource.SHOCK), 1.0F)) {
                double x = living.level().getRandom().nextDouble() * Mth.nextInt(living.level().getRandom(), -1, 1);
                double z = living.level().getRandom().nextDouble() * Mth.nextInt(living.level().getRandom(), -1, 1);
                MobUtil.push(living, x, living.level().getRandom().nextDouble() / 2.0D, z);
            }
        }
        return true;
    }

    public boolean shouldApplyEffectTickThisTick(int tick, int amplify) {
        int j = 40 >> amplify;
        if (j > 0) {
            return tick % j == 0;
        } else {
            return true;
        }
    }
}
