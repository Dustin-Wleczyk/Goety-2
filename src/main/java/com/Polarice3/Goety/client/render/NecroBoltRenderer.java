package com.Polarice3.Goety.client.render;

import net.minecraft.client.renderer.rendertype.RenderTypes;
import com.Polarice3.Goety.utils.RenderBlockUtils;
import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.entities.projectiles.NecroBolt;
import com.Polarice3.Goety.utils.ColorUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class NecroBoltRenderer<T extends NecroBolt> extends EntityRenderer<T, NecroBoltRenderer.State> {
    public static final Identifier BASE = Goety.location("textures/particle/necro_bolt_base.png");
    public static final Identifier BASE_COLORLESS = Goety.location("textures/particle/necro_bolt_base_colorless.png");
    public static final Identifier MID = Goety.location("textures/particle/necro_bolt_mid.png");
    public static final Identifier TOP = Goety.location("textures/particle/necro_bolt_top.png");
    public static final Identifier TOP_COLORLESS = Goety.location("textures/particle/necro_bolt_top_colorless.png");
    private static final Identifier TRAIL = Goety.location("textures/entity/projectiles/trail.png");
    private static final ColorUtil TRAIL_COLOR = new ColorUtil(0x9df530);

    public NecroBoltRenderer(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn);
    }

    protected int getBlockLightLevel(T entityIn, BlockPos partialTicks) {
        return 15;
    }

    public static final class State extends EntityRenderState {
        float roll;
        float glow;
        int color;
        Identifier texture;
        Vec3 trailStart;
        Vec3 trailEnd;
        float trailU;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(T bolt, State state, float partialTick) {
        super.extractRenderState(bolt, state, partialTick);
        state.roll = Mth.lerp(partialTick, bolt.oRoll, bolt.roll);
        state.glow = bolt.getGlow;
        state.color = bolt.getColor();
        state.texture = this.getTextureLocation(bolt);
        state.trailStart = null;
        state.trailEnd = null;
        if (bolt.hasTrail()) {
            state.trailStart = bolt.getTrailPosition(0, partialTick);
            state.trailEnd = bolt.getTrailPosition(8, partialTick);
            state.trailU = bolt.tickCount % 8 / 8.0F;
        }
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        int packedLight = state.lightCoords;
        int color = state.color;
        float roll = state.roll;
        float glow = state.glow;
        Identifier base = color < 0 ? state.texture : BASE_COLORLESS;
        Identifier top = color < 0 ? TOP : TOP_COLORLESS;
        Quaternionf facing = new Quaternionf(camera.orientation);
        pose.pushPose();
        pose.translate(0, 0.5, 0);
        collector.submitCustomGeometry(pose, RenderTypes.entityTranslucent(base),
                (frame, vertices) -> renderLayer(vertices, frame, facing, roll, 0.5F, packedLight, color));
        collector.submitCustomGeometry(pose, RenderTypes.entityTranslucent(MID),
                (frame, vertices) -> renderLayer(vertices, frame, facing, roll, 0.5F, packedLight, -1));
        collector.submitCustomGeometry(pose, RenderTypes.entityTranslucent(top),
                (frame, vertices) -> renderLayer(vertices, frame, facing, roll * 0.5F, glow * 0.5F, packedLight, color));
        pose.popPose();

        if (state.trailStart != null && state.trailEnd != null) {
            ColorUtil tint = color < 0 ? TRAIL_COLOR : new ColorUtil(color);
            Vec3 start = state.trailStart;
            Vec3 end = state.trailEnd;
            float u = state.trailU;
            pose.pushPose();
            pose.translate(-state.x, -state.y, -state.z);
            collector.submitCustomGeometry(pose, RenderTypes.entityTranslucent(TRAIL),
                    (frame, vertices) -> renderTrail(frame, vertices, start, end, u, tint, packedLight));
            pose.popPose();
        }
        super.submit(state, pose, collector, camera);
    }

    private void renderLayer(VertexConsumer vertexConsumer, PoseStack.Pose pose, Quaternionf facing,
                             float roll, float scale, int packedLightIn, int color) {
        Matrix4f matrix4f = pose.pose();
        Matrix3f matrix3f = pose.normal();
        Quaternionf quaternionf = new Quaternionf(facing).rotateZ(roll);

        Vector3f[] avector3f = new Vector3f[]{new Vector3f(-1.0F, -1.0F, 0.0F), new Vector3f(-1.0F, 1.0F, 0.0F), new Vector3f(1.0F, 1.0F, 0.0F), new Vector3f(1.0F, -1.0F, 0.0F)};

        for(int i = 0; i < 4; ++i) {
            Vector3f vector3f = avector3f[i];
            vector3f.rotate(quaternionf);
            vector3f.mul(scale);
        }

        ColorUtil colorUtil = ColorUtil.WHITE;
        if (color > -1) {
            colorUtil = new ColorUtil(color);
        }
        RenderBlockUtils.setNormal(vertexConsumer.addVertex(matrix4f, avector3f[0].x, avector3f[0].y, avector3f[0].z).setColor(colorUtil.red, colorUtil.green, colorUtil.blue, colorUtil.alpha).setUv(0, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLightIn), matrix3f, 0.0F, 1.0F, 0.0F);
        RenderBlockUtils.setNormal(vertexConsumer.addVertex(matrix4f, avector3f[1].x, avector3f[1].y, avector3f[1].z).setColor(colorUtil.red, colorUtil.green, colorUtil.blue, colorUtil.alpha).setUv(1, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLightIn), matrix3f, 0.0F, 1.0F, 0.0F);
        RenderBlockUtils.setNormal(vertexConsumer.addVertex(matrix4f, avector3f[2].x, avector3f[2].y, avector3f[2].z).setColor(colorUtil.red, colorUtil.green, colorUtil.blue, colorUtil.alpha).setUv(1, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLightIn), matrix3f, 0.0F, 1.0F, 0.0F);
        RenderBlockUtils.setNormal(vertexConsumer.addVertex(matrix4f, avector3f[3].x, avector3f[3].y, avector3f[3].z).setColor(colorUtil.red, colorUtil.green, colorUtil.blue, colorUtil.alpha).setUv(0, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLightIn), matrix3f, 0.0F, 1.0F, 0.0F);
    }

    /**
     * Based on codes from @AlexModGuy: <a href="https://github.com/AlexModGuy/AlexsCaves/blob/main/src/main/java/com/github/alexmodguy/alexscaves/client/render/entity/WaterBoltRenderer.java#L49">...</a>
     */
    private void renderTrail(PoseStack.Pose pose, VertexConsumer vertices, Vec3 start, Vec3 end, float u,
                             ColorUtil color, int light) {
        trailVertex(pose, vertices, start, -0.5F, u, 1.0F, color, light);
        trailVertex(pose, vertices, end, -0.5F, u + 0.5F, 1.0F, color, light);
        trailVertex(pose, vertices, end, 0.5F, u + 0.5F, 0.0F, color, light);
        trailVertex(pose, vertices, start, 0.5F, u, 0.0F, color, light);
    }

    private void trailVertex(PoseStack.Pose pose, VertexConsumer vertices, Vec3 point, float height,
                             float u, float v, ColorUtil color, int light) {
        RenderBlockUtils.setNormal(vertices.addVertex(pose.pose(), (float) point.x, (float) point.y + height, (float) point.z)
                .setColor(color.red, color.green, color.blue, 0.6F).setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light), pose.normal(), 0.0F, 1.0F, 0.0F);
    }

    public Identifier getTextureLocation(T entity){
        return BASE;
    }
}
