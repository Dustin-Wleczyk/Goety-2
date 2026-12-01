package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.visual.TrailRenderer;
import com.Polarice3.Goety.utils.ColorUtil;
import com.Polarice3.Goety.utils.TrailEffect;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.phys.Vec3;
import com.Polarice3.Goety.client.render.model.VoidShockBombModel;
import com.Polarice3.Goety.common.entities.projectiles.VoidShockBomb;
import com.mojang.math.Axis;
import net.minecraft.ChatFormatting;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

public class VoidShockBombRenderer extends EntityRenderer<VoidShockBomb, VoidShockBombRenderer.State> {
    private static final RenderType INNER = RenderTypes.eyes(Goety.location("textures/entity/projectiles/void_shock_bomb_inner.png"));
    private static final RenderType OUTER = RenderTypes.eyes(Goety.location("textures/entity/projectiles/void_shock_bomb_outer.png"));
    private static final RenderType TRAIL = RenderTypes.entityTranslucent(Goety.location("textures/entity/projectiles/trail.png"));
    private static final ColorUtil TRAIL_COLOR = new ColorUtil(ChatFormatting.DARK_PURPLE);
    private final VoidShockBombModel model;
    private final RandomSource random = RandomSource.create();

    public VoidShockBombRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new VoidShockBombModel(context.bakeLayer(ModModelLayer.VOID_SHOCK_BOMB));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(VoidShockBomb entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.yaw = Mth.rotLerp(partialTick, entity.yRotO, entity.getYRot());
        Vec3 previousVelocity = new Vec3(entity.prevDeltaMovementX, entity.prevDeltaMovementY, entity.prevDeltaMovementZ);
        state.velocity = previousVelocity.lerp(entity.getDeltaMovement(), partialTick);
        state.growing = entity.growTick > 0;
        state.size = entity.size;
        state.alpha = entity.alpha;
        state.trail = null;
        if (!state.growing) {
            Vec3 center = new Vec3(state.x, state.y + entity.getBbHeight() * 0.5F, state.z);
            state.trail = TrailRenderer.capture(entity.trail, center, partialTick);
            state.red = (TRAIL_COLOR.red() + this.random.nextFloat() * 0.04F) * 1.2F;
            state.green = (TRAIL_COLOR.green() + this.random.nextFloat() * 0.04F) * 1.2F;
            state.blue = (TRAIL_COLOR.blue() + this.random.nextFloat() * 0.04F) * 1.2F;
        }
    }

    @Override
    protected int getBlockLightLevel(VoidShockBomb entity, BlockPos pos) {
        return 15;
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector nodes, CameraRenderState camera) {
        pose.pushPose();
        pose.rotateDegrees(Axis.YP, -state.yaw);
        if (state.growing) {
            pose.translate(0, state.size / 4.0D, 0);
            pose.scale(-state.size, -state.size, state.size);
        }
        int tint = state.growing ? ARGB.colorFromFloat(state.alpha, 1, 1, 1) : -1;
        nodes.submitModel(this.model, state, pose, INNER, state.lightCoords, OverlayTexture.NO_OVERLAY, tint, null, state.outlineColor);
        if (!state.growing) {
            nodes.submitModel(this.model, state, pose, OUTER, state.lightCoords, OverlayTexture.NO_OVERLAY,
                    0x66FFFFFF, null, state.outlineColor);
        }
        pose.popPose();
        if (state.trail != null) {
            pose.pushPose();
            pose.translate(-state.x, -state.y, -state.z);
            TrailRenderer.submit(state.trail, TRAIL, pose, nodes, camera, TrailEffect.TrailOffsetFunction.FACE_CAMERA,
                    false, state.red, state.green, state.blue, 1.0F, LightCoordsUtil.FULL_BRIGHT);
            pose.popPose();
        }
        super.submit(state, pose, nodes, camera);
    }

    public static final class State extends VoidShockBombModel.State {
        private boolean growing;
        private float yaw;
        private float size;
        private float alpha;
        private float red;
        private float green;
        private float blue;
        private TrailRenderer.Snapshot trail;
    }
}
