package com.Polarice3.Goety.mixin;

import com.Polarice3.Goety.client.render.LichModeRenderer;
import com.Polarice3.Goety.utils.LichdomHelper;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherMixin {
    @Unique
    private LichModeRenderer goety$lichRenderer;

    @Inject(method = "onResourceManagerReload", at = @At("RETURN"))
    private void goety$loadLichRenderer(ResourceManager resources, CallbackInfo callback, @Local EntityRendererProvider.Context context) {
        this.goety$lichRenderer = new LichModeRenderer(context);
    }

    @Inject(method = "getRenderer(Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/client/renderer/entity/EntityRenderer;", at = @At("HEAD"), cancellable = true)
    private void goety$selectLichRenderer(Entity entity, CallbackInfoReturnable<EntityRenderer<?, ?>> callback) {
        if (this.goety$lichRenderer != null && entity instanceof AbstractClientPlayer player && LichdomHelper.isInLichMode(player)) {
            callback.setReturnValue(this.goety$lichRenderer);
        }
    }

    @Inject(method = "getRenderer(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)Lnet/minecraft/client/renderer/entity/player/AvatarRenderer;", at = @At("HEAD"), cancellable = true)
    private void goety$selectLichRenderState(AvatarRenderState state, CallbackInfoReturnable<AvatarRenderer<?>> callback) {
        if (this.goety$lichRenderer != null && state instanceof LichModeRenderer.State) {
            callback.setReturnValue(this.goety$lichRenderer);
        }
    }
}
