package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.EndersentModel;
import com.Polarice3.Goety.client.render.model.EndersentModel.State;
import com.Polarice3.Goety.common.entities.hostile.ender.Endersent;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;

public class EndersentRenderer extends MobRenderer<Endersent, State, EndersentModel> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/enderling/endersent.png");
    private static final Identifier ARMOR = Goety.location("textures/entity/enderling/endersent_glint.png");
    private static final RenderType DISSOLVE = RenderTypes.entityCutoutDissolve(TEXTURE, Goety.location("textures/entity/enderling/endersent_death.png"));
    private static final RenderType GLOW = RenderTypes.eyes(Goety.location("textures/entity/enderling/endersent_glow.png"));
    private static final RenderType EYE = RenderTypes.entityCutoutCull(Goety.location("textures/entity/enderling/endersent_eye.png"));

    public EndersentRenderer(EntityRendererProvider.Context context) {
        super(context, new EndersentModel(context.bakeLayer(ModModelLayer.ENDERSENT)), 0.75F);
        EndersentModel armor = new EndersentModel(context.bakeLayer(ModModelLayer.ENDERSENT), true);
        this.addLayer(new RenderLayer<State, EndersentModel>(this) {
            @Override
            public void submit(PoseStack pose, SubmitNodeCollector nodes, int light, State state, float yRot, float xRot) {
                if (state.isInvisible || state.dying) {
                    return;
                }
                if (state.hasEye) {
                    float u = Mth.cos(state.ageInTicks * 0.02F) * 3.0F % 1.0F;
                    float v = state.ageInTicks * 0.01F % 1.0F;
                    nodes.order(1).submitModel(armor, state, pose, RenderTypes.energySwirl(ARMOR, u, v),
                            light, OverlayTexture.NO_OVERLAY, 0xFF808080, null, state.outlineColor);
                    nodes.order(2).submitModel(getParentModel(), state, pose, EYE, LightCoordsUtil.FULL_SKY,
                            OverlayTexture.NO_OVERLAY, state.outlineColor);
                }
                nodes.order(2).submitModel(getParentModel(), state, pose, GLOW, LightCoordsUtil.FULL_SKY,
                        OverlayTexture.NO_OVERLAY, state.outlineColor);
            }
        });
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(Endersent entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.scaleAnimation.start(entity.tickCount);
        state.idle.copyFrom(entity.idleAnimationState);
        state.attack.copyFrom(entity.attackAnimationState);
        state.swipe.copyFrom(entity.swipeAnimationState);
        state.escape.copyFrom(entity.deadlyEscapeAnimationState);
        state.teleportIn.copyFrom(entity.teleportInAnimationState);
        state.teleportOut.copyFrom(entity.teleportOutAnimationState);
        state.death.copyFrom(entity.deathAnimationState);
        state.deadlyEscape = entity.isDeadlyEscape();
        state.hasEye = entity.hasEye();
        state.dying = entity.isDeadOrDying();
    }

    @Override
    protected RenderType getRenderType(State state, boolean bodyVisible, boolean translucent, boolean glowing) {
        return state.deathTime > 0.0F ? DISSOLVE : super.getRenderType(state, bodyVisible, translucent, glowing);
    }

    @Override
    protected int getModelTint(State state) {
        return ARGB.white(1.0F - Mth.clamp(state.deathTime / 80.0F, 0.0F, 1.0F));
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return TEXTURE;
    }
}
