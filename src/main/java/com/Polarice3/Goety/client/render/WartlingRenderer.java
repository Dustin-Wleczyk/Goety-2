package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.entities.neutral.Wartling;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.monster.spider.SpiderModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class WartlingRenderer<T extends Wartling> extends MobRenderer<T, WartlingRenderer.State, SpiderModel> {
    protected static final Identifier TEXTURE = Goety.location("textures/entity/cultist/wartling.png");
    protected static final Identifier TEXTURE_MEGA = Goety.location("textures/entity/cultist/wartling_mega.png");

    public WartlingRenderer(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new SpiderModel(renderManagerIn.bakeLayer(ModelLayers.SPIDER)), 0.8F * 0.4F);
    }

    @Override
    protected void scale(State state, PoseStack pose) {
        float scale = state.mega ? 0.8F : 0.4F;
        pose.scale(scale, scale, scale);
    }

    @Override
    protected float getFlipDegrees() {
        return 180.0F;
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return state.mega ? TEXTURE_MEGA : TEXTURE;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(T wartling, State state, float partialTick) {
        super.extractRenderState(wartling, state, partialTick);
        state.mega = wartling.isMega();
    }

    public static class State extends LivingEntityRenderState {
        private boolean mega;
    }
}
