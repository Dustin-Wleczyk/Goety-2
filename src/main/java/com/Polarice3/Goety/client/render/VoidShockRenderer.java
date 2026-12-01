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
import com.Polarice3.Goety.client.render.model.VoidShockModel;
import com.Polarice3.Goety.common.entities.projectiles.VoidShock;
import net.minecraft.ChatFormatting;
import net.minecraft.util.RandomSource;

public class VoidShockRenderer extends EntityRenderer<VoidShock, VoidShockRenderer.State> {
    private static final RenderType INNER = RenderTypes.eyes(Goety.location("textures/entity/projectiles/void_shock_inner.png"));
    private static final RenderType OUTER = RenderTypes.eyes(Goety.location("textures/entity/projectiles/void_shock_outer.png"));
    private static final RenderType TRAIL = RenderTypes.entityCutout(Goety.location("textures/entity/projectiles/solid_trail.png"));
    private static final ColorUtil TRAIL_COLOR = new ColorUtil(ChatFormatting.DARK_PURPLE);
    private final RandomSource random = RandomSource.create();
    private final VoidShockModel model;

    public VoidShockRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new VoidShockModel(context.bakeLayer(ModModelLayer.VOID_SHOCK));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(VoidShock entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.extractRotation(entity, partialTick);
        state.hasTarget = entity.hasTarget;
        Vec3 center = new Vec3(state.x, state.y + entity.getBbHeight() * 0.5F, state.z);
        state.trail = entity.hasTrail() ? TrailRenderer.capture(entity.trail, center, partialTick) : null;
        if (state.trail != null) {
            state.red = (TRAIL_COLOR.red() + this.random.nextFloat() * 0.04F) * 1.2F;
            state.green = (TRAIL_COLOR.green() + this.random.nextFloat() * 0.04F) * 1.2F;
            state.blue = (TRAIL_COLOR.blue() + this.random.nextFloat() * 0.04F) * 1.2F;
        }
    }

    @Override
    protected int getBlockLightLevel(VoidShock entity, BlockPos pos) {
        return 15;
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector nodes, CameraRenderState camera) {
        pose.pushPose();
        pose.translate(0.0F, 0.3F, 0.0F);
        nodes.submitModel(this.model, state, pose, INNER, state.lightCoords, OverlayTexture.NO_OVERLAY, -1, null, state.outlineColor);
        nodes.submitModel(this.model, state, pose, OUTER, state.lightCoords, OverlayTexture.NO_OVERLAY,
                0x66FFFFFF, null, state.outlineColor);
        pose.popPose();
        if (state.trail != null) {
            pose.pushPose();
            pose.translate(-state.x, -state.y, -state.z);
            TrailRenderer.submit(state.trail, TRAIL, pose, nodes, camera, TrailEffect.TrailOffsetFunction.FACE_CAMERA,
                    true, state.red, state.green, state.blue, 1.0F, LightCoordsUtil.FULL_BRIGHT);
            pose.popPose();
        }
        super.submit(state, pose, nodes, camera);
    }

    public static final class State extends VoidShockModel.State {
        private TrailRenderer.Snapshot trail;
        private float red;
        private float green;
        private float blue;
    }
}
