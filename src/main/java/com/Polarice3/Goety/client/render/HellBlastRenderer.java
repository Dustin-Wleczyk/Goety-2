package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.client.render.model.HellBlastModel;
import com.Polarice3.Goety.common.entities.projectiles.HellBlast;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;

public class HellBlastRenderer extends EntityRenderer<HellBlast, ProjectileRotationState> {
    private final HellBlastModel model;

    public HellBlastRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new HellBlastModel(context.bakeLayer(ModModelLayer.HELL_BLAST));
    }

    @Override
    public ProjectileRotationState createRenderState() {
        return new ProjectileRotationState();
    }

    @Override
    public void extractRenderState(HellBlast entity, ProjectileRotationState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.extractRotation(entity, partialTick);
        state.texture = entity.getResourceLocation();
    }

    @Override
    protected int getBlockLightLevel(HellBlast entity, BlockPos pos) {
        return 15;
    }

    @Override
    public void submit(ProjectileRotationState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        pose.pushPose();
        pose.scale(-1.0F, -1.0F, 1.0F);
        collector.submitModel(this.model, state, pose, RenderTypes.entityCutout(state.texture),
                15728640, OverlayTexture.NO_OVERLAY, 0x80FFFFFF, null, state.outlineColor);
        collector.order(1).submitModel(this.model, state, pose, ModRenderType.wraith(state.texture),
                15728640, OverlayTexture.NO_OVERLAY, 0x80FFFFFF, null, state.outlineColor);
        pose.popPose();
        super.submit(state, pose, collector, camera);
    }
}
