package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import com.Polarice3.Goety.client.render.model.GraveGolemModel;
import com.Polarice3.Goety.client.render.model.GraveGolemModel.State;
import com.Polarice3.Goety.common.entities.ally.undead.GraveGolem;

public class GraveGolemRenderer<T extends GraveGolem> extends MobRenderer<T, State, GraveGolemModel> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/servants/grave_golem/grave_golem.png");
    private static final RenderType EYES = RenderTypes.eyes(Goety.location("textures/entity/servants/grave_golem/grave_golem_eyes.png"));
    private static final RenderType CONTAINED = RenderTypes.eyes(Goety.location("textures/entity/servants/grave_golem/grave_golem_contained.png"));
    private static final RenderType GLOW = RenderTypes.entityTranslucentEmissive(Goety.location("textures/entity/servants/grave_golem/grave_golem_glow.png"));

    public GraveGolemRenderer(EntityRendererProvider.Context context) {
        super(context, new GraveGolemModel(context.bakeLayer(ModModelLayer.GRAVE_GOLEM)), 1.5F);
        this.addLayer(new RenderLayer<State, GraveGolemModel>(this) {
            @Override
            public void submit(PoseStack pose, SubmitNodeCollector nodes, int light, State state, float yRot, float xRot) {
                if (!state.isInvisible && state.deathTime < 26.0F) {
                    nodes.order(1).submitModel(getParentModel(), state, pose, EYES, LightCoordsUtil.FULL_SKY,
                            OverlayTexture.NO_OVERLAY, state.outlineColor);
                }
                if (state.hasInventory) {
                    nodes.order(2).submitModel(getParentModel(), state, pose, CONTAINED, LightCoordsUtil.FULL_SKY,
                            OverlayTexture.NO_OVERLAY, state.outlineColor);
                }
                if (!state.isInvisible && state.glow > 0.0F) {
                    nodes.order(3).submitModel(getParentModel(), state, pose, GLOW, light,
                            LivingEntityRenderer.getOverlayCoords(state, 0.0F), ARGB.white(state.glow), null, state.outlineColor);
                }
            }
        });
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return TEXTURE;
    }

    @Override
    public void extractRenderState(T entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.dying = entity.isDeadOrDying();
        state.moving = entity.canAnimateMove();
        state.hasInventory = entity.hasInventory;
        state.glow = state.dying ? 0.0F : entity.getGlow;
        state.activate.copyFrom(entity.activateAnimationState);
        state.idle.copyFrom(entity.idleAnimationState);
        state.attack.copyFrom(entity.attackAnimationState);
        state.summon.copyFrom(entity.summonAnimationState);
        state.sit.copyFrom(entity.sitAnimationState);
        state.toSit.copyFrom(entity.toSitAnimationState);
        state.toStand.copyFrom(entity.toStandAnimationState);
        state.shoot.copyFrom(entity.shootAnimationState);
        state.death.copyFrom(entity.deathAnimationState);
    }
}
