package com.Polarice3.Goety.mixin;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.EntityEffectsRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ScreenEffectRenderer.class)
public abstract class ScreenEffectRendererMixin {
    @Unique
    private static final SpriteId SOUL_BURN = new SpriteId(TextureAtlas.LOCATION_BLOCKS, Goety.location("block/soul_burn"));

    @Shadow @Final private SpriteGetter sprites;

    @Shadow
    private static void submitFire(PoseStack pose, SubmitNodeCollector nodes, TextureAtlasSprite sprite) {
        throw new AssertionError();
    }

    @Inject(method = "submit", at = @At("HEAD"))
    private void goety$submitSoulBurn(float partialTick, SubmitNodeCollector nodes, PlayerRenderState player,
                                      CameraRenderState camera, boolean hideGui, CallbackInfo callback) {
        if (!camera.isFirstPerson || camera.entityRenderState.isSleeping || player.avatarRenderState == null
                || player.avatarRenderState.isSpectator) {
            return;
        }
        EntityEffectsRenderState effects = player.avatarRenderState.getRenderData(EntityEffectsRenderState.KEY);
        if (effects != null && effects.soulBurn()) {
            submitFire(new PoseStack(), nodes, this.sprites.get(SOUL_BURN));
        }
    }
}
