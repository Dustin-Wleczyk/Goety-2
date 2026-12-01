package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.WebShotModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;

public class WebShotRenderer<T extends Projectile> extends EntityRenderer<T, WebShotRenderer.State> {
    private final ModelPart bolt;
    private final RenderType renderType;
    private final boolean emissive;

    public WebShotRenderer(EntityRendererProvider.Context context) {
        this(context, RenderTypes.entityCutout(Goety.location("textures/entity/projectiles/web_shot.png")), false);
    }

    protected WebShotRenderer(EntityRendererProvider.Context context, RenderType renderType, boolean emissive) {
        super(context);
        this.bolt = WebShotModel.bakeBolt(context.bakeLayer(ModModelLayer.WEB_SHOT));
        this.renderType = renderType;
        this.emissive = emissive;
        this.shadowRadius = 0.5F;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(T entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        Vec3 velocity = entity.getDeltaMovement();
        state.pitch = 90.0F - (float) Mth.atan2(velocity.horizontalDistance(), velocity.y) * Mth.RAD_TO_DEG;
        state.yaw = -90.0F - (float) Mth.atan2(velocity.z, velocity.x) * Mth.RAD_TO_DEG;
        state.halfHeight = (float) entity.getBoundingBox().getYsize() * 0.5F;
    }

    @Override
    public void submit(State state, PoseStack poses, SubmitNodeCollector collector, CameraRenderState camera) {
        poses.pushPose();
        poses.translate(0, state.halfHeight, 0);
        poses.rotateDegrees(Axis.YP, state.yaw);
        poses.rotateDegrees(Axis.XP, state.pitch);
        int light = this.emissive ? LightCoordsUtil.FULL_BRIGHT : state.lightCoords;
        collector.submitModelPart(this.bolt, poses, this.renderType, light, OverlayTexture.NO_OVERLAY,
                null, 0x7FFFFFFF, state.outlineColor);
        poses.popPose();
        super.submit(state, poses, collector, camera);
    }

    public static class State extends EntityRenderState {
        float pitch;
        float yaw;
        float halfHeight;
        Vec3 trailHead;
        Vec3 trailTail;
        float trailU;
    }
}
