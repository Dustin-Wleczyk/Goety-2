package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.client.render.layer.WraithBandsLayer;
import com.Polarice3.Goety.client.render.layer.WraithGlowLayer;
import com.Polarice3.Goety.client.render.layer.WraithSecretLayer;
import com.Polarice3.Goety.client.render.model.WraithModel;
import com.Polarice3.Goety.client.render.model.WraithModel.State;
import com.Polarice3.Goety.common.entities.neutral.AbstractWraith;
import com.Polarice3.Goety.config.MobsConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

public abstract class AbstractWraithRenderer<T extends AbstractWraith> extends MobRenderer<T, State, WraithModel> {
    private final Identifier texture;

    protected AbstractWraithRenderer(EntityRendererProvider.Context context, Identifier texture, Identifier glow, boolean servant) {
        super(context, new WraithModel(context.bakeLayer(ModModelLayer.WRAITH)), 0.5F);
        this.texture = texture;
        this.addLayer(new WraithGlowLayer(this, glow));
        if (servant) {
            this.addLayer(new WraithBandsLayer(this, context.getModelSet()));
            this.addLayer(new WraithSecretLayer(this, context.getModelSet()));
        }
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(T entity, State state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.firing = entity.isFiring();
        state.breathing = entity.isBreathing();
        state.postTeleport = entity.isPostTeleporting();
        state.teleporting = entity.isTeleporting();
        state.moving = entity.walkAnimation.isMoving();
        state.lookingAtTarget = entity.getLookControl().isLookingAtTarget();
        state.interested = entity.isInterested();
        state.showBands = MobsConfig.WraithServantTexture.get() && !entity.isHostile();
        state.teleportTime = entity.teleportTime;
        state.partialTeleportTime = entity.teleportTime2;
        state.animationProgress = entity.getAnimationProgress(partialTicks);
        state.attackAnimationState.copyFrom(entity.attackAnimationState);
        state.breathingAnimationState.copyFrom(entity.breathingAnimationState);
        state.postTeleportAnimationState.copyFrom(entity.postTeleportAnimationState);
        state.acidAnimationState.copyFrom(entity.acidAnimationState);
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return this.texture;
    }

    @Override
    protected RenderType getRenderType(State state, boolean bodyVisible, boolean forceTransparent, boolean glowing) {
        return RenderTypes.entityTranslucent(this.getTextureLocation(state));
    }

    @Override
    protected void scale(State state, PoseStack poses) {
        if (state.animationProgress > 0.9F) {
            float width = (1.0F - state.animationProgress) / 0.1F;
            poses.scale(width, 1.0F, width);
        }
    }
}
