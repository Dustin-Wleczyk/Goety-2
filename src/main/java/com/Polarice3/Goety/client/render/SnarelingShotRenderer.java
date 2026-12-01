package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.entities.projectiles.SnarelingShot;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.Vec3;

public class SnarelingShotRenderer<T extends SnarelingShot> extends WebShotRenderer<T> {
    private static final RenderType TRAIL = RenderTypes.entityTranslucent(Goety.location("textures/entity/projectiles/minor_trail.png"));
    private static final int TRAIL_COLOR = 0x99FDFFC2;
    private static final float TRAIL_HALF_HEIGHT = 0.25F;

    public SnarelingShotRenderer(EntityRendererProvider.Context context) {
        super(context, RenderTypes.eyes(Goety.location("textures/entity/projectiles/snareling_shot.png")), true);
    }

    @Override
    public void extractRenderState(T entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.trailHead = null;
        state.trailTail = null;
        if (entity.hasTrail()) {
            Vec3 origin = entity.getPosition(partialTick);
            state.trailHead = entity.getTrailPosition(0, partialTick).subtract(origin);
            state.trailTail = entity.getTrailPosition(8, partialTick).subtract(origin);
            state.trailU = entity.tickCount % 8 / 8.0F;
        }
    }

    @Override
    public void submit(State state, PoseStack poses, SubmitNodeCollector collector, CameraRenderState camera) {
        super.submit(state, poses, collector, camera);
        Vec3 head = state.trailHead;
        Vec3 tail = state.trailTail;
        if (head != null && tail != null) {
            float u = state.trailU;
            int light = state.lightCoords;
            collector.submitCustomGeometry(poses, TRAIL, (pose, buffer) -> {
                vertex(buffer, pose, head, -TRAIL_HALF_HEIGHT, u, 1.0F, light);
                vertex(buffer, pose, tail, -TRAIL_HALF_HEIGHT, u + 0.5F, 1.0F, light);
                vertex(buffer, pose, tail, TRAIL_HALF_HEIGHT, u + 0.5F, 0.0F, light);
                vertex(buffer, pose, head, TRAIL_HALF_HEIGHT, u, 0.0F, light);
            });
        }
    }

    private static void vertex(VertexConsumer buffer, PoseStack.Pose pose, Vec3 pos, float height, float u, float v, int light) {
        buffer.addVertex(pose, (float) pos.x, (float) pos.y + height, (float) pos.z)
                .setColor(TRAIL_COLOR).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light)
                .setNormal(pose, 0, 1, 0);
    }
}
