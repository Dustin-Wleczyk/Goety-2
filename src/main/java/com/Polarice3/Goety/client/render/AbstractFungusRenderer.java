package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.client.render.model.BlastFungusModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;

public abstract class AbstractFungusRenderer<T extends Projectile> extends EntityRenderer<T, AbstractFungusRenderer.State> {
    private static final int COLOR = ARGB.colorFromFloat(0.5F, 1.0F, 1.0F, 1.0F);
    private final BlastFungusModel model;

    public AbstractFungusRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new BlastFungusModel(context.bakeLayer(ModModelLayer.BLAST_FUNGUS));
    }

    public static final class State extends EntityRenderState {
        float verticalOffset;
        float scale;
        float pitch;
        float yaw;
        Identifier texture;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(T fungus, State state, float partialTick) {
        super.extractRenderState(fungus, state, partialTick);
        Vec3 velocity = fungus.getDeltaMovement();
        state.verticalOffset = (float) (fungus.getBoundingBox().getYsize() * 0.5D);
        state.pitch = 90.0F - (float) Math.toDegrees(Mth.atan2(velocity.horizontalDistance(), velocity.y));
        state.yaw = -90.0F - (float) Math.toDegrees(Mth.atan2(velocity.z, velocity.x));
        state.texture = this.getTextureLocation(fungus);
        state.scale = this.scale();
    }

    @Override
    protected float getShadowRadius(State state) {
        return 0.5F;
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        pose.pushPose();
        pose.translate(0, state.verticalOffset, 0);
        pose.scale(state.scale, state.scale, state.scale);
        pose.rotateDegrees(Axis.YP, state.yaw);
        pose.rotateDegrees(Axis.XP, state.pitch);
        collector.submitModel(this.model, state, pose, RenderTypes.entityCutout(state.texture),
                LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, COLOR);
        pose.popPose();
        super.submit(state, pose, collector, camera);
    }

    protected float scale() {
        return 1.0F;
    }

    public abstract Identifier getTextureLocation(T fungus);
}
