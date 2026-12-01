package com.Polarice3.Goety.client.render;

import net.minecraft.client.renderer.rendertype.RenderTypes;
import com.Polarice3.Goety.utils.RenderBlockUtils;
import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.visual.TrailRenderer;
import com.Polarice3.Goety.common.entities.projectiles.SurgingOrb;
import com.Polarice3.Goety.utils.ColorUtil;
import com.Polarice3.Goety.utils.MathHelper;
import com.Polarice3.Goety.utils.TrailEffect;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.ChatFormatting;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector4f;

public class SurgingOrbRenderer extends EntityRenderer<SurgingOrb, SurgingOrbRenderer.State> {
    private static final Identifier TEXTURE_LOCATION = Goety.location("textures/entity/projectiles/scatter_bolt.png");
    private static final Identifier ORANGE = Goety.location("textures/entity/projectiles/scatter_bolt_orange.png");
    private static final RenderType TRAIL = RenderTypes.entityCutout(Goety.location("textures/entity/projectiles/pointed_trail.png"));
    private static final ColorUtil ORANGE_TRAIL = new ColorUtil(ChatFormatting.GOLD);
    private static final ColorUtil BLUE_TRAIL = new ColorUtil(0xa4ffff);

    public SurgingOrbRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    protected int getBlockLightLevel(SurgingOrb entity, BlockPos blockPos) {
        return 15;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(SurgingOrb entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        float clientScale = Mth.lerp(partialTick, entity.prevClientScale, entity.clientScale);
        state.scale = 0.25F + (Mth.sin(state.ageInTicks / 5.0F) * 0.2F + 0.2F) * clientScale;
        state.halfHeight = entity.getBbHeight() * 0.5F;
        state.spriteU = entity.tickCount % 16 / 16.0F;
        state.orange = entity.isOrange();
        Vec3 center = new Vec3(state.x, state.y + state.halfHeight, state.z);
        Vec3 movement = entity.getDeltaMovement();
        Matrix4f transform = new Matrix4f();
        transform.rotate(Axis.YP.rotationDegrees(-MathHelper.positionToYaw(movement) - 90));
        transform.rotate(Axis.XP.rotationDegrees(-MathHelper.positionToPitch(movement)));
        float phase = state.ageInTicks / 4.0F;
        state.trailA = TrailRenderer.capture(entity.trailA, orbit(center, transform, phase), partialTick);
        state.trailB = TrailRenderer.capture(entity.trailB, orbit(center, transform, phase + Mth.TWO_PI / 3), partialTick);
        state.trailC = TrailRenderer.capture(entity.trailC, orbit(center, transform, phase + 2 * Mth.TWO_PI / 3), partialTick);
    }

    private static Vec3 orbit(Vec3 center, Matrix4f transform, float phase) {
        Vector4f offset = transform.transform(new Vector4f(Mth.cos(phase) * 0.15F, Mth.sin(phase) * 0.15F, 0.0F, 1.0F));
        return center.add(offset.x(), offset.y(), offset.z());
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector nodes, CameraRenderState camera) {
        pose.pushPose();
        pose.translate(0.0D, state.halfHeight, 0.0D);
        pose.scale(state.scale, state.scale, state.scale);
        pose.rotate(camera.orientation);
        pose.rotateDegrees(Axis.YP, 180.0F);
        float left = state.spriteU;
        float right = left + 0.0625F;
        int light = state.lightCoords;
        nodes.submitCustomGeometry(pose, RenderTypes.entityTranslucent(state.orange ? ORANGE : TEXTURE_LOCATION),
                (matrix, vertices) -> {
                    vertex(vertices, matrix.pose(), matrix.normal(), light, -0.5F, -0.5F, left, 1.0F);
                    vertex(vertices, matrix.pose(), matrix.normal(), light, 0.5F, -0.5F, right, 1.0F);
                    vertex(vertices, matrix.pose(), matrix.normal(), light, 0.5F, 0.5F, right, 0.0F);
                    vertex(vertices, matrix.pose(), matrix.normal(), light, -0.5F, 0.5F, left, 0.0F);
                });
        pose.popPose();
        super.submit(state, pose, nodes, camera);

        pose.pushPose();
        pose.translate(-state.x, -state.y, -state.z);
        ColorUtil color = state.orange ? ORANGE_TRAIL : BLUE_TRAIL;
        for (TrailRenderer.Snapshot trail : new TrailRenderer.Snapshot[]{state.trailA, state.trailB, state.trailC}) {
            TrailRenderer.submit(trail, TRAIL, pose, nodes, camera, TrailEffect.TrailOffsetFunction.FACE_CAMERA,
                    true, color.red(), color.green(), color.blue(), 1.0F, LightCoordsUtil.FULL_BRIGHT);
        }
        pose.popPose();
    }

    private static void vertex(VertexConsumer consumer, Matrix4f matrix4f, Matrix3f matrix3f, int packedLight, float xPos, float yPos, float u, float v) {
        RenderBlockUtils.setNormal(consumer.addVertex(matrix4f, xPos, yPos, 0.0F)
                .setColor(255, 255, 255, 255)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(packedLight)
                , matrix3f, 0.0F, 1.0F, 0.0F);
    }

    public static final class State extends EntityRenderState {
        private boolean orange;
        private float scale;
        private float halfHeight;
        private float spriteU;
        private TrailRenderer.Snapshot trailA;
        private TrailRenderer.Snapshot trailB;
        private TrailRenderer.Snapshot trailC;
    }
}
