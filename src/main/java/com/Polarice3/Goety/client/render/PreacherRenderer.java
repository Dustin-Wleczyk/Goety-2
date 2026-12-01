package com.Polarice3.Goety.client.render;

import net.minecraft.world.entity.AnimationState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.PreacherModel;
import com.Polarice3.Goety.common.entities.hostile.illagers.Preacher;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class PreacherRenderer extends MobRenderer<Preacher, PreacherRenderer.State, PreacherModel> {
    protected static final Identifier TEXTURE = Goety.location("textures/entity/illagers/preacher.png");

    public PreacherRenderer(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new PreacherModel(renderManagerIn.bakeLayer(ModModelLayer.PREACHER)), 0.5F);
    }

    protected void scale(State state, PoseStack matrixStackIn) {
        matrixStackIn.scale(0.9375F, 0.9375F, 0.9375F);
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return TEXTURE;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(Preacher entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.deadOrDying = entity.isDeadOrDying();
        state.riding = entity.isPassenger();
        state.idleAnimation.copyFrom(entity.idleAnimationState);
        state.walkAnimation.copyFrom(entity.walkAnimationState);
        state.healAnimation.copyFrom(entity.healAnimationState);
    }

    public static class State extends LivingEntityRenderState {
        public boolean deadOrDying;
        public boolean riding;
        public final AnimationState idleAnimation = new AnimationState();
        public final AnimationState walkAnimation = new AnimationState();
        public final AnimationState healAnimation = new AnimationState();
    }
}
