package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.FlameConstructModel;
import com.Polarice3.Goety.client.render.model.FlameConstructModel.State;
import com.Polarice3.Goety.common.entities.ally.golem.FlameConstruct;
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
import net.minecraft.world.entity.AnimationState;

public class FlameConstructRenderer<T extends FlameConstruct> extends MobRenderer<T, State, FlameConstructModel> {
    private static final String ROOT = "textures/entity/servants/flame_construct/";
    private static final Identifier TEXTURE = Goety.location(ROOT + "flame_construct.png");
    private static final RenderType GLOW = RenderTypes.entityTranslucentEmissive(Goety.location(ROOT + "flame_construct_glow.png"));
    private static final RenderType EYES = RenderTypes.eyes(Goety.location(ROOT + "flame_construct_eyes.png"));

    public FlameConstructRenderer(EntityRendererProvider.Context context) {
        super(context, new FlameConstructModel(context.bakeLayer(ModModelLayer.FLAME_CONSTRUCT)), 0.25F);
        this.addLayer(new RenderLayer<State, FlameConstructModel>(this) {
            @Override
            public void submit(PoseStack pose, SubmitNodeCollector nodes, int light, State state, float yRot, float xRot) {
                if (state.isInvisible) {
                    return;
                }
                nodes.order(1).submitModel(getParentModel(), state, pose, EYES, LightCoordsUtil.FULL_SKY,
                        OverlayTexture.NO_OVERLAY, state.outlineColor);
                if (state.fire != null) {
                    nodes.order(2).submitModel(getParentModel(), state, pose, getParentModel().renderType(state.fire), LightCoordsUtil.FULL_SKY,
                            OverlayTexture.NO_OVERLAY, ARGB.white(0.5F), null, state.outlineColor);
                    nodes.order(3).submitModel(getParentModel(), state, pose, ModRenderType.fire(state.fire), LightCoordsUtil.FULL_SKY,
                            OverlayTexture.NO_OVERLAY, state.outlineColor);
                }
                if (state.glow > 0.0F) {
                    nodes.order(4).submitModel(getParentModel(), state, pose, GLOW, light,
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
        boolean dead = entity.isDeadOrDying();
        state.fire = dead ? null : Goety.location(ROOT + "fire/" + entity.level().getGameTime() % 31 + ".png");
        state.glow = dead ? 0.0F : entity.getGlow;
        state.hunkered = entity.isHunkered();
        state.blasting = entity.isCurrentAnimation(FlameConstruct.BLAST);
        state.scaleAnimation.start(entity.tickCount);
        if (entity.getAllAnimations().stream().noneMatch(AnimationState::isStarted) && !entity.walkAnimation.isMoving()) {
            state.fallback.start(0);
        } else {
            state.fallback.stop();
        }
        state.idle.copyFrom(entity.idleAnimationState);
        state.breath.copyFrom(entity.breathAnimationState);
        state.blast.copyFrom(entity.blastAnimationState);
        state.hunkerDown.copyFrom(entity.hunkerDownAnimationState);
        state.bored.copyFrom(entity.boredAnimationState);
        state.peek.copyFrom(entity.peekAnimationState);
        state.standUp.copyFrom(entity.standUpAnimationState);
    }
}
