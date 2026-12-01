package com.Polarice3.Goety.common.items;

import com.Polarice3.Goety.common.effects.GoetyEffects;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;

import java.util.List;

public class ModFoods {
    public static final FoodProperties POISONOUS_HERB = new FoodProperties.Builder()
            .nutrition(1)
            .saturationModifier(0.1F)
            .build();

    public static final FoodProperties ALWAYS_EDIBLE = new FoodProperties.Builder().alwaysEdible().build();
    public static final Consumable BOTTLED_CURSE = Consumables.defaultDrink()
            .consumeSeconds(2.0F)
            .sound(SoundEvents.HONEY_DRINK)
            .build();

    public static Consumable henbane() {
        return Consumables.defaultFood()
                .onConsume(new ApplyStatusEffectsConsumeEffect(List.of(
                        new MobEffectInstance(MobEffects.POISON, 900),
                        new MobEffectInstance(GoetyEffects.SUN_ALLERGY, 900),
                        new MobEffectInstance(MobEffects.NAUSEA, 300),
                        new MobEffectInstance(MobEffects.SLOWNESS, 300))))
                .build();
    }

    public static Consumable nightshade() {
        return Consumables.defaultFood()
                .onConsume(new ApplyStatusEffectsConsumeEffect(List.of(
                        new MobEffectInstance(MobEffects.POISON, 1200, 1),
                        new MobEffectInstance(GoetyEffects.TRIPPING, 1200),
                        new MobEffectInstance(GoetyEffects.FLAMMABLE, 1200),
                        new MobEffectInstance(MobEffects.NAUSEA, 300, 2))))
                .build();
    }
}
