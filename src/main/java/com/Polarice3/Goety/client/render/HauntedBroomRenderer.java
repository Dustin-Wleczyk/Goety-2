package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.HauntedBroomModel;
import com.Polarice3.Goety.common.entities.vehicle.HauntedBroom;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class HauntedBroomRenderer extends EntityRenderer<HauntedBroom, HauntedBroomRenderer.State> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/haunted_broom.png");
    private final HauntedBroomModel model;

    public HauntedBroomRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new HauntedBroomModel(context.bakeLayer(ModModelLayer.BROOM));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(HauntedBroom entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.yaw = Mth.rotLerp(partialTick, entity.yRotO, entity.getYRot());
        state.hurtTime = entity.getHurtTime() - partialTick;
        state.hasRider = entity.isVehicle();
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        pose.pushPose();
        pose.translate(0.0D, 0.5D, 0.0D);
        pose.rotateDegrees(Axis.YP, -state.yaw);
        if (state.hurtTime > 0.0F) {
            float swing = Mth.sin(state.hurtTime) * state.hurtTime * 0.25F;
            pose.rotateDegrees(Axis.XP, swing);
            pose.rotateDegrees(Axis.ZP, swing);
        }
        pose.scale(-1.0F, -1.0F, 1.0F);
        pose.rotateDegrees(Axis.YP, 180.0F);
        collector.submitModel(this.model, state, pose, TEXTURE, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        pose.popPose();
        super.submit(state, pose, collector, camera);
    }

    public static class State extends EntityRenderState {
        public boolean hasRider;
        float yaw;
        float hurtTime;
    }
}
