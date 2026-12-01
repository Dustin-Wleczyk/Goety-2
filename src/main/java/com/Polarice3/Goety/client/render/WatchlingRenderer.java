package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.WatchlingModel;
import com.Polarice3.Goety.client.render.model.WatchlingModel.State;
import com.Polarice3.Goety.common.entities.neutral.ender.AbstractWatchling;
import com.Polarice3.Goety.config.MobsConfig;
import com.Polarice3.Goety.client.render.layer.VisibleEmissiveLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class WatchlingRenderer<T extends AbstractWatchling> extends MobRenderer<T, State, WatchlingModel> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/enderling/watchling.png");
    private static final Identifier SERVANT_TEXTURE = Goety.location("textures/entity/enderling/servants/watchling.png");
    private static final RenderType EYES = ModRenderType.eyes(Goety.location("textures/entity/enderling/watchling_glow.png"));
    private static final RenderType SERVANT_EYES = ModRenderType.eyes(Goety.location("textures/entity/enderling/servants/watchling_glow.png"));

    public WatchlingRenderer(EntityRendererProvider.Context context) {
        super(context, new WatchlingModel(context.bakeLayer(ModModelLayer.WATCHLING)), 0.5F);
        this.addLayer(new VisibleEmissiveLayer<>(this, state -> state.servant ? SERVANT_EYES : EYES));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(T entity, State state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.dead = entity.isDeadOrDying();
        state.walking = entity.getCurrentAnimation() != entity.getAnimationState("teleport_in");
        state.servant = !entity.isHostile() && MobsConfig.WatchlingServantTexture.get();
        state.blinkAnimationState.copyFrom(entity.blinkAnimationState);
        state.idleAnimationState.copyFrom(entity.idleAnimationState);
        state.attackAnimationState.copyFrom(entity.attackAnimationState);
        state.smashAnimationState.copyFrom(entity.smashAnimationState);
        state.teleportOutAnimationState.copyFrom(entity.teleportOutAnimationState);
        state.teleportInAnimationState.copyFrom(entity.teleportInAnimationState);
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return state.servant ? SERVANT_TEXTURE : TEXTURE;
    }

}
