package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import net.minecraft.resources.Identifier;
import com.Polarice3.Goety.client.render.model.ShieldDebrisModel;
import com.Polarice3.Goety.common.entities.projectiles.ShieldDebris;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;

public class ShieldDebrisRenderer extends EntityRenderer<ShieldDebris, ProjectileRotationState> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/projectiles/shield_debris.png");
    private final ShieldDebrisModel model;

    public ShieldDebrisRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new ShieldDebrisModel(context.bakeLayer(ModModelLayer.SHIELD_DEBRIS));
    }

    @Override
    public ProjectileRotationState createRenderState() {
        return new ProjectileRotationState();
    }

    @Override
    public void extractRenderState(ShieldDebris entity, ProjectileRotationState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.extractRotation(entity, partialTick);
        state.texture = TEXTURE;
    }

    @Override
    protected int getBlockLightLevel(ShieldDebris entity, BlockPos pos) {
        return 15;
    }

    @Override
    public void submit(ProjectileRotationState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        pose.pushPose();
        pose.scale(-1.0F, -1.0F, 1.0F);
        collector.submitModel(this.model, state, pose, RenderTypes.eyes(state.texture),
                15728640, OverlayTexture.NO_OVERLAY, 0x80FFFFFF, null, state.outlineColor);
        pose.popPose();
        super.submit(state, pose, collector, camera);
    }
}
