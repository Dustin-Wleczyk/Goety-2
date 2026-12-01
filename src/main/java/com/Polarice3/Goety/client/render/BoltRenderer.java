package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.SoulBoltModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import java.util.function.Function;

/**
 * The trail geometry follows AlexModGuy's WaterBoltRenderer in Alex's Caves.
 */
public abstract class BoltRenderer<T extends Entity> extends EntityRenderer<T, BoltRenderer.State> {
    private static final Identifier TRAIL_TEXTURE = Goety.location("textures/entity/projectiles/trail.png");
    private static final int BOLT_COLOR = ARGB.colorFromFloat(0.5F, 1.0F, 1.0F, 1.0F);
    private static final float TRAIL_HALF_HEIGHT = 0.25F;
    private final SoulBoltModel model;
    private final Function<T, Identifier> texture;
    private final float scale;

    protected BoltRenderer(EntityRendererProvider.Context context, float scale, Function<T, Identifier> texture) {
        super(context);
        this.model = new SoulBoltModel(context.bakeLayer(ModModelLayer.SOUL_BOLT));
        this.texture = texture;
        this.scale = scale;
    }

    public static final class State extends EntityRenderState {
        public float yaw;
        public float pitch;
        Identifier texture;
        float scale;
        Trail trail;
    }

    private record Trail(Vec3 start, Vec3 end, float u, int color, int light) {
        void render(PoseStack.Pose pose, VertexConsumer output) {
            this.vertex(output, pose, this.start, -TRAIL_HALF_HEIGHT, this.u, 1.0F);
            this.vertex(output, pose, this.end, -TRAIL_HALF_HEIGHT, this.u + 0.5F, 1.0F);
            this.vertex(output, pose, this.end, TRAIL_HALF_HEIGHT, this.u + 0.5F, 0.0F);
            this.vertex(output, pose, this.start, TRAIL_HALF_HEIGHT, this.u, 0.0F);
        }

        private void vertex(VertexConsumer output, PoseStack.Pose pose, Vec3 pos, float height, float u, float v) {
            output.addVertex(pose, (float)pos.x, (float)pos.y + height, (float)pos.z).setColor(this.color)
                    .setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(this.light).setNormal(pose, 0.0F, 1.0F, 0.0F);
        }
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(T bolt, State state, float partialTick) {
        super.extractRenderState(bolt, state, partialTick);
        state.yaw = Mth.rotLerp(partialTick, bolt.yRotO, bolt.getYRot());
        state.pitch = Mth.lerp(partialTick, bolt.xRotO, bolt.getXRot());
        state.texture = this.texture.apply(bolt);
        state.scale = this.scale;
        state.trail = null;
    }

    protected final void extractTrail(T bolt, State state, Vec3 start, Vec3 end, int rgb) {
        Vec3 origin = new Vec3(state.x, state.y, state.z);
        state.trail = new Trail(start.subtract(origin), end.subtract(origin), bolt.tickCount % 8 / 8.0F,
                ARGB.color(153, rgb), state.lightCoords);
    }

    @Override
    protected int getBlockLightLevel(T entity, BlockPos pos) {
        return 15;
    }

    protected RenderType boltRenderType(State state) {
        return RenderTypes.eyes(state.texture);
    }

    protected RenderType overlayRenderType(State state) {
        return null;
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        pose.pushPose();
        pose.scale(-state.scale, -state.scale, state.scale);
        submitBolt(state, pose, collector, this.boltRenderType(state));
        RenderType overlay = this.overlayRenderType(state);
        if (overlay != null) {
            submitBolt(state, pose, collector, overlay);
        }
        pose.popPose();
        if (state.trail != null) {
            collector.submitCustomGeometry(pose, RenderTypes.entityTranslucent(TRAIL_TEXTURE), state.trail::render);
        }
        super.submit(state, pose, collector, camera);
    }

    private void submitBolt(State state, PoseStack pose, SubmitNodeCollector collector, RenderType type) {
        collector.submitModel(this.model, state, pose, type, LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, BOLT_COLOR);
    }
}
