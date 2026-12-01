package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.BeastHeadModel;
import com.Polarice3.Goety.common.entities.neutral.BeastHead;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.AnimationState;

public class BeastHeadRenderer extends MobRenderer<BeastHead, BeastHeadRenderer.State, BeastHeadModel> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/servants/black_wolf/beast_head.png");

    public BeastHeadRenderer(EntityRendererProvider.Context context) {
        super(context, new BeastHeadModel(context.bakeLayer(ModModelLayer.BEAST_HEAD)), 0.0F);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(BeastHead entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.spawnAnimation.copyFrom(entity.spawnAnimationState);
        state.attackAnimation.copyFrom(entity.attackAnimationState);
        state.alpha = entity.alpha;
    }

    @Override
    protected int getModelTint(State state) {
        return ARGB.color(Mth.floor(Mth.clamp(state.alpha, 0.0F, 1.0F) * 255), 255, 255, 255);
    }

    @Override
    protected RenderType getRenderType(State state, boolean visible, boolean transparent, boolean glowing) {
        return RenderTypes.entityTranslucentCull(TEXTURE);
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return TEXTURE;
    }

    public static class State extends LivingEntityRenderState {
        public final AnimationState spawnAnimation = new AnimationState();
        public final AnimationState attackAnimation = new AnimationState();
        float alpha;
    }
}
