package com.Polarice3.Goety.mixin;

import com.Polarice3.Goety.client.render.GoetyEntityRenderData;
import com.Polarice3.Goety.common.blocks.entities.PlinthHooks;
import com.Polarice3.Goety.utils.MiscCapHelper;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {
    @ModifyVariable(
            method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V",
            at = @At("HEAD"), argsOnly = true
    )
    private float goety$freezeStatue(float partialTicks, LivingEntity entity, LivingEntityRenderState state, float originalPartialTicks) {
        return PlinthHooks.isFrozen(entity) ? 0.0F : partialTicks;
    }

    @Inject(
            method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V",
            at = @At("TAIL")
    )
    private void goety$captureRenderData(LivingEntity entity, LivingEntityRenderState state, float partialTicks, CallbackInfo callback) {
        state.setRenderData(GoetyEntityRenderData.SHAKING, MiscCapHelper.getShakeTime(entity) > 0 ? Boolean.TRUE : null);
        if (state instanceof AvatarRenderState) {
            state.setRenderData(GoetyEntityRenderData.SPIN_TEXTURE, MiscCapHelper.getCustomSpinTexture(entity));
        }
    }

    @Inject(method = "isShaking", at = @At("HEAD"), cancellable = true)
    private void goety$applyShaking(LivingEntityRenderState state, CallbackInfoReturnable<Boolean> callback) {
        if (Boolean.TRUE.equals(state.getRenderData(GoetyEntityRenderData.SHAKING))) {
            callback.setReturnValue(true);
        }
    }
}
