package com.Polarice3.Goety.client.render;

import net.minecraft.client.renderer.rendertype.RenderTypes;
import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.SkullLordModel;
import com.Polarice3.Goety.client.render.model.SkullLordModel.State;
import com.Polarice3.Goety.common.entities.hostile.BoneLord;
import com.Polarice3.Goety.common.entities.hostile.SkullLord;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class SkullLordRenderer extends MobRenderer<SkullLord, State, SkullLordModel> {
    public static final RenderType CONNECTION = RenderTypes.entityCutout(Goety.location("textures/entity/skull_lord/skull_lord_connection.png"));
    private static final Identifier LOCATION = Goety.location("textures/entity/skull_lord/skull_lord.png");
    private static final Identifier VULNERABLE = Goety.location("textures/entity/skull_lord/skull_lord_vulnerable.png");
    private static final Identifier CHARGE = Goety.location("textures/entity/skull_lord/skull_lord_charging.png");

    public SkullLordRenderer(EntityRendererProvider.Context p_174435_) {
        super(p_174435_, new SkullLordModel(p_174435_.bakeLayer(ModModelLayer.SKULL_LORD)), 0.5F);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(SkullLord entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.beamStart = new Vec3(Mth.lerp(partialTick, entity.xo, entity.getX()),
                Mth.lerp(partialTick, entity.yo, entity.getY()), Mth.lerp(partialTick, entity.zo, entity.getZ()));
        BoneLord boneLord = entity.getBoneLord();
        state.beamOffset = boneLord == null ? null : new Vec3(Mth.lerp(partialTick, boneLord.xo, boneLord.getX()),
                Mth.lerp(partialTick, boneLord.yo, boneLord.getY()) + boneLord.getEyeHeight(),
                Mth.lerp(partialTick, boneLord.zo, boneLord.getZ())).subtract(state.beamStart);
        state.charging = entity.isCharging();
        state.invulnerable = entity.isInvulnerable();
        float swelling = entity.isShockWave() ? entity.getSwelling(partialTick) : 0.0F;
        state.flash = (int) (swelling * 10.0F) % 2 == 0 ? 0.0F : Mth.clamp(swelling, 0.5F, 1.0F);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        super.submit(state, pose, collector, camera);
        if (state.beamOffset != null) {
            Vec3 offset = state.beamOffset;
            Vec3 side = offset.cross(state.beamStart.subtract(camera.pos)).normalize();
            float uStart = state.ageInTicks * 0.05F;
            float uEnd = (float) (offset.length() / 2.0D) + uStart;
            collector.submitCustomGeometry(pose, CONNECTION, (transform, consumer) -> {
                vertex(consumer, transform, side, uStart, 0, state.lightCoords);
                vertex(consumer, transform, side.scale(-1.0D), uStart, 1, state.lightCoords);
                vertex(consumer, transform, offset.subtract(side), uEnd, 1, state.lightCoords);
                vertex(consumer, transform, offset.add(side), uEnd, 0, state.lightCoords);
            });
        }
    }

    private void vertex(VertexConsumer consumer, PoseStack.Pose pose, Vec3 vec3, float u, float v, int light) {
        consumer.addVertex(pose.pose(), (float) vec3.x(), (float) vec3.y(), (float) vec3.z()).setColor(-1).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0, 1, 0);
    }

    @Override
    protected boolean affectedByCulling(SkullLord entity) {
        return false;
    }

    protected int getBlockLightLevel(SkullLord pEntity, BlockPos pPos) {
        return 15;
    }

    @Override
    protected float getWhiteOverlayProgress(State state) {
        return state.flash;
    }

    @Override
    public Identifier getTextureLocation(State state) {
        if (state.charging) {
            return CHARGE;
        }
        return state.invulnerable ? LOCATION : VULNERABLE;
    }
}
