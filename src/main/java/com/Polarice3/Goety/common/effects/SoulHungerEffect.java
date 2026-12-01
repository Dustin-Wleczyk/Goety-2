package com.Polarice3.Goety.common.effects;

import net.minecraft.resources.Identifier;
import com.Polarice3.Goety.Goety;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class SoulHungerEffect extends GoetyBaseEffect {

    public SoulHungerEffect() {
        super(MobEffectCategory.NEUTRAL, 5064781);
        addAttributeModifier(Attributes.ATTACK_DAMAGE, Identifier.withDefaultNamespace("e6a036bf-903a-4574-926e-61a772170d97"), -4.0D, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.MOVEMENT_SPEED, Identifier.withDefaultNamespace("7ad88b67-392d-4d87-a6a5-08c08c2f86eb"), (double)-0.05F, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        addAttributeModifier(Attributes.ATTACK_SPEED, Identifier.withDefaultNamespace("ac113f1f-ef15-4e4f-9c7d-44be1d0e06a9"), (double)-0.1F, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }

    @Override
    public boolean isCurable() {
        return false;
    }
}
