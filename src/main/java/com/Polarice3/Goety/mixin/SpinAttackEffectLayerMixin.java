package com.Polarice3.Goety.mixin;

import com.Polarice3.Goety.client.render.GoetyEntityRenderData;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.SpinAttackEffectLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(SpinAttackEffectLayer.class)
public class SpinAttackEffectLayerMixin {
    @Redirect(
            method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/AvatarRenderState;FF)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/resources/Identifier;III)V")
    )
    private <S> void goety$submitSpinAttack(SubmitNodeCollector queue, Model<? super S> model, S state, PoseStack poses,
                                           Identifier texture, int light, int overlay, int outline) {
        Identifier custom = state instanceof AvatarRenderState avatar ? avatar.getRenderData(GoetyEntityRenderData.SPIN_TEXTURE) : null;
        if (custom == null) {
            queue.submitModel(model, state, poses, texture, light, overlay, outline);
        } else {
            queue.submitModel(model, state, poses, RenderTypes.entityCutout(custom), light, overlay, outline);
        }
    }
}
