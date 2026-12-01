package com.Polarice3.Goety.client.render;

import net.minecraft.util.ARGB;
import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.entities.projectiles.AbstractBeam;
import com.Polarice3.Goety.common.entities.projectiles.CorruptedBeam;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.util.Optional;

/**
 * Beam render codes based on BeamEntityRenderer on @Thelnfamous1's Dungeon Gears
 */
public class CorruptedBeamRenderer<T extends CorruptedBeam> extends EntityRenderer<T, CorruptedBeamRenderer.State> {
    private final static Identifier beaconBeamCore = Goety.location("textures/entity/corrupted/beacon_beam_core.png");
    private final static Identifier beaconBeamMain = Goety.location("textures/entity/corrupted/beacon_beam_main.png");
    private final static Identifier beaconBeamGlow = Goety.location("textures/entity/corrupted/beacon_beam_glow.png");

    public CorruptedBeamRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    public static final class State extends EntityRenderState {
        private Vec3 offset;
        private float yaw;
        private float pitch;
        private double distance;
        private double velocity;
        private float width;
        private float glowWidth;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(T entity, State state, float ticks) {
        super.extractRenderState(entity, state, ticks);
        long gameTime = entity.level().getGameTime();
        state.distance = entity.beamTraceDistance(AbstractBeam.MAX_RAYTRACE_DISTANCE, 1.0F, false);
        state.velocity = gameTime * -0.02F;
        state.width = entity.getBeamWidth();
        state.glowWidth = state.width * 1.75F * calculateLaserFlickerModifier(gameTime);

        float yRot = -Mth.rotLerp(ticks, entity.yRotO, entity.getYRot());
        float xRot = Mth.rotLerp(ticks, entity.xRotO, entity.getXRot());
        Vec3 offset = Vec3.ZERO;
        Optional<LivingEntity> optionalOwner = entity.getOptionalOwner();
        if (optionalOwner.isPresent()) {
            LivingEntity owner = optionalOwner.get();
            yRot = -Mth.rotLerp(ticks, owner.yRotO, owner.getYRot());
            xRot = Mth.rotLerp(ticks, owner.xRotO, owner.getXRot());
            offset = new Vec3(
                    Mth.lerp(ticks, owner.xo, owner.getX()) - Mth.lerp(ticks, entity.xo, entity.getX()),
                    Mth.lerp(ticks, owner.yo, owner.getY()) - Mth.lerp(ticks, entity.yo, entity.getY()),
                    Mth.lerp(ticks, owner.zo, owner.getZ()) - Mth.lerp(ticks, entity.zo, entity.getZ())
            ).add(entity.getOffsetVector(owner, ticks));
        }

        state.offset = offset;
        state.yaw = yRot;
        state.pitch = xRot;
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        pose.pushPose();
        pose.translate(state.offset.x, state.offset.y, state.offset.z);
        pose.rotateDegrees(Axis.YP, state.yaw);
        pose.rotateDegrees(Axis.XP, state.pitch);
        double endV = state.velocity + state.distance * 1.5;
        collector.order(0).submitCustomGeometry(pose, ModRenderType.magicBeam(beaconBeamGlow), (matrix, vertices) ->
                drawClosingBeam(vertices, matrix.pose(), matrix.normal(), state.glowWidth, state.distance / 10, 0.5, 1.0, 0.9F));
        collector.order(1).submitCustomGeometry(pose, ModRenderType.magicBeam(beaconBeamMain), (matrix, vertices) ->
                drawBeam(vertices, matrix.pose(), matrix.normal(), state.width, state.distance, state.velocity, endV, 0.7F));
        collector.order(2).submitCustomGeometry(pose, ModRenderType.magicBeam(beaconBeamCore), (matrix, vertices) ->
                drawBeam(vertices, matrix.pose(), matrix.normal(), state.width * 0.7F, state.distance, state.velocity, endV, 1.0F));
        pose.popPose();
    }

    private static float calculateLaserFlickerModifier(long gameTime) {
        return 0.9f + 0.1f * Mth.sin(gameTime * 0.99f) * Mth.sin(gameTime * 0.3f) * Mth.sin(gameTime * 0.1f);
    }

    private static void drawBeam(VertexConsumer builder, Matrix4f positionMatrix, Matrix3f matrixNormalIn, float thickness, double distance, double v1, double v2, float alpha) {
        Vector3f vector3f = new Vector3f(0.0f, 1.0f, 0.0f);
        matrixNormalIn.transform(vector3f);
        float xMin = -thickness;
        float xMax = thickness;
        float yMin = -thickness - 0.115f;
        float yMax = thickness - 0.115f;
        float zMin = 0;
        float zMax = (float) distance;

        Vector4f vec1 = new Vector4f(xMin, yMin, zMin, 1.0F);
        positionMatrix.transform(vec1);
        Vector4f vec2 = new Vector4f(xMin, yMin, zMax, 1.0F);
        positionMatrix.transform(vec2);
        Vector4f vec3 = new Vector4f(xMin, yMax, zMax, 1.0F);
        positionMatrix.transform(vec3);
        Vector4f vec4 = new Vector4f(xMin, yMax, zMin, 1.0F);
        positionMatrix.transform(vec4);
        drawQuad(builder, (float) v1, (float) v2, alpha, vector3f, vec1, vec2, vec3, vec4);

        vec1 = new Vector4f(xMax, yMin, zMin, 1.0F);
        positionMatrix.transform(vec1);
        vec2 = new Vector4f(xMax, yMin, zMax, 1.0F);
        positionMatrix.transform(vec2);
        vec3 = new Vector4f(xMax, yMax, zMax, 1.0F);
        positionMatrix.transform(vec3);
        vec4 = new Vector4f(xMax, yMax, zMin, 1.0F);
        positionMatrix.transform(vec4);
        drawQuad(builder, (float) v1, (float) v2, alpha, vector3f, vec1, vec2, vec3, vec4);

        vec1 = new Vector4f(xMin, yMax, zMin, 1.0F);
        positionMatrix.transform(vec1);
        vec2 = new Vector4f(xMin, yMax, zMax, 1.0F);
        positionMatrix.transform(vec2);
        vec3 = new Vector4f(xMax, yMax, zMax, 1.0F);
        positionMatrix.transform(vec3);
        vec4 = new Vector4f(xMax, yMax, zMin, 1.0F);
        positionMatrix.transform(vec4);
        drawQuad(builder, (float) v1, (float) v2, alpha, vector3f, vec1, vec2, vec3, vec4);

        vec1 = new Vector4f(xMin, yMin, zMin, 1.0F);
        positionMatrix.transform(vec1);
        vec2 = new Vector4f(xMin, yMin, zMax, 1.0F);
        positionMatrix.transform(vec2);
        vec3 = new Vector4f(xMax, yMin, zMax, 1.0F);
        positionMatrix.transform(vec3);
        vec4 = new Vector4f(xMax, yMin, zMin, 1.0F);
        positionMatrix.transform(vec4);
        drawQuad(builder, (float) v1, (float) v2, alpha, vector3f, vec1, vec2, vec3, vec4);
    }

    private static void drawClosingBeam(VertexConsumer builder, Matrix4f positionMatrix, Matrix3f matrixNormalIn, float thickness, double distance, double v1, double v2, float alpha) {
        Vector3f vector3f = new Vector3f(0.0f, 1.0f, 0.0f);
        matrixNormalIn.transform(vector3f);

        float xMin = -thickness;
        float xMax = thickness;
        float yMin = -thickness - 0.115f;
        float yMax = thickness - 0.115f;
        float zMin = 0;
        float zMax = (float) distance;

        Vector4f vec1 = new Vector4f(xMin, yMin, zMin, 1.0F);
        positionMatrix.transform(vec1);
        Vector4f vec2 = new Vector4f(0, 0, zMax, 1.0F);
        positionMatrix.transform(vec2);
        Vector4f vec3 = new Vector4f(0, 0, zMax, 1.0F);
        positionMatrix.transform(vec3);
        Vector4f vec4 = new Vector4f(xMin, yMax, zMin, 1.0F);
        positionMatrix.transform(vec4);
        drawQuad(builder, (float) v1, (float) v2, alpha, vector3f, vec1, vec2, vec3, vec4);

        vec1 = new Vector4f(xMax, yMin, zMin, 1.0F);
        positionMatrix.transform(vec1);
        vec2 = new Vector4f(0, 0, zMax, 1.0F);
        positionMatrix.transform(vec2);
        vec3 = new Vector4f(0, 0, zMax, 1.0F);
        positionMatrix.transform(vec3);
        vec4 = new Vector4f(xMax, yMax, zMin, 1.0F);
        positionMatrix.transform(vec4);
        drawQuad(builder, (float) v1, (float) v2, alpha, vector3f, vec1, vec2, vec3, vec4);

        vec1 = new Vector4f(xMin, yMax, zMin, 1.0F);
        positionMatrix.transform(vec1);
        vec2 = new Vector4f(0, 0, zMax, 1.0F);
        positionMatrix.transform(vec2);
        vec3 = new Vector4f(0, 0, zMax, 1.0F);
        positionMatrix.transform(vec3);
        vec4 = new Vector4f(xMax, yMax, zMin, 1.0F);
        positionMatrix.transform(vec4);
        drawQuad(builder, (float) v1, (float) v2, alpha, vector3f, vec1, vec2, vec3, vec4);

        vec1 = new Vector4f(xMin, yMin, zMin, 1.0F);
        positionMatrix.transform(vec1);
        vec2 = new Vector4f(0, 0, zMax, 1.0F);
        positionMatrix.transform(vec2);
        vec3 = new Vector4f(0, 0, zMax, 1.0F);
        positionMatrix.transform(vec3);
        vec4 = new Vector4f(xMax, yMin, zMin, 1.0F);
        positionMatrix.transform(vec4);
        drawQuad(builder, (float) v1, (float) v2, alpha, vector3f, vec1, vec2, vec3, vec4);
    }

    private static void drawQuad(VertexConsumer builder, float v1, float v2, float alpha, Vector3f vector3f, Vector4f vec1, Vector4f vec2, Vector4f vec3, Vector4f vec4) {
        builder.addVertex(vec4.x(), vec4.y(), vec4.z(), ARGB.colorFromFloat(alpha, 1.0F, 1.0F, 1.0F), 0, v1, OverlayTexture.NO_OVERLAY, 15728880, vector3f.x(), vector3f.y(), vector3f.z());
        builder.addVertex(vec3.x(), vec3.y(), vec3.z(), ARGB.colorFromFloat(alpha, 1.0F, 1.0F, 1.0F), 0, v2, OverlayTexture.NO_OVERLAY, 15728880, vector3f.x(), vector3f.y(), vector3f.z());
        builder.addVertex(vec2.x(), vec2.y(), vec2.z(), ARGB.colorFromFloat(alpha, 1.0F, 1.0F, 1.0F), 1, v2, OverlayTexture.NO_OVERLAY, 15728880, vector3f.x(), vector3f.y(), vector3f.z());
        builder.addVertex(vec1.x(), vec1.y(), vec1.z(), ARGB.colorFromFloat(alpha, 1.0F, 1.0F, 1.0F), 1, v1, OverlayTexture.NO_OVERLAY, 15728880, vector3f.x(), vector3f.y(), vector3f.z());
    }

}
