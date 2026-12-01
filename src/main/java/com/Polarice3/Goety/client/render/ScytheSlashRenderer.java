package com.Polarice3.Goety.client.render;

import net.minecraft.client.renderer.rendertype.RenderTypes;
import com.Polarice3.Goety.utils.RenderBlockUtils;
import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.visual.TrailRenderer;
import com.Polarice3.Goety.common.entities.projectiles.ScytheSlash;
import com.Polarice3.Goety.utils.ColorUtil;
import com.Polarice3.Goety.utils.TrailEffect;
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
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector4f;

public class ScytheSlashRenderer extends EntityRenderer<ScytheSlash, ScytheSlashRenderer.State> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/projectiles/slash/1.png");
    private static final Identifier TRAIL_TEXTURE = Goety.location("textures/entity/projectiles/pointed_trail.png");

    public ScytheSlashRenderer(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn);
    }

    public static final class State extends EntityRenderState {
        boolean visible;
        float yaw;
        float pitch;
        TrailRenderer.Snapshot leftTrail;
        TrailRenderer.Snapshot rightTrail;
    }

    @Override
    protected AABB getBoundingBoxForCulling(ScytheSlash entity, float partialTicks) {
        return super.getBoundingBoxForCulling(entity, partialTicks).inflate(20.0);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(ScytheSlash slash, State state, float partialTick) {
        super.extractRenderState(slash, state, partialTick);
        state.visible = slash.tickCount >= 5;
        state.leftTrail = null;
        state.rightTrail = null;
        if (!state.visible) {
            return;
        }

        float age = slash.tickCount + partialTick;
        state.yaw = 180.0F - Mth.rotLerp(partialTick, slash.yRotO, slash.getYRot());
        state.pitch = Mth.rotLerp(partialTick, slash.xRotO, slash.getXRot());
        Matrix4f transform = new Matrix4f();
        transform.rotate(Axis.YP.rotationDegrees(state.yaw));
        transform.rotate(Axis.XP.rotationDegrees(state.pitch));
        Vector4f left = transform.transform(new Vector4f(1.0F, Mth.sin(age * 0.4F) * 0.2F, 0.0F, 1.0F));
        Vector4f right = transform.transform(new Vector4f(-1.0F, Mth.cos(age * 0.4F) * 0.2F, 0.0F, 1.0F));
        Vec3 position = new Vec3(state.x, state.y, state.z);
        state.leftTrail = TrailRenderer.capture(slash.leftTrail, position.add(left.x(), left.y(), left.z()), partialTick);
        state.rightTrail = TrailRenderer.capture(slash.rightTrail, position.add(right.x(), right.y(), right.z()), partialTick);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (!state.visible) {
            return;
        }
        int light = state.lightCoords;
        pose.pushPose();
        pose.rotateDegrees(Axis.YP, state.yaw);
        pose.rotateDegrees(Axis.XP, state.pitch);
        collector.submitCustomGeometry(pose, RenderTypes.entityCutout(TEXTURE), (frame, vertices) -> drawSlash(frame, vertices, light, 2.0F));
        pose.popPose();

        pose.pushPose();
        pose.translate(-state.x, -state.y, -state.z);
        ColorUtil color = new ColorUtil(ChatFormatting.AQUA);
        TrailRenderer.submit(state.leftTrail, RenderTypes.entityCutout(TRAIL_TEXTURE), pose, collector, camera,
                TrailEffect.TrailOffsetFunction.FACE_CAMERA, true, color.red(), color.green(), color.blue(), 1.0F, light);
        TrailRenderer.submit(state.rightTrail, RenderTypes.entityCutout(TRAIL_TEXTURE), pose, collector, camera,
                TrailEffect.TrailOffsetFunction.FACE_CAMERA, true, color.red(), color.green(), color.blue(), 1.0F, light);
        pose.popPose();
    }

    private void drawSlash(PoseStack.Pose pose, VertexConsumer consumer, int light, float width) {
        Matrix4f poseMatrix = pose.pose();
        Matrix3f normalMatrix = pose.normal();
        float halfWidth = width * 0.5F;

        ColorUtil colorUtil = new ColorUtil(ChatFormatting.AQUA);
        RenderBlockUtils.setNormal(consumer.addVertex(poseMatrix, -halfWidth, -0.1F, -halfWidth).setColor(colorUtil.red, colorUtil.green, colorUtil.blue, 1.0F).setUv(0.0F, 1.0F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light), normalMatrix, 0.0F, 1.0F, 0.0F);
        RenderBlockUtils.setNormal(consumer.addVertex(poseMatrix, halfWidth, -0.1F, -halfWidth).setColor(colorUtil.red, colorUtil.green, colorUtil.blue, 1.0F).setUv(1.0F, 1.0F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light), normalMatrix, 0.0F, 1.0F, 0.0F);
        RenderBlockUtils.setNormal(consumer.addVertex(poseMatrix, halfWidth, -0.1F, halfWidth).setColor(colorUtil.red, colorUtil.green, colorUtil.blue, 1.0F).setUv(1.0F, 0.0F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light), normalMatrix, 0.0F, 1.0F, 0.0F);
        RenderBlockUtils.setNormal(consumer.addVertex(poseMatrix, -halfWidth, -0.1F, halfWidth).setColor(colorUtil.red, colorUtil.green, colorUtil.blue, 1.0F).setUv(0.0F, 0.0F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light), normalMatrix, 0.0F, 1.0F, 0.0F);
    }

}
