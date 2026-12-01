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
import com.Polarice3.Goety.client.render.model.RedstoneCubeModel;
import com.Polarice3.Goety.client.render.model.RedstoneCubeModel.State;
import com.Polarice3.Goety.common.entities.ally.golem.RedstoneCube;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.item.ItemDisplayContext;

public class RedstoneCubeRenderer extends MobRenderer<RedstoneCube, State, RedstoneCubeModel> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/servants/redstone_monstrosity/redstone_cube.png");
    private static final RenderType EYES = RenderTypes.eyes(Goety.location("textures/entity/servants/redstone_monstrosity/redstone_cube_eyes.png"));
    private static final RenderType GLOW = RenderTypes.entityTranslucentEmissive(Goety.location("textures/entity/servants/redstone_monstrosity/redstone_cube_glow.png"));
    private static final RenderType ACTIVE = RenderTypes.entityTranslucentEmissive(Goety.location("textures/entity/servants/redstone_monstrosity/redstone_cube_active.png"));
    private final ItemModelResolver itemResolver;

    public RedstoneCubeRenderer(EntityRendererProvider.Context context) {
        super(context, new RedstoneCubeModel(context.bakeLayer(ModModelLayer.REDSTONE_CUBE)), 0.5F);
        this.itemResolver = context.getItemModelResolver();
        this.addLayer(new RenderLayer<State, RedstoneCubeModel>(this) {
            @Override
            public void submit(PoseStack pose, SubmitNodeCollector nodes, int light, State state, float yRot, float xRot) {
                nodes.order(1).submitModel(getParentModel(), state, pose, EYES, LightCoordsUtil.FULL_SKY,
                        OverlayTexture.NO_OVERLAY, state.outlineColor);
                if (!state.isInvisible) {
                    float alpha = state.bigGlow > 0.0F ? state.bigGlow : state.minorGlow;
                    if (alpha > 0.0F) {
                        nodes.order(2).submitModel(getParentModel(), state, pose, state.bigGlow > 0.0F ? GLOW : ACTIVE, light,
                                LivingEntityRenderer.getOverlayCoords(state, 0.0F), ARGB.white(alpha), null, state.outlineColor);
                    }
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
    public void extractRenderState(RedstoneCube entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.moving = entity.canAnimateMove();
        state.idle.copyFrom(entity.idleAnimationState);
        state.attack.copyFrom(entity.attackAnimationState);
        state.bigGlow = entity.isDeadOrDying() ? 0.0F : entity.bigGlow;
        state.minorGlow = entity.isDeadOrDying() ? 0.0F : entity.minorGlow;
        state.itemYaw = 3 * (entity.level().getGameTime() % 360 + partialTick);
        this.itemResolver.updateForTopItem(state.item, entity.getMainHandItem(), ItemDisplayContext.GROUND, entity.level(), null, 0);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector nodes, CameraRenderState camera) {
        if (!state.item.isEmpty()) {
            pose.pushPose();
            pose.translate(0.0F, 1.1F, 0.0F);
            pose.rotateDegrees(Axis.YP, state.itemYaw);
            state.item.submit(pose, nodes, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
            pose.popPose();
        }
        super.submit(state, pose, nodes, camera);
    }
}
