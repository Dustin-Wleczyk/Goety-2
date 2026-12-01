package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.ViciousToothModel;
import com.Polarice3.Goety.common.entities.projectiles.ViciousTooth;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

public class ViciousToothRenderer extends EntityRenderer<ViciousTooth, ViciousToothRenderer.State> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/projectiles/vicious_tooth.png");
    private final ViciousToothModel model;

    public ViciousToothRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new ViciousToothModel(context.bakeLayer(ModModelLayer.VICIOUS_TOOTH));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(ViciousTooth entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.yaw = entity.getYRot();
        state.scale = entity.isStarting() ? entity.hovering / 20.0F : 1.0F;
        state.spin = entity.isStarting() ? (entity.hovering + partialTick) * 0.5F : 0.0F;
    }

    @Override
    public void submit(State state, PoseStack poses, SubmitNodeCollector collector, CameraRenderState camera) {
        poses.pushPose();
        poses.rotateDegrees(Axis.YP, 90.0F - state.yaw);
        poses.scale(-state.scale, -state.scale, state.scale);
        poses.translate(0.0D, -2.1D, 0.0D);
        collector.submitModel(this.model, state, poses, this.model.renderType(TEXTURE),
                state.lightCoords, OverlayTexture.NO_OVERLAY, 0x26FFFFFF, null, state.outlineColor);
        poses.popPose();
        super.submit(state, poses, collector, camera);
    }

    public static class State extends EntityRenderState {
        float yaw;
        float scale;
        public float spin;
    }
}
