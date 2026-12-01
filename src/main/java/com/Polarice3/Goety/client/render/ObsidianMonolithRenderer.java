package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.MonolithModel.State;
import com.Polarice3.Goety.common.entities.hostile.servants.ObsidianMonolith;
import com.Polarice3.Goety.common.entities.neutral.AbstractMonolith;
import com.Polarice3.Goety.common.entities.neutral.AbstractObsidianMonolith;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.Map;

public class ObsidianMonolithRenderer<T extends AbstractMonolith> extends AbstractMonolithRenderer<T> {
    private static final String ROOT = "textures/entity/monolith/obsidian_monolith";
    private static final Identifier TEXTURE = Goety.location(ROOT + ".png");
    private static final Identifier SHIELD = Goety.location(ROOT + "_shield.png");
    private static final RenderType GLOW = RenderTypes.eyes(Goety.location(ROOT + "_glow.png"));
    private static final RenderType CHAIN = RenderTypes.entityCutout(Goety.location(ROOT + "_chain.png"), false);
    private static final Map<AbstractMonolith.Crackiness, Identifier> CRACKS = Map.of(
            AbstractMonolith.Crackiness.LOW, Goety.location(ROOT + "_crack_1.png"),
            AbstractMonolith.Crackiness.MEDIUM, Goety.location(ROOT + "_crack_2.png"),
            AbstractMonolith.Crackiness.HIGH, Goety.location(ROOT + "_crack_3.png"));

    public ObsidianMonolithRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected boolean affectedByCulling(T entity) {
        return !(entity instanceof ObsidianMonolith) && super.affectedByCulling(entity);
    }

    @Override
    public void extractRenderState(T entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.shieldTime = entity instanceof AbstractObsidianMonolith obsidian ? obsidian.shieldTime : 0;
        state.chainStart = null;
        state.chainEnd = null;
        LivingEntity owner = entity.getTrueOwner();
        if (owner != null && !state.emerging) {
            state.chainStart = new Vec3(state.x, state.y + entity.getBbHeight() * 0.5, state.z);
            state.chainEnd = owner.getPosition(partialTick).add(0, owner.getBbHeight() * 0.5, 0);
        }
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector nodes, CameraRenderState camera) {
        super.submit(state, pose, nodes, camera);
        if (state.chainStart != null) {
            Vec3 start = state.chainStart;
            Vec3 end = state.chainEnd;
            Vec3 offset = end.subtract(start);
            Vec3 side = offset.cross(start.subtract(camera.pos)).normalize().scale(0.25);
            float u = -state.ageInTicks * 0.06F;
            pose.pushPose();
            pose.translate(-state.x, -state.y, -state.z);
            nodes.submitCustomGeometry(pose, CHAIN, (matrix, consumer) -> {
                float endU = (float) (offset.length() * 2) + u;
                vertex(consumer, matrix, start.add(side), u, 0);
                vertex(consumer, matrix, start.subtract(side), u, 1);
                vertex(consumer, matrix, end.subtract(side), endU, 1);
                vertex(consumer, matrix, end.add(side), endU, 0);
            });
            pose.popPose();
        }
        if (state.shieldTime > 0) {
            pose.pushPose();
            pose.rotateDegrees(Axis.YP, state.yaw);
            pose.scale(-1.0F, -1.0F, 1.0F);
            pose.translate(0.0D, 0.05D, 0.0D);
            pose.scale(1.05F, 1.025F, 1.05F);
            float color = Mth.clamp(state.shieldTime / 10.0F, 0.0F, 1.0F);
            float tick = state.ageInTicks * 0.6F;
            nodes.order(3).submitModel(this.model, state, pose, RenderTypes.energySwirl(SHIELD, tick * 0.02F % 1.0F, tick * 0.01F % 1.0F),
                    state.lightCoords, OverlayTexture.NO_OVERLAY, ARGB.colorFromFloat(1.0F, color, color, color), null, state.outlineColor);
            pose.popPose();
        }
    }

    private static void vertex(VertexConsumer consumer, PoseStack.Pose pose, Vec3 pos, float u, float v) {
        consumer.addVertex(pose.pose(), (float) pos.x, (float) pos.y, (float) pos.z).setColor(-1).setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(pose, 0, 1, 0);
    }

    @Override
    public RenderType getActivatedTextureLocation(T monolith) {
        return GLOW;
    }

    @Override
    public Map<AbstractMonolith.Crackiness, Identifier> crackTextures() {
        return CRACKS;
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return TEXTURE;
    }
}
