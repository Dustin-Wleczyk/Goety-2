package com.Polarice3.Goety.client.render;

import net.minecraft.client.renderer.rendertype.RenderTypes;
import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.visual.TrailRenderer;
import com.Polarice3.Goety.common.entities.projectiles.HeavyArrow;
import com.Polarice3.Goety.utils.TrailEffect;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.ArrowRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

public class HeavyArrowRenderer extends ArrowRenderer<HeavyArrow, HeavyArrowRenderer.State> {
    public static final Identifier NORMAL_ARROW_LOCATION = Identifier.parse("textures/entity/projectiles/arrow.png");
    public static final Identifier TIPPED_ARROW_LOCATION = Identifier.parse("textures/entity/projectiles/tipped_arrow.png");
    private static final Identifier TRAIL_TEXTURE = Goety.location("textures/entity/projectiles/solid_trail.png");

    public HeavyArrowRenderer(EntityRendererProvider.Context p_173917_) {
        super(p_173917_);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(HeavyArrow entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.tipped = entity.getColor() > 0;
        state.trail = entity.hasTrail()
                ? TrailRenderer.capture(entity.trail, new Vec3(state.x, state.y, state.z), partialTick) : null;
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector nodes, CameraRenderState camera) {
        if (state.trail != null) {
            pose.pushPose();
            pose.translate(-state.x, -state.y, -state.z);
            TrailRenderer.submit(state.trail, RenderTypes.entityCutout(TRAIL_TEXTURE), pose, nodes, camera,
                    TrailEffect.TrailOffsetFunction.FACE_CAMERA, false, 1.0F, 1.0F, 1.0F, 0.5F, LightCoordsUtil.FULL_BRIGHT);
            pose.popPose();
        }
        super.submit(state, pose, nodes, camera);
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return state.tipped ? TIPPED_ARROW_LOCATION : NORMAL_ARROW_LOCATION;
    }

    public static final class State extends ArrowRenderState {
        private boolean tipped;
        private TrailRenderer.Snapshot trail;
    }
}
