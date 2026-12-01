package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.GulfTentacleModel;
import com.Polarice3.Goety.common.entities.neutral.GulfTentacle;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.AnimationState;

public class GulfTentacleRenderer extends MobRenderer<GulfTentacle, GulfTentacleRenderer.State, GulfTentacleModel> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/projectiles/gulf_tentacle.png");

    public GulfTentacleRenderer(EntityRendererProvider.Context context) {
        super(context, new GulfTentacleModel(context.bakeLayer(ModModelLayer.GULF_TENTACLE)), 0.0F);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(GulfTentacle entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.spawnAnimation.copyFrom(entity.spawnAnimationState);
        state.range = entity.getRange();
        state.isVisible = entity.life > 1;
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.isVisible) {
            super.submit(state, pose, collector, camera);
        }
    }

    @Override
    protected void scale(State state, PoseStack pose) {
        pose.scale(1.0F, 1.0F, state.range / 4.0F);
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return TEXTURE;
    }

    public static class State extends LivingEntityRenderState {
        public final AnimationState spawnAnimation = new AnimationState();
        float range;
        boolean isVisible;
    }
}
