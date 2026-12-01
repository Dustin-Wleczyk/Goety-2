package com.Polarice3.Goety.client.render;

import net.minecraft.world.phys.AABB;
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
import com.Polarice3.Goety.client.render.model.GraveMonstrosityModel;
import com.Polarice3.Goety.client.render.model.GraveMonstrosityModel.State;
import com.Polarice3.Goety.common.entities.ally.undead.GraveMonstrosity;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector4f;

public class GraveMonstrosityRenderer<T extends GraveMonstrosity> extends MobRenderer<T, State, GraveMonstrosityModel> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/servants/grave_monstrosity/grave_monstrosity.png");
    private static final RenderType EYES = RenderTypes.eyes(Goety.location("textures/entity/servants/grave_monstrosity/grave_monstrosity_eyes.png"));
    private static final RenderType CONTAINED = RenderTypes.eyes(Goety.location("textures/entity/servants/grave_monstrosity/grave_monstrosity_contained.png"));
    private static final RenderType GLOW = RenderTypes.entityTranslucentEmissive(Goety.location("textures/entity/servants/grave_monstrosity/grave_monstrosity_glow.png"));
    private final GraveMonstrosityModel handModel;

    public GraveMonstrosityRenderer(EntityRendererProvider.Context context) {
        super(context, new GraveMonstrosityModel(context.bakeLayer(ModModelLayer.GRAVE_MONSTROSITY)), 2.0F);
        this.handModel = new GraveMonstrosityModel(context.bakeLayer(ModModelLayer.GRAVE_MONSTROSITY));
        this.addLayer(new RenderLayer<State, GraveMonstrosityModel>(this) {
            @Override
            public void submit(PoseStack pose, SubmitNodeCollector nodes, int light, State state, float yRot, float xRot) {
                nodes.order(1).submitModel(getParentModel(), state, pose, EYES, LightCoordsUtil.FULL_SKY,
                        OverlayTexture.NO_OVERLAY, state.outlineColor);
                if (state.fire != null) {
                    nodes.order(2).submitModel(getParentModel(), state, pose, getParentModel().renderType(state.fire), LightCoordsUtil.FULL_SKY,
                            OverlayTexture.NO_OVERLAY, ARGB.white(0.15F), null, state.outlineColor);
                    nodes.order(3).submitModel(getParentModel(), state, pose, ModRenderType.wraith(state.fire), LightCoordsUtil.FULL_SKY,
                            OverlayTexture.NO_OVERLAY, state.outlineColor);
                }
                if (state.hasInventory) {
                    nodes.order(4).submitModel(getParentModel(), state, pose, CONTAINED, LightCoordsUtil.FULL_SKY,
                            OverlayTexture.NO_OVERLAY, state.outlineColor);
                }
                if (!state.isInvisible && state.glow > 0.0F) {
                    nodes.order(5).submitModel(getParentModel(), state, pose, GLOW, light,
                            LivingEntityRenderer.getOverlayCoords(state, 0.0F), ARGB.white(state.glow), null, state.outlineColor);
                }
            }
        });
    }

    @Override
    protected AABB getBoundingBoxForCulling(T entity, float partialTick) {
        AABB box = super.getBoundingBoxForCulling(entity, partialTick);
        return entity.chargeAura.isVisible() ? box.inflate(entity.chargeAura.settings.depth() + 1.0D) : box;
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
        state.looking = entity.isCurrentAnimation(GraveMonstrosity.IDLE);
        state.moving = entity.canAnimateMove();
        state.hasInventory = entity.hasInventory;
        state.glow = state.dying ? 0.0F : entity.getGlow;
        state.fire = state.isInvisible || state.dying ? null
                : Goety.location("textures/entity/servants/grave_monstrosity/fire/" + entity.level().getGameTime() % 7 + ".png");
        state.aura = ChargeAuraRenderer.capture(entity, entity.chargeAura, partialTick);
        state.scale.start(entity.tickCount);
        state.activate.copyFrom(entity.activateAnimationState);
        state.idle.copyFrom(entity.idleAnimationState);
        state.summon.copyFrom(entity.summonAnimationState);
        state.attackCombo.copyFrom(entity.attackComboAnimationState);
        state.attackComboEnd.copyFrom(entity.attackComboEndAnimationState);
        state.attackSwipe.copyFrom(entity.attackSwipeAnimationState);
        state.charge.copyFrom(entity.chargeAnimationState);
        state.chargeLoop.copyFrom(entity.chargeLoopAnimationState);
        state.chargePunch.copyFrom(entity.chargePunchAnimationState);
        state.chargeEnd.copyFrom(entity.chargeEndAnimationState);
        state.projectile.copyFrom(entity.projectileAnimationState);
        state.call.copyFrom(entity.callAnimationState);
        state.toSit.copyFrom(entity.toSitAnimationState);
        state.toStand.copyFrom(entity.toStandAnimationState);
        state.sit.copyFrom(entity.sitAnimationState);
        state.staggered.copyFrom(entity.staggeredAnimationState);
        state.death.copyFrom(entity.deathAnimationState);
        this.handModel.setupAnim(state);
        PoseStack handPose = new PoseStack();
        handPose.rotateDegrees(Axis.YP, 180.0F - state.bodyRot);
        handPose.scale(-1.0F, -1.0F, 1.0F);
        handPose.translate(0.0F, -1.501F, 0.0F);
        this.handModel.translateToRightHand(handPose);
        Vector4f hand = handPose.last().pose().transform(new Vector4f(0.0F, 0.0F, 0.0F, 1.0F));
        entity.setRightHandPos(new Vec3(state.x + hand.x(), state.y + hand.y(), state.z + hand.z()));
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector nodes, CameraRenderState camera) {
        super.submit(state, pose, nodes, camera);
        ChargeAuraRenderer.submit(state.aura, pose, nodes);
    }
}
