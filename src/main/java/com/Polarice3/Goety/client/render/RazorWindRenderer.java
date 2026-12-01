package com.Polarice3.Goety.client.render;

import net.minecraft.client.renderer.rendertype.RenderTypes;
import com.Polarice3.Goety.utils.RenderBlockUtils;
import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.entities.projectiles.RazorWind;
import com.Polarice3.Goety.utils.ColorUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.ChatFormatting;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class RazorWindRenderer extends EntityRenderer<RazorWind, RazorWindRenderer.State> {
    private static final Identifier[] TEXTURES = {
            Goety.location("textures/entity/projectiles/slash/1.png"),
            Goety.location("textures/entity/projectiles/slash/2.png"),
            Goety.location("textures/entity/projectiles/slash/3.png"),
            Goety.location("textures/entity/projectiles/slash/4.png")
    };

    public RazorWindRenderer(EntityRendererProvider.Context p_174008_) {
        super(p_174008_);
    }

    public static final class State extends EntityRenderState {
        float yaw;
        float pitch;
        float width;
        Identifier texture;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(RazorWind entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.yaw = Mth.lerp(partialTick, entity.yRotO, entity.getYRot());
        state.pitch = -Mth.lerp(partialTick, entity.xRotO, entity.getXRot());
        entity.animationTime++;
        float oldWidth = (float) entity.oldBB.getXsize();
        state.width = Mth.lerp(Math.min(partialTick, 1.0F), oldWidth, entity.getBbWidth());
        state.texture = TEXTURES[(entity.animationTime / 6) % TEXTURES.length];
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        pose.pushPose();
        pose.rotateDegrees(Axis.YP, state.yaw);
        pose.rotateDegrees(Axis.XP, state.pitch);
        float width = state.width;
        int light = state.lightCoords;
        collector.submitCustomGeometry(pose, RenderTypes.entityCutout(state.texture),
                (frame, vertices) -> drawSlash(frame, vertices, light, width));
        collector.submitCustomGeometry(pose, ModRenderType.wraith(state.texture),
                (frame, vertices) -> drawSlash(frame, vertices, light, width));
        pose.popPose();
        super.submit(state, pose, collector, camera);
    }

    private void drawSlash(PoseStack.Pose pose, VertexConsumer consumer, int light, float width) {
        Matrix4f poseMatrix = pose.pose();
        Matrix3f normalMatrix = pose.normal();
        float halfWidth = width * 0.5F;

        ColorUtil colorUtil = new ColorUtil(ChatFormatting.WHITE);
        float alpha = 0.5F;
        RenderBlockUtils.setNormal(consumer.addVertex(poseMatrix, -halfWidth, -0.1F, -halfWidth).setColor(colorUtil.red, colorUtil.green, colorUtil.blue, alpha).setUv(0.0F, 1.0F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light), normalMatrix, 0.0F, 1.0F, 0.0F);
        RenderBlockUtils.setNormal(consumer.addVertex(poseMatrix, halfWidth, -0.1F, -halfWidth).setColor(colorUtil.red, colorUtil.green, colorUtil.blue, alpha).setUv(1.0F, 1.0F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light), normalMatrix, 0.0F, 1.0F, 0.0F);
        RenderBlockUtils.setNormal(consumer.addVertex(poseMatrix, halfWidth, -0.1F, halfWidth).setColor(colorUtil.red, colorUtil.green, colorUtil.blue, alpha).setUv(1.0F, 0.0F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light), normalMatrix, 0.0F, 1.0F, 0.0F);
        RenderBlockUtils.setNormal(consumer.addVertex(poseMatrix, -halfWidth, -0.1F, halfWidth).setColor(colorUtil.red, colorUtil.green, colorUtil.blue, alpha).setUv(0.0F, 0.0F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light), normalMatrix, 0.0F, 1.0F, 0.0F);
    }
}
