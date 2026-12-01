package com.Polarice3.Goety.mixin;

import com.Polarice3.Goety.utils.EffectsUtil;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.consume_effects.ClearAllStatusEffectsConsumeEffect;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClearAllStatusEffectsConsumeEffect.class)
abstract class MilkCureMixin {
    @Inject(method = "apply", at = @At("HEAD"), cancellable = true)
    private void goety$keepUncurableEffects(Level level, ItemStack stack, LivingEntity user,
                                            CallbackInfoReturnable<Boolean> cir) {
        if (!stack.is(Items.MILK_BUCKET)) {
            return;
        }
        cir.setReturnValue(EffectsUtil.cureWithMilk(user));
    }
}
