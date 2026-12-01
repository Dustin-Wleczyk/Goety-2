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
import com.Polarice3.Goety.common.entities.projectiles.SoulStar;

public class SoulStarRenderer extends EntityRenderer<SoulStar, SoulStarRenderer.State> {
    private static final RenderType INNER = RenderTypes.eyes(Goety.location("textures/entity/projectiles/soul_star_inner.png"));
    private static final RenderType OUTER = RenderTypes.eyes(Goety.location("textures/entity/projectiles/soul_star_outer.png"));
    private static final RenderType TRAIL = RenderTypes.entityCutout(Goety.location("textures/entity/projectiles/solid_trail.png"));
    private static final RenderType NECRO_OUTER = RenderTypes.eyes(Goety.location("textures/entity/projectiles/soul_star_necro_outer.png"));
    private static final ColorUtil TRAIL_COLOR = new ColorUtil(0x7cf2f5);
    private static final ColorUtil NECRO_COLOR = new ColorUtil(0x9df530);
    private final VoidShockModel model;

    public SoulStarRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new VoidShockModel(context.bakeLayer(ModModelLayer.VOID_SHOCK));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(SoulStar entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.extractRotation(entity, partialTick);
        state.hasTarget = entity.hasTarget;
        Vec3 center = new Vec3(state.x, state.y + entity.getBbHeight() * 0.5F, state.z);
        state.necro = entity.isNecro();
        state.trail = TrailRenderer.capture(entity.trail, center, partialTick);
    }

    @Override
    protected int getBlockLightLevel(SoulStar entity, BlockPos pos) {
        return 15;
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector nodes, CameraRenderState camera) {
        pose.pushPose();
        pose.translate(0.0F, 0.48F, 0.0F);
        pose.scale(1.6F, 1.6F, 1.6F);
        nodes.submitModel(this.model, state, pose, INNER, state.lightCoords, OverlayTexture.NO_OVERLAY, -1, null, state.outlineColor);
        nodes.submitModel(this.model, state, pose, state.necro ? NECRO_OUTER : OUTER, state.lightCoords, OverlayTexture.NO_OVERLAY,
                0x66FFFFFF, null, state.outlineColor);
        pose.popPose();
        ColorUtil color = state.necro ? NECRO_COLOR : TRAIL_COLOR;
        pose.pushPose();
        pose.translate(-state.x, -state.y, -state.z);
        TrailRenderer.submit(state.trail, TRAIL, pose, nodes, camera, TrailEffect.TrailOffsetFunction.FACE_CAMERA,
                true, color.red(), color.green(), color.blue(), 1.0F, LightCoordsUtil.FULL_BRIGHT);
        pose.popPose();
        super.submit(state, pose, nodes, camera);
    }

    public static final class State extends VoidShockModel.State {
        private TrailRenderer.Snapshot trail;
        private boolean necro;
    }
    @Override
    protected net.minecraft.world.phys.AABB getBoundingBoxForCulling(SoulStar entity, float partialTicks) {
        return super.getBoundingBoxForCulling(entity, partialTicks).inflate(3.0D);
    }
}
