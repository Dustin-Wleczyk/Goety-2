package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.BlackBeastModel;
import com.Polarice3.Goety.client.render.model.BlackBeastModel.State;
import com.Polarice3.Goety.common.entities.ally.BlackBeast;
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

public class BlackBeastRenderer<T extends BlackBeast> extends MobRenderer<T, State, BlackBeastModel> {
    private static final String ROOT = "textures/entity/servants/black_wolf/black_beast";
    private static final Identifier TEXTURE = Goety.location(ROOT + ".png");
    private static final Identifier PRINCESS = Goety.location(ROOT + "_princess.png");
    private static final Identifier DEATH_MASK = Goety.location(ROOT + "_death.png");
    private static final RenderType DISSOLVE = RenderTypes.entityCutoutDissolve(TEXTURE, DEATH_MASK);
    private static final RenderType PRINCESS_DISSOLVE = RenderTypes.entityCutoutDissolve(PRINCESS, DEATH_MASK);
    private static final RenderType EYES = RenderTypes.eyes(Goety.location(ROOT + "_eyes.png"));

    public BlackBeastRenderer(EntityRendererProvider.Context context) {
        super(context, new BlackBeastModel(context.bakeLayer(ModModelLayer.BLACK_BEAST)), 0.0F);
        this.addLayer(new RenderLayer<State, BlackBeastModel>(this) {
            @Override
            public void submit(PoseStack pose, SubmitNodeCollector nodes, int light, State state, float yRot, float xRot) {
                if (!state.dying) {
                    nodes.order(1).submitModel(getParentModel(), state, pose, EYES, LightCoordsUtil.FULL_SKY,
                            OverlayTexture.NO_OVERLAY, state.outlineColor);
                }
            }
        });
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(T entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.summoning = entity.isSummoning();
        state.attacking = entity.isMeleeAttacking();
        state.dying = entity.isDeadOrDying();
        state.moving = entity.canAnimateMove();
        state.inWater = entity.isInWater();
        state.leftSwiped = entity.leftSwiped;
        state.pretty = entity.isPretty();
        state.headRoll = entity.getHeadRollAngle(partialTick);
        state.idle.copyFrom(entity.idleAnimationState);
        state.attack.copyFrom(entity.attackAnimationState);
        state.roar.copyFrom(entity.roarAnimationState);
        state.sit.copyFrom(entity.sitAnimationState);
        state.toSit.copyFrom(entity.toSitAnimationState);
        state.toStand.copyFrom(entity.toStandAnimationState);
        state.death.copyFrom(entity.deathAnimationState);
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return state.pretty ? PRINCESS : TEXTURE;
    }

    @Override
    protected RenderType getRenderType(State state, boolean bodyVisible, boolean translucent, boolean glowing) {
        return state.deathTime > 0.0F ? (state.pretty ? PRINCESS_DISSOLVE : DISSOLVE)
                : super.getRenderType(state, bodyVisible, translucent, glowing);
    }

    @Override
    protected int getModelTint(State state) {
        return ARGB.white(1.0F - Mth.clamp(state.deathTime / 40.0F, 0.0F, 1.0F));
    }
}
