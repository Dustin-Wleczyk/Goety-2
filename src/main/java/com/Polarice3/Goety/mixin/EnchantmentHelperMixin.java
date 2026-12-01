package com.Polarice3.Goety.mixin;

import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.common.enchantments.ModEnchantments;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.stream.Stream;

@Mixin(EnchantmentHelper.class)
public class EnchantmentHelperMixin {

    @Inject(method = "getEnchantmentLevel(Lnet/minecraft/core/Holder;Lnet/minecraft/world/entity/LivingEntity;)I", at = @At("RETURN"), cancellable = true)
    private static void goety$virtualEnchantFromEffect(Holder<Enchantment> enchantment, LivingEntity entity, CallbackInfoReturnable<Integer> cir) {
        int original = cir.getReturnValueI();
        int effectLevel = 0;

        if (enchantment.is(Enchantments.SMITE) && entity.hasEffect(GoetyEffects.SMITING)) {
            MobEffectInstance inst = entity.getEffect(GoetyEffects.SMITING);
            if (inst != null) {
                effectLevel = inst.getAmplifier() + 1;
            }
        } else if (enchantment.is(Enchantments.BANE_OF_ARTHROPODS) && entity.hasEffect(GoetyEffects.INSECT_BANE)) {
            MobEffectInstance inst = entity.getEffect(GoetyEffects.INSECT_BANE);
            if (inst != null) {
                effectLevel = inst.getAmplifier() + 1;
            }
        }

        if (effectLevel > 0) {
            cir.setReturnValue(Math.max(original, effectLevel));
        }
    }

    @Inject(method = "getAvailableEnchantmentResults", at = @At("RETURN"))
    private static void goety$filterBookOptions(int level, ItemStack stack, Stream<Holder<Enchantment>> options,
                                               CallbackInfoReturnable<List<EnchantmentInstance>> cir) {
        if (stack.is(Items.BOOK)) {
            cir.getReturnValue().removeIf(option -> option.enchantment().is(ModEnchantments.NO_RANDOM_BOOKS));
        }
    }
}
